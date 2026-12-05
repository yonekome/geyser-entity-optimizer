package lab.optimizer;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;

public final class FarmPolicy {
    public static OptimizerConfig CONFIG =
        OptimizerConfig.load();

    private static final Map<Level, List<Set<Integer>>> allowed =
        new WeakHashMap<>();

    public static boolean target(ServerPlayer player) {
        OptimizerConfig config = CONFIG;

        if (!config.enabled()) return false;

        return switch (config.targetMode()) {
            case "BEDROCK" ->
                FloodgateSupport.isBedrock(player.getUUID());

            case "MANUAL" ->
                config.players().contains(
                    player.getScoreboardName());

            case "BOTH" ->
                config.players().contains(
                    player.getScoreboardName())
                || FloodgateSupport.isBedrock(player.getUUID());

            case "ALL" -> true;

            default -> false;
        };
    }

    private record HotRegion(
        int index,
        double minX, double maxX,
        double minY, double maxY,
        double minZ, double maxZ
    ) {
        boolean contains(double x, double y, double z) {
            return x >= minX && x < maxX
                && y >= minY && y < maxY
                && z >= minZ && z < maxZ;
        }
    }

    private static final HotRegion[] EMPTY =
        new HotRegion[0];

    private static final Map<
        Object,
        IdentityHashMap<
            net.minecraft.world.entity.EntityType<?>,
            HotRegion[]
        >
    > REGION_CACHE = new HashMap<>();

    private static HotRegion[] candidates(Entity e) {
        var dimension = e.level().dimension();
        var type = e.getType();

        var cache = REGION_CACHE.get(dimension);

        if (cache == null) {
            cache = new IdentityHashMap<>();
            REGION_CACHE.put(dimension, cache);
        }

        HotRegion[] cached = cache.get(type);
        if (cached != null) return cached;

        String dimensionId =
            dimension.identifier().toString();

        String typeId = BuiltInRegistries.ENTITY_TYPE
            .getKey(type).toString();

        List<HotRegion> matches = new ArrayList<>();
        var regions = CONFIG.regions();

        for (int i = 0; i < regions.size(); i++) {
            var r = regions.get(i);

            if (!r.dimension().equals(dimensionId)
                || !r.entityTypes().contains(typeId)) {
                continue;
            }

            matches.add(new HotRegion(
                i,
                r.minX(), r.maxX(),
                r.minY(), r.maxY(),
                r.minZ(), r.maxZ()
            ));
        }

        HotRegion[] result = matches.isEmpty()
            ? EMPTY
            : matches.toArray(HotRegion[]::new);

        cache.put(type, result);

        return result;
    }

    public static int region(Entity e) {
        if (!CONFIG.enabled()
            || CONFIG.regions().isEmpty()
            || !(e instanceof Mob)
            || e.isPassenger()
            || e.isVehicle()) return -1;

        HotRegion[] regions = candidates(e);

        if (regions.length == 0) return -1;

        double x = e.getX();
        double y = e.getY();
        double z = e.getZ();

        for (HotRegion r : regions) {
            if (r.contains(x, y, z)) {
                return r.index();
            }
        }

        return -1;
    }

    private static List<Set<Integer>> emptySelections() {
        List<Set<Integer>> result = new ArrayList<>();

        for (int i = 0; i < CONFIG.regions().size(); i++) {
            result.add(new HashSet<>());
        }

        return result;
    }

    public static void update(
            Level level,
            List<? extends Set<Integer>> selected) {
        List<Set<Integer>> result = new ArrayList<>();

        for (Set<Integer> ids : selected) {
            result.add(new HashSet<>(ids));
        }

        allowed.put(level, result);
    }

    public static void clear(Level level) {
        allowed.remove(level);
        STATS.remove(level);
    }

    public static boolean hide(Entity e, ServerPlayer p) {
        if (!target(p)) return false;

        int region = region(e);
        if (region < 0) return AutoPolicy.hide(e, p);

        Set<Integer> ids = allowed.computeIfAbsent(
            e.level(), key -> emptySelections()).get(region);

        int id = e.getId();
        if (ids.contains(id)) return false;

        int limit = CONFIG.regions().get(region).maxVisible();

        if (ids.size() < limit && e.isAlive()) {
            ids.add(id);
            return false;
        }

        return true;
    }

    private static final Map<Level, List<String>> STATS =
        new WeakHashMap<>();

    public static void recordStats(
            Level level, List<String> values) {
        STATS.put(level, List.copyOf(values));
    }

    public static List<String> stats() {
        List<String> result = new ArrayList<>();

        for (List<String> values : STATS.values()) {
            result.addAll(values);
        }

        result.addAll(AutoPolicy.stats());
        return result;
    }

    public static String applyConfig(
            OptimizerConfig next, boolean online) {

        OptimizerConfig old = CONFIG;

        if (online) {
            if (!old.enabled() || !next.enabled()
                || !old.targetMode().equals(next.targetMode())
                || !old.players().equals(next.players())
                || old.regions().size()
                    != next.regions().size()) {
                return "All players must disconnect first.";
            }

            int increase = 0;

            for (int i = 0; i < old.regions().size(); i++) {
                var a = old.regions().get(i);
                var b = next.regions().get(i);

                if (!OptimizerConfig.withLimit(
                        a, b.maxVisible()).equals(b)) {
                    return "Region changes require logout.";
                }

                int delta =
                    b.maxVisible() - a.maxVisible();

                if (delta > 0) {
                    if (b.maxVisible() > 128) {
                        return "Online increase limit: 128.";
                    }
                    increase += delta;
                }
            }

            if (increase > 128) {
                return "Too many new visible entities.";
            }
        }

        CONFIG = next;
        REGION_CACHE.clear();
        STATS.clear();

        if (!online) {
            allowed.clear();
            AutoPolicy.reset();
        }

        return null;
    }

    public interface Tracked {
        Entity optimizer$entity();
        void optimizer$update(ServerPlayer player);
        boolean optimizer$isTracking(ServerPlayer player);
    }
}
