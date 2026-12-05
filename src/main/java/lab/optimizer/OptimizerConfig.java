package lab.optimizer;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;

public record OptimizerConfig(
    Boolean enabled,
    String targetMode,
    Set<String> players,
    Integer refreshIntervalTicks,
    List<Region> regions
) {
    public record Region(
        String name,
        Boolean enabled,
        String dimension,
        Set<String> entityTypes,
        Integer maxVisible,
        Double minX, Double maxX,
        Double minY, Double maxY,
        Double minZ, Double maxZ
    ) {
        public boolean contains(double x, double y, double z) {
            return x >= minX && x < maxX
                && y >= minY && y < maxY
                && z >= minZ && z < maxZ;
        }

        public boolean overlaps(Region r) {
            return dimension.equals(r.dimension)
                && minX < r.maxX && maxX > r.minX
                && minY < r.maxY && maxY > r.minY
                && minZ < r.maxZ && maxZ > r.minZ;
        }
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new IllegalArgumentException(message);
    }

    private static boolean bounds(Double min, Double max) {
        return min != null && max != null
            && Double.isFinite(min)
            && Double.isFinite(max)
            && min < max;
    }

    private static boolean validId(String id) {
        return id != null
            && id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+");
    }

    public static OptimizerConfig loadStrict() throws Exception {
        Path path = FabricLoader.getInstance()
            .getConfigDir().resolve("entityoptimizer.json");

        try (var reader = Files.newBufferedReader(path)) {
            OptimizerConfig c = new Gson()
                .fromJson(reader, OptimizerConfig.class);

            require(c != null && c.enabled != null,
                "Missing enabled");

            String mode = c.targetMode == null
                ? "MANUAL" : c.targetMode;

            require(Set.of(
                    "BEDROCK", "MANUAL", "BOTH", "ALL"
                ).contains(mode),
                "Invalid targetMode");
            require(c.players != null
                && c.players.stream().allMatch(
                    p -> p != null && !p.isBlank()),
                "Invalid players");
            require(c.refreshIntervalTicks != null
                && c.refreshIntervalTicks >= 1
                && c.refreshIntervalTicks <= 200,
                "Invalid refresh interval");
            require(c.regions != null, "Missing regions");

            Set<String> names = new HashSet<>();
            List<Region> active = new ArrayList<>();

            for (Region r : c.regions) {
                require(r != null && r.name != null
                    && !r.name.isBlank()
                    && names.add(r.name),
                    "Invalid or duplicate region name");

                require(r.enabled != null, "Missing enabled");
                require(validId(r.dimension), "Invalid dimension");

                require(r.entityTypes != null
                    && !r.entityTypes.isEmpty()
                    && r.entityTypes.stream()
                        .allMatch(OptimizerConfig::validId),
                    "Invalid entityTypes");

                require(r.maxVisible != null
                    && r.maxVisible >= 1
                    && r.maxVisible <= 4096,
                    "Invalid maxVisible");

                require(bounds(r.minX, r.maxX)
                    && bounds(r.minY, r.maxY)
                    && bounds(r.minZ, r.maxZ),
                    "Invalid region bounds");

                if (r.enabled) {
                    for (Region other : active) {
                        require(!r.overlaps(other),
                            "Overlapping regions: " + r.name);
                    }
                    active.add(r);
                }
            }

            System.out.println(
                "[EntityOptimizer] Config loaded: enabled="
                + c.enabled
                + " targetMode=" + mode
                + " players=" + c.players.size()
                + " regions=" + active.size()
                + " interval=" + c.refreshIntervalTicks);

            return new OptimizerConfig(
                c.enabled, mode, Set.copyOf(c.players),
                c.refreshIntervalTicks, List.copyOf(active));

        }
    }

    public static OptimizerConfig load() {
        try {
            Path path = FabricLoader.getInstance()
                .getConfigDir().resolve("entityoptimizer.json");

            ConfigDefaults.createIfMissing(path,
                new OptimizerConfig(
                    true, "BEDROCK", Set.of(), 10, List.of()));

            return loadStrict();
        } catch (Exception ex) {
            System.err.println(
                "[EntityOptimizer] Optimization disabled: "
                + ex.getMessage());

            return new OptimizerConfig(
                false, "MANUAL", Set.of(), 10, List.of());
        }
    }

    public OptimizerConfig withEnabled(boolean value) {
        return new OptimizerConfig(
            value, targetMode, players, refreshIntervalTicks, regions);
    }

    public static Region withLimit(Region r, int limit) {
        return new Region(
            r.name(), r.enabled(), r.dimension(),
            r.entityTypes(), limit,
            r.minX(), r.maxX(),
            r.minY(), r.maxY(),
            r.minZ(), r.maxZ());
    }

    public OptimizerConfig withLimit(String name, int limit) {
        List<Region> result = new ArrayList<>();
        boolean found = false;

        for (Region r : regions) {
            if (r.name().equals(name)) {
                result.add(withLimit(r, limit));
                found = true;
            } else {
                result.add(r);
            }
        }

        if (!found) {
            throw new IllegalArgumentException(
                "Unknown region: " + name);
        }

        return new OptimizerConfig(
            enabled, targetMode, players, refreshIntervalTicks,
            List.copyOf(result));
    }
}
