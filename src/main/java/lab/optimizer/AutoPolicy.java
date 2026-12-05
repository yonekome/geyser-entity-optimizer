package lab.optimizer;

import java.util.*;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntRBTreeSet;
import java.nio.file.*;
import java.io.IOException;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParser;
import com.google.gson.JsonObject;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.phys.AABB;

import lab.optimizer.FarmPolicy.Tracked;

public final class AutoPolicy {

    private record Config(
        Boolean enabled,
        Integer activationThreshold,
        Integer releaseThreshold,
        Integer maxVisible,
        Set<String> entityTypes,
        Boolean joinDiagnostics,
        Integer maxPlayerVisible,
        Map<String, Integer> playerLimits
    ) {}

    private static final Set<String> SUPPORTED_TYPES =
        Set.of(
            "minecraft:zombie",
            "minecraft:skeleton",
            "minecraft:spider",
            "minecraft:cave_spider",
            "minecraft:husk",
            "minecraft:stray",
            "minecraft:drowned"
        );

    private static final Map<EntityType<?>, String> TYPE_IDS =
        new IdentityHashMap<>();

    private static String typeId(Entity e) {
        return TYPE_IDS.computeIfAbsent(
            e.getType(),
            type -> BuiltInRegistries.ENTITY_TYPE
                .getKey(type).toString()
        );
    }

    private static final Config CONFIG = load();

    private static final Map<UUID, Integer> PLAYER_LIMITS =
        loadPlayerLimits();

    private static int POOL_LIMIT =
        Math.max(CONFIG.maxVisible(),
            PLAYER_LIMITS.values().stream()
                .mapToInt(Integer::intValue)
                .max().orElse(CONFIG.maxVisible()));

    private static Map<UUID, Integer> loadPlayerLimits() {
        Map<UUID, Integer> result = new HashMap<>();

        for (var entry : CONFIG.playerLimits().entrySet()) {
            result.put(UUID.fromString(entry.getKey()),
                entry.getValue());
        }

        return result;
    }

    private static final int PAIRING_BUDGET = 16;
    private static final int PAIRING_WINDOW = 10;

    private static final class Expansion {
        boolean active = true;
        boolean deferred;

        final long[] ticks = new long[PAIRING_BUDGET];

        int head;
        int size;
        int peak;

        long total;
        long delayed;
        long violations;

        void expire(long now) {
            while (size > 0
                && now - ticks[head] >= PAIRING_WINDOW) {
                head = (head + 1) % PAIRING_BUDGET;
                size--;
            }
        }

        void record(long now) {
            expire(now);
            total++;

            if (size >= PAIRING_BUDGET) {
                violations++;
                return;
            }

            ticks[(head + size) % PAIRING_BUDGET] = now;
            size++;
            peak = Math.max(peak, size);
        }
    }

    private static final Map<Object, Expansion>
        EXPANSIONS = new WeakHashMap<>();

    private static final long SETTINGS_COOLDOWN_NS =
        1_000_000_000L;

    private static final Map<Object, Long>
        LAST_SETTING_CHANGE = new WeakHashMap<>();


    public static int desiredPlayerLimit(ServerPlayer player) {
        return PLAYER_LIMITS.getOrDefault(
            player.getUUID(), CONFIG.maxVisible());
    }

    public static int playerLimit(ServerPlayer player) {
        return desiredPlayerLimit(player);
    }

    private static long serverTick(ServerPlayer player) {
        return ((ServerLevel) player.level())
            .getServer().getTickCount();
    }

    private static boolean dense(Entity e) {
        if (!enabled() || !eligible(e)) return false;

        State s = STATES.get(e.level());

        if (s == null) return false;

        Group g = s.groups.get(s.cellOf(e));

        return g != null && g.active;
    }

    public static boolean deferPairing(
            Entity e, ServerPlayer player) {

        Expansion ex = EXPANSIONS.get(player.connection);

        if (ex == null || !ex.active
            || !FarmPolicy.target(player)
            || !dense(e)) {
            return false;
        }

        ex.expire(serverTick(player));

        if (ex.size < PAIRING_BUDGET) return false;

        ex.deferred = true;
        ex.delayed++;

        State state = STATES.get(e.level());

        if (state != null) {
            state.hidden.add(e.getId());
        }

        return true;
    }

    public static void recordExpansionPairing(
            Entity e, ServerPlayer player) {

        Expansion ex = EXPANSIONS.get(player.connection);

        if (ex != null && ex.active
            && FarmPolicy.target(player)
            && dense(e)) {
            ex.record(serverTick(player));
        }
    }

    private static void beginExpansionRefresh(
            ServerPlayer player) {

        Expansion ex = EXPANSIONS.get(player.connection);

        if (ex != null && ex.active) {
            ex.deferred = false;
            ex.expire(serverTick(player));
        }
    }

    private static void finishExpansionRefresh(
            ServerPlayer player) {

        Expansion ex = EXPANSIONS.get(player.connection);

        if (ex == null || !ex.active) return;

        ex.expire(serverTick(player));

        if (!ex.deferred && ex.size == 0) {
            ex.active = false;
        }
    }

    public static String expansionStatus(ServerPlayer player) {
        Expansion ex = EXPANSIONS.get(player.connection);

        if (ex == null) return "Expansion=NONE";

        return "Expansion=" + (ex.active ? "ACTIVE" : "DONE")
            + " Added=" + ex.total
            + " Peak10Ticks=" + ex.peak
            + " Deferred=" + ex.delayed
            + " Violations=" + ex.violations;
    }

    public static int maxPlayerVisible() {
        return CONFIG.maxPlayerVisible();
    }

    public static int defaultPlayerLimit() {
        return CONFIG.maxVisible();
    }

    public static void setPlayerLimit(
            ServerPlayer player, Integer requested)
            throws IOException {

        if (!enabled() || !FarmPolicy.target(player)) {
            throw new IllegalArgumentException(
                "Optimization is not enabled for you.");
        }

        if (player.connection == null) {
            throw new IllegalStateException(
                "Player connection unavailable.");
        }

        if (requested != null
            && (requested < 1
                || requested > CONFIG.maxPlayerVisible())) {
            throw new IllegalArgumentException(
                "Allowed range: 1-"
                + CONFIG.maxPlayerVisible());
        }

        int current = playerLimit(player);
        int desired = requested == null
            ? CONFIG.maxVisible() : requested;

        UUID uuid = player.getUUID();

        if (java.util.Objects.equals(
                PLAYER_LIMITS.get(uuid), requested)) {
            return;
        }

        long now = System.nanoTime();

        Long last = LAST_SETTING_CHANGE.get(
            player.connection);

        if (last != null
            && now - last < SETTINGS_COOLDOWN_NS) {
            throw new IllegalStateException(
                "Please wait 1 second between setting changes.");
        }

        LAST_SETTING_CHANGE.put(
            player.connection, now);

        persistPlayerLimit(uuid, requested);

        if (requested == null) {
            PLAYER_LIMITS.remove(uuid);
        } else {
            PLAYER_LIMITS.put(uuid, requested);
        }

        POOL_LIMIT = Math.max(POOL_LIMIT, desired);

        if (desired > current) {
            Expansion ex =
                EXPANSIONS.get(player.connection);

            if (ex == null || !ex.active) {
                EXPANSIONS.put(
                    player.connection, new Expansion());
            }
        }
    }

    private static void persistPlayerLimit(
            UUID uuid, Integer limit)
            throws IOException {

        Path path = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("entityoptimizer-auto.json");

        JsonObject root;

        try (var reader = Files.newBufferedReader(path)) {
            root = JsonParser.parseReader(reader)
                .getAsJsonObject();
        }

        JsonObject limits;

        if (!root.has("playerLimits")
            || root.get("playerLimits").isJsonNull()) {
            limits = new JsonObject();
            root.add("playerLimits", limits);
        } else {
            limits = root.getAsJsonObject("playerLimits");
        }

        if (limit == null) {
            limits.remove(uuid.toString());
        } else {
            limits.addProperty(uuid.toString(), limit);
        }

        Path temp = Files.createTempFile(
            path.getParent(), ".eo-config-", ".tmp");

        try {
            Files.writeString(temp,
                new GsonBuilder()
                    .setPrettyPrinting()
                    .create()
                    .toJson(root) + System.lineSeparator());

            Files.move(temp, path,
                StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING);

        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static Config load() {
        var path = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("entityoptimizer-auto.json");

        try {
            ConfigDefaults.createIfMissing(path,
                new Config(
                    true, 64, 32, 16,
                    new LinkedHashSet<>(List.of(
                        "minecraft:zombie",
                        "minecraft:skeleton")),
                    false, 128, Map.of()));

            try (var reader = Files.newBufferedReader(path)) {
            Config c = new Gson()
                .fromJson(reader, Config.class);

            if (c != null && c.entityTypes() == null) {
                c = new Config(
                    c.enabled(),
                    c.activationThreshold(),
                    c.releaseThreshold(),
                    c.maxVisible(),
                    Set.of("minecraft:zombie"),
                    c.joinDiagnostics(),
                    c.maxPlayerVisible(),
                    c.playerLimits()
                );
            }

            if (c == null || c.enabled() == null
                || c.activationThreshold() == null
                || c.releaseThreshold() == null
                || c.maxVisible() == null
                || c.maxVisible() < 1
                || c.maxVisible() > 128
                || c.releaseThreshold() <= c.maxVisible()
                || c.activationThreshold()
                    <= c.releaseThreshold()
                || c.activationThreshold() > 4096
                || c.entityTypes().isEmpty()
                || !SUPPORTED_TYPES.containsAll(
                    c.entityTypes())) {
                throw new IllegalArgumentException(
                    "Invalid automatic detection settings");
            }

            int cap = c.maxPlayerVisible() == null
                ? 128 : c.maxPlayerVisible();

            Map<String, Integer> limits =
                c.playerLimits() == null
                    ? Map.of() : c.playerLimits();

            if (cap < c.maxVisible() || cap > 128) {
                throw new IllegalArgumentException(
                    "Invalid maxPlayerVisible");
            }

            for (var entry : limits.entrySet()) {
                UUID uuid = UUID.fromString(entry.getKey());
                Integer limit = entry.getValue();

                if (!uuid.toString().equals(entry.getKey())
                    || limit == null
                    || limit < 1 || limit > cap) {
                    throw new IllegalArgumentException(
                        "Invalid player limit");
                }
            }

            System.out.println(
                "[EntityOptimizer] Auto config loaded:"
                + " enabled=" + c.enabled()
                + " activation=" + c.activationThreshold()
                + " release=" + c.releaseThreshold()
                + " defaultLimit=" + c.maxVisible()
                + " maxPlayerVisible=" + cap
                + " types=" + c.entityTypes()
                + " playerOverrides=" + limits.size());

            return new Config(
                c.enabled(),
                c.activationThreshold(),
                c.releaseThreshold(),
                c.maxVisible(),
                c.entityTypes(),
                c.joinDiagnostics(),
                cap,
                Map.copyOf(limits));
            }

        } catch (Exception ex) {
            System.err.println(
                "[EntityOptimizer] Auto disabled: "
                + ex.getMessage());

            return new Config(false, 64, 32, 16,
                Set.of("minecraft:zombie"), false, 128, Map.of());
        }
    }

    private record Cell(int x, int y, int z, String type) {
        boolean matches(Entity e) {
            return x == (int)Math.floor(e.getX() / 2.0)
                && y == (int)Math.floor(e.getY() / 2.0)
                && z == (int)Math.floor(e.getZ() / 2.0)
                && type.equals(typeId(e));
        }

        AABB bounds() {
            return new AABB(
                x * 2.0, y * 2.0, z * 2.0,
                x * 2.0 + 2,
                y * 2.0 + 2,
                z * 2.0 + 2
            );
        }

        String label() {
            return "(" + x * 2 + ","
                + y * 2 + "," + z * 2 + ")";
        }
    }

    private static final class Group {
        boolean active;

        final IntOpenHashSet observed = new IntOpenHashSet();
        final IntRBTreeSet selected = new IntRBTreeSet();

        private int[] ranked;

        boolean allows(int id, int limit) {
            if (limit >= selected.size()) {
                return selected.contains(id);
            }

            if (ranked == null) {
                ranked = selected.toIntArray();
            }

            int rank = Arrays.binarySearch(ranked, id);

            return rank >= 0 && rank < limit;
        }


        int count;
        int cells = 1;

        double minX = Double.POSITIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double minZ = Double.POSITIVE_INFINITY;

        double maxX = Double.NEGATIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        double maxZ = Double.NEGATIVE_INFINITY;

        void include(Entity e) {
            observe(e.getId());
            count++;

            minX = Math.min(minX, e.getX());
            minY = Math.min(minY, e.getY());
            minZ = Math.min(minZ, e.getZ());

            maxX = Math.max(maxX, e.getX());
            maxY = Math.max(maxY, e.getY());
            maxZ = Math.max(maxZ, e.getZ());
        }

        boolean canMerge(Group g) {
            return count > 0 && g.count > 0
                && Math.max(maxX, g.maxX)
                    - Math.min(minX, g.minX) <= 2.0
                && Math.max(maxY, g.maxY)
                    - Math.min(minY, g.minY) <= 2.0
                && Math.max(maxZ, g.maxZ)
                    - Math.min(minZ, g.minZ) <= 2.0;
        }

        void merge(Group g) {
            count += g.count;
            cells += g.cells;

            minX = Math.min(minX, g.minX);
            minY = Math.min(minY, g.minY);
            minZ = Math.min(minZ, g.minZ);

            maxX = Math.max(maxX, g.maxX);
            maxY = Math.max(maxY, g.maxY);
            maxZ = Math.max(maxZ, g.maxZ);

            var iterator = g.observed.iterator();

            while (iterator.hasNext()
                && observed.size()
                    < CONFIG.activationThreshold()) {
                observed.add(iterator.nextInt());
            }

            selected.addAll(g.selected);
            ranked = null;

            while (selected.size() > POOL_LIMIT) {
                selected.remove(selected.lastInt());
            }
        }

        void observe(int id) {
            if (observed.size()
                < CONFIG.activationThreshold()) {
                observed.add(id);
            }

            if (selected.size() < POOL_LIMIT) {
                if (selected.add(id)) ranked = null;
            } else if (id < selected.lastInt()) {
                if (selected.add(id)) {
                    selected.remove(selected.lastInt());
                    ranked = null;
                }
            }
        }
    }

    private static final class State {
        Map<Cell, Group> groups = new HashMap<>();

        private final Cell[] cellCache = new Cell[1024];

        Cell cellOf(Entity e) {
            int x = (int)Math.floor(e.getX() / 2.0);
            int y = (int)Math.floor(e.getY() / 2.0);
            int z = (int)Math.floor(e.getZ() / 2.0);

            String type = typeId(e);

            int hash = x;
            hash = 31 * hash + y;
            hash = 31 * hash + z;
            hash = 31 * hash + type.hashCode();
            hash ^= hash >>> 16;

            int slot = hash & (cellCache.length - 1);

            Cell cached = cellCache[slot];

            if (cached != null
                && cached.x() == x
                && cached.y() == y
                && cached.z() == z
                && cached.type().equals(type)) {
                return cached;
            }

            Cell cell = new Cell(x, y, z, type);
            cellCache[slot] = cell;

            return cell;
        }
        IntOpenHashSet hidden = new IntOpenHashSet();
        IntOpenHashSet hiddenBuffer = new IntOpenHashSet();
        List<String> stats = List.of();
        int reports;
    }

    private static final Map<Level, State> STATES =
        new WeakHashMap<>();

    private static final class JoinTrace {
        final long started = System.nanoTime();

        final Map<String, Integer> cells =
            new HashMap<>();

        int total;
        int overflow;

        boolean open() {
            return System.nanoTime() - started
                < 10_000_000_000L;
        }
    }

    private static final Map<ServerPlayer, JoinTrace>
        JOIN_TRACES = new WeakHashMap<>();

    public static void beginJoinTrace(
            Entity e, ServerPlayer player) {

        if (!Boolean.TRUE.equals(CONFIG.joinDiagnostics())
            || !enabled()
            || JOIN_TRACES.containsKey(player)
            || !FarmPolicy.target(player)
            || !eligible(e)) {
            return;
        }

        JOIN_TRACES.put(player, new JoinTrace());
    }

    public static void recordPairing(
            Entity e, ServerPlayer player) {

        if (!Boolean.TRUE.equals(CONFIG.joinDiagnostics())) {
            return;
        }

        JoinTrace trace = JOIN_TRACES.get(player);

        if (trace == null || !trace.open()
            || !eligible(e)) {
            return;
        }

        State state = STATES.computeIfAbsent(
            e.level(), key -> new State());

        Cell cell = state.cellOf(e);

        String key =
            e.level().dimension().identifier().toString()
            + " Cell=" + cell.label()
            + " Type=" + cell.type();

        trace.total++;

        if (trace.cells.containsKey(key)
            || trace.cells.size() < 128) {
            trace.cells.merge(key, 1, Integer::sum);
        } else {
            trace.overflow++;
        }
    }

    public static boolean enabled() {
        return CONFIG.enabled()
            && FarmPolicy.CONFIG.enabled();
    }

    private static boolean eligible(Entity e) {
        return e instanceof Mob
            && CONFIG.entityTypes().contains(typeId(e))
            && !e.isPassenger()
            && !e.isVehicle()
            && FarmPolicy.region(e) < 0;
    }

    private static Group probe(
            State s, Entity e, Cell seed) {

        Map<Cell, Group> raw = new HashMap<>();

        boolean included = false;

        AABB area = new AABB(
            (seed.x() - 1) * 2.0,
            (seed.y() - 1) * 2.0,
            (seed.z() - 1) * 2.0,
            (seed.x() + 2) * 2.0,
            (seed.y() + 2) * 2.0,
            (seed.z() + 2) * 2.0
        );

        if (e.level() instanceof ServerLevel level) {
            for (Mob mob : level.getEntitiesOfClass(
                    Mob.class, area,
                    m -> m.isAlive()
                        && eligible(m)
                        && seed.type().equals(typeId(m)))) {

                Cell cell = s.cellOf(mob);

                if (Math.abs(cell.x() - seed.x()) > 1
                    || Math.abs(cell.y() - seed.y()) > 1
                    || Math.abs(cell.z() - seed.z()) > 1) {
                    continue;
                }

                // Preserve already classified groups.
                if (s.groups.containsKey(cell)) continue;

                Group group = raw.computeIfAbsent(
                    cell, key -> new Group());

                group.include(mob);

                if (mob.getId() == e.getId()) {
                    included = true;
                }
            }
        }

        if (!included && e.isAlive()) {
            raw.computeIfAbsent(
                seed, key -> new Group()).include(e);
        }

        Map<Cell, Group> merged =
            mergeCells(raw, s.groups);

        Group result = merged.get(seed);

        if (result == null) {
            result = new Group();
            s.groups.put(seed, result);
            return result;
        }

        // Publish only the group containing the seed.
        // Other groups may extend beyond the probe area.
        for (var entry : merged.entrySet()) {
            if (entry.getValue() == result) {
                s.groups.put(entry.getKey(), result);
            }
        }

        return result;
    }

    public static boolean hide(Entity e, ServerPlayer player) {
        if (!enabled() || !eligible(e)) return false;

        State s = STATES.computeIfAbsent(
            e.level(), key -> new State());

        Cell cell = s.cellOf(e);

        Group g = s.groups.get(cell);

        if (g == null) {
            g = probe(s, e, cell);
        }

        int id = e.getId();

        if (!g.active) {
            if (e.isAlive()) g.observe(id);

            if (g.observed.size()
                < CONFIG.activationThreshold()) {
                return false;
            }

            g.active = true;
        }

        if (!g.selected.contains(id)
            && g.selected.size() < POOL_LIMIT
            && e.isAlive()) {
            g.selected.add(id);
            g.ranked = null;
        }

        if (g.allows(id, playerLimit(player))) {
            return false;
        }

        s.hidden.add(id);
        return true;
    }

    private static Map<Cell, Group> mergeCells(
            Map<Cell, Group> raw,
            Map<Cell, Group> previous) {

        Map<Cell, Group> merged = new HashMap<>();

        List<Cell> order = new ArrayList<>(raw.keySet());

        order.sort(
            Comparator.<Cell>comparingInt(
                c -> raw.get(c).count)
                .reversed()
                .thenComparingInt(Cell::x)
                .thenComparingInt(Cell::y)
                .thenComparingInt(Cell::z)
                .thenComparing(Cell::type));

        for (Cell anchor : order) {
            if (merged.containsKey(anchor)) continue;

            Group group = raw.get(anchor);
            merged.put(anchor, group);

            Group old = previous.get(anchor);
            boolean wasActive = old != null && old.active;

            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {

                        Cell neighbor = new Cell(
                            anchor.x() + dx,
                            anchor.y() + dy,
                            anchor.z() + dz,
                            anchor.type());

                        if (merged.containsKey(neighbor)) {
                            continue;
                        }

                        Group other = raw.get(neighbor);

                        if (other == null
                            || !group.canMerge(other)) {
                            continue;
                        }

                        group.merge(other);
                        merged.put(neighbor, group);

                        Group previousGroup =
                            previous.get(neighbor);

                        if (previousGroup != null
                            && previousGroup.active) {
                            wasActive = true;
                        }
                    }
                }
            }

            int threshold = wasActive
                ? CONFIG.releaseThreshold()
                : CONFIG.activationThreshold();

            group.active = group.count >= threshold;
        }

        return merged;
    }

    public static void refresh(
            ServerLevel level, Collection<?> entities) {

        if (!enabled()) return;

        List<ServerPlayer> targets = new ArrayList<>();

        for (ServerPlayer p : level.players()) {
            if (FarmPolicy.target(p)) targets.add(p);
        }

        if (targets.isEmpty()) {
            STATES.remove(level);
            return;
        }

        State s = STATES.computeIfAbsent(
            level, key -> new State());

        Map<Cell, Group> next = new HashMap<>();

        for (Object obj : entities) {
            if (!(obj instanceof Tracked t)) continue;

            Entity e = t.optimizer$entity();

            if (!eligible(e)) continue;

            Group g = next.computeIfAbsent(
                s.cellOf(e), key -> new Group());

            if (e.isAlive()) {
                g.include(e);
            }
        }

        next = mergeCells(next, s.groups);

        s.groups = next;

        for (ServerPlayer player : targets) {
            beginExpansionRefresh(player);
        }


        IntOpenHashSet nextHidden = s.hiddenBuffer;
        nextHidden.clear();
        List<Tracked> reveal = new ArrayList<>();

        int[] limits = targets.stream()
            .mapToInt(AutoPolicy::playerLimit)
            .toArray();

        for (Object obj : entities) {
            if (!(obj instanceof Tracked t)) continue;

            Entity e = t.optimizer$entity();
            int id = e.getId();

            Group g = eligible(e)
                ? next.get(s.cellOf(e)) : null;

            if (g != null && g.active) {
                boolean anyAllowed = false;
                boolean anyHidden = false;

                for (int i = 0; i < targets.size(); i++) {
                    ServerPlayer player = targets.get(i);

                    if (g.allows(id, limits[i])) {
                        anyAllowed = true;
                    } else {
                        anyHidden = true;

                        if (t.optimizer$isTracking(player)) {
                            t.optimizer$update(player);
                        }
                    }
                }

                if (anyHidden) nextHidden.add(id);
                if (anyAllowed) reveal.add(t);

            } else if (s.hidden.contains(id)) {
                reveal.add(t);
            }
        }

        for (Tracked t : reveal) {
            Entity e = t.optimizer$entity();
            int id = e.getId();

            Group g = eligible(e)
                ? next.get(s.cellOf(e)) : null;

            for (int i = 0; i < targets.size(); i++) {
                ServerPlayer player = targets.get(i);

                if (g != null && g.active
                    && !g.allows(id, limits[i])) {
                    continue;
                }

                if (!t.optimizer$isTracking(player)) {
                    t.optimizer$update(player);

                    if (g != null && g.active
                        && !t.optimizer$isTracking(player)) {
                        nextHidden.add(id);
                    }
                }
            }
        }

        s.hiddenBuffer = s.hidden;
        s.hidden = nextHidden;

        for (ServerPlayer player : targets) {
            finishExpansionRefresh(player);
        }


        if (++s.reports >= 20) {
            s.reports = 0;
            List<String> lines = new ArrayList<>();
            Map<Group, int[]> visible = new IdentityHashMap<>();

            for (Object obj : entities) {
                if (!(obj instanceof Tracked t)) continue;

                Entity e = t.optimizer$entity();

                if (!eligible(e)) continue;

                Cell cell = s.cellOf(e);
                Group g = next.get(cell);

                if (g == null || !g.active) continue;

                int[] counts = visible.computeIfAbsent(
                    g, key -> new int[targets.size()]);

                for (int i = 0; i < targets.size(); i++) {
                    if (t.optimizer$isTracking(targets.get(i))) {
                        counts[i]++;
                    }
                }
            }

            Set<Group> reported = Collections.newSetFromMap(
                new IdentityHashMap<>());

            for (var entry : next.entrySet()) {
                Group g = entry.getValue();

                if (!g.active || !reported.add(g)) continue;

                int[] counts = visible.getOrDefault(
                    g, new int[targets.size()]);

                for (int i = 0; i < targets.size(); i++) {
                    String line =
                        "Auto Cell=" + entry.getKey().label()
                        + " Player="
                        + targets.get(i).getScoreboardName()
                        + " Type=" + entry.getKey().type()
                        + " Cells=" + g.cells
                        + " Eligible=" + g.count
                        + " Limit=" + limits[i]
                        + " Selected="
                        + Math.min(g.selected.size(), limits[i])
                        + " Visible=" + counts[i];

                    lines.add(line);
                    System.out.println(
                        "[EntityOptimizer] " + line);
                }
            }

            s.stats = List.copyOf(lines);
        }
    }

    public static List<String> stats() {
        List<String> result = new ArrayList<>();

        for (State s : STATES.values()) {
            result.addAll(s.stats);
        }

        for (var entry : JOIN_TRACES.entrySet()) {
            ServerPlayer player = entry.getKey();
            JoinTrace trace = entry.getValue();

            if (player == null
                || !(player.level() instanceof ServerLevel level)
                || !level.players().contains(player)) {
                continue;
            }

            result.add(
                "Join Player=" + player.getScoreboardName()
                + " Window=" + (trace.open() ? "OPEN" : "CLOSED")
                + " Pairings=" + trace.total
                + " Cells=" + trace.cells.size()
                + " Overflow=" + trace.overflow);

            trace.cells.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>
                    comparingByValue().reversed())
                .limit(12)
                .forEach(c -> result.add(
                    "JoinCell " + c.getKey()
                    + " Pairings=" + c.getValue()));
        }

        return result;
    }

    public static void reset() {
        STATES.clear();
        JOIN_TRACES.clear();
        EXPANSIONS.clear();
        LAST_SETTING_CHANGE.clear();
    }
}
