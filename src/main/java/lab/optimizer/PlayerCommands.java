package lab.optimizer;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class PlayerCommands {

    private static final String[] PRESETS = {
        "ultra", "light", "standard",
        "balanced", "visible", "high"
    };

    public static void register(
            CommandDispatcher<CommandSourceStack> dispatcher) {

        dispatcher.register(command("entityoptimizerself"));

        if (dispatcher.getRoot().getChild("eo") == null) {
            dispatcher.register(command("eo"));
        }
    }

    private static LiteralArgumentBuilder<CommandSourceStack>
            command(String name) {

        return Commands.literal(name)
            .requires(PermissionPredicates.custom(
                context ->
                    context.get(PermissionContext.ENTITY)
                        instanceof ServerPlayer p
                    && canUse(p),
                true))

            .executes(c -> status(c.getSource()))

            .then(Commands.literal("limit")
                .then(Commands.argument("count",
                    IntegerArgument.integer(1, 128))
                    .executes(c -> change(
                        c.getSource(),
                        IntegerArgument.getInteger(
                            c, "count")))))

            .then(Commands.literal("preset")
                .then(Commands.argument("name",
                    StringArgument.word())

                    .suggests(SuggestionProviders.serverOnly((server, c, builder) -> {
                        for (String preset : PRESETS) {
                            if (preset.startsWith(
                                    builder.getRemaining())) {
                                builder.suggest(preset);
                            }
                        }
                        return builder.buildFuture();
                    }))

                    .executes(c -> preset(
                        c.getSource(),
                        StringArgument.getString(
                            c, "name")))))

            .then(Commands.literal("reset")
                .executes(c -> change(
                    c.getSource(), null)));
    }

    private static boolean canUse(ServerPlayer p) {
        return FarmPolicy.target(p)
            && AutoPolicy.enabled();
    }

    private static int status(CommandSourceStack s) {
        if (!(s.getEntity() instanceof ServerPlayer p)
            || !canUse(p)) {
            return fail(s, "Not an optimization target.");
        }

        int current = AutoPolicy.playerLimit(p);
        int desired = AutoPolicy.desiredPlayerLimit(p);

        ok(s, "Entity Optimizer");
        ok(s, "Current limit: " + current);
        ok(s, "Saved limit: " + desired);
        ok(s, "Server default: "
            + AutoPolicy.defaultPlayerLimit());
        ok(s, "Maximum allowed: "
            + AutoPolicy.maxPlayerVisible());

        ok(s, AutoPolicy.expansionStatus(p));

        return 1;
    }

    private static int preset(
            CommandSourceStack s, String name) {

        int count = switch (name) {
            case "ultra" -> 4;
            case "light" -> 8;
            case "standard" -> 16;
            case "balanced" -> 32;
            case "visible" -> 64;
            case "high" -> 128;
            default -> -1;
        };

        if (count < 0) {
            return fail(s, "Unknown preset.");
        }

        return change(s, count);
    }

    private static int change(
            CommandSourceStack s, Integer requested) {

        if (!(s.getEntity() instanceof ServerPlayer p)
            || !canUse(p)) {
            return fail(s, "Not an optimization target.");
        }

        try {
            AutoPolicy.setPlayerLimit(p, requested);
            ok(s, "Your setting has been saved.");
            return status(s);

        } catch (Exception ex) {
            return fail(s,
                "Could not change setting: "
                + ex.getMessage());
        }
    }

    private static int ok(
            CommandSourceStack s, String message) {
        s.sendSuccess(
            () -> Component.literal(message), false);
        return 1;
    }

    private static int fail(
            CommandSourceStack s, String message) {
        s.sendFailure(Component.literal(message));
        return 0;
    }
}
