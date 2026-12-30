package lab.optimizer;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.server.permissions.PermissionCheck;

import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.arguments.IntegerArgument;

public final class OptimizerCommands implements ModInitializer {

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register(
            (dispatcher, context, environment) -> {

            PlayerCommands.register(dispatcher);


            dispatcher.register(
                Commands.literal("entityoptimizer")
                .requires(Commands.hasPermission(
                    new PermissionCheck.Require(
                        Permissions.COMMANDS_ADMIN)))

                .executes(c -> status(c.getSource()))

                .then(Commands.literal("status")
                    .executes(c -> status(c.getSource())))

                .then(Commands.literal("stats")
                    .executes(c -> stats(c.getSource())))

                .then(Commands.literal("reload")
                    .executes(c -> reload(c.getSource())))

                .then(Commands.literal("enable")
                    .executes(c -> toggle(c.getSource(), true)))

                .then(Commands.literal("disable")
                    .executes(c -> toggle(c.getSource(), false)))

                .then(Commands.literal("limit")
                    .then(Commands.argument("region",
                            StringArgument.string())
                        .then(Commands.argument("count",
                                IntegerArgument.integer(1, 4096))
                            .executes(c -> limit(
                                c.getSource(),
                                StringArgument.getString(
                                    c, "region"),
                                IntegerArgument.getInteger(
                                    c, "count"))))))
            );
        });
    }

    private static boolean online(CommandSourceStack s) {
        return !s.getServer().getPlayerList()
            .getPlayers().isEmpty();
    }

    private static int ok(CommandSourceStack s, String msg) {
        s.sendSuccess(() -> Component.literal(msg), false);
        return 1;
    }

    private static int fail(CommandSourceStack s, String msg) {
        s.sendFailure(Component.literal(msg));
        return 0;
    }

    private static int status(CommandSourceStack s) {
        var config = FarmPolicy.CONFIG;

        ok(s, "Entity Optimizer v0.9.1-alpha");
        ok(s, "Enabled: " + config.enabled());
        ok(s, "Target mode: " + config.targetMode());
        ok(s, "Floodgate installed: "
            + FloodgateSupport.installed());
        ok(s, "Players: " + config.players());
        ok(s, "Auto detection enabled: "
            + AutoPolicy.enabled());
        ok(s, "Default visibility limit: "
            + AutoPolicy.defaultPlayerLimit());
        ok(s, "Maximum player limit: "
            + AutoPolicy.maxPlayerVisible());

        for (var player : s.getServer().getPlayerList()
                .getPlayers()) {
            ok(s, "Player=" + player.getScoreboardName()
                + " UUID=" + player.getUUID()
                + " Target=" + FarmPolicy.target(player)
                + " AutoLimit=" + AutoPolicy.playerLimit(player)
                + " SavedLimit="
                + AutoPolicy.desiredPlayerLimit(player)
                + " " + AutoPolicy.expansionStatus(player));
        }
        ok(s, "Refresh interval: "
            + config.refreshIntervalTicks() + " ticks");

        for (var r : config.regions()) {
            ok(s, "Region: " + r.name()
                + " | " + r.dimension()
                + " | Types: " + r.entityTypes()
                + " | Limit: " + r.maxVisible());
        }

        return 1;
    }

    private static int stats(CommandSourceStack s) {
        var values = FarmPolicy.stats();

        if (values.isEmpty()) {
            return ok(s, "No recent statistics.");
        }

        ok(s, "Latest periodic statistics:");

        for (String value : values) {
            ok(s, value);
        }

        return 1;
    }

    private static int apply(
            CommandSourceStack s,
            OptimizerConfig next,
            String message) {

        String error =
            FarmPolicy.applyConfig(next, online(s));

        if (error != null) {
            return fail(s, error);
        }

        return ok(s, message);
    }

    private static int reload(CommandSourceStack s) {
        try {
            return apply(s,
                OptimizerConfig.loadStrict(),
                "Configuration reloaded.");
        } catch (Exception ex) {
            return fail(s, "Reload rejected: "
                + ex.getMessage());
        }
    }

    private static int toggle(
            CommandSourceStack s, boolean enabled) {

        if (online(s)) {
            return fail(s,
                "All players must disconnect first.");
        }

        try {
            var next = enabled
                ? OptimizerConfig.loadStrict().withEnabled(true)
                : FarmPolicy.CONFIG.withEnabled(false);

            return apply(s, next,
                "Enabled: " + enabled + " (runtime only)");
        } catch (Exception ex) {
            return fail(s, ex.getMessage());
        }
    }

    private static int limit(
            CommandSourceStack s, String name, int count) {

        try {
            return apply(s,
                FarmPolicy.CONFIG.withLimit(name, count),
                "Region " + name
                + " visibility limit: " + count
                + " (runtime only)");
        } catch (Exception ex) {
            return fail(s, ex.getMessage());
        }
    }
}
