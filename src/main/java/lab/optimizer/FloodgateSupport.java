package lab.optimizer;

import java.util.UUID;
import net.fabricmc.loader.api.FabricLoader;

public final class FloodgateSupport {

    private static final boolean INSTALLED =
        FabricLoader.getInstance()
            .isModLoaded("floodgate");

    private static boolean warned;

    public static boolean installed() {
        return INSTALLED;
    }

    public static boolean isBedrock(UUID uuid) {
        if (!INSTALLED) return false;

        try {
            return ApiAccess.isBedrock(uuid);

        } catch (RuntimeException | LinkageError ex) {
            if (!warned) {
                warned = true;
                System.err.println(
                    "[EntityOptimizer] Floodgate API error: "
                    + ex);
            }

            return false;
        }
    }

    private static final class ApiAccess {

        static boolean isBedrock(UUID uuid) {
            var api = org.geysermc.floodgate.api
                .FloodgateApi.getInstance();

            return api != null
                && api.isFloodgatePlayer(uuid);
        }
    }
}
