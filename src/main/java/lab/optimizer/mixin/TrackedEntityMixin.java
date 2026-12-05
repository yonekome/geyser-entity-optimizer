package lab.optimizer.mixin;

import lab.optimizer.FarmPolicy;
import lab.optimizer.AutoPolicy;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets =
    "net.minecraft.server.level.ChunkMap$TrackedEntity",
    remap = false)
public abstract class TrackedEntityMixin
        implements FarmPolicy.Tracked {

    @Shadow @Final
    private Entity entity;

    @Shadow @Final
    private java.util.Set<?> seenBy;

    @Unique
    public boolean optimizer$isTracking(ServerPlayer player) {
        return seenBy.contains(player.connection);
    }

    @Shadow
    public abstract void removePlayer(ServerPlayer player);

    @Shadow
    public abstract void updatePlayer(ServerPlayer player);

    @Unique
    public Entity optimizer$entity() {
        return entity;
    }

    @Unique
    public void optimizer$update(ServerPlayer player) {
        updatePlayer(player);
    }

    @Inject(method = "updatePlayer", at = @At("HEAD"),
        cancellable = true)
    private void optimizer$filter(ServerPlayer player,
                                  CallbackInfo ci) {
        AutoPolicy.beginJoinTrace(entity, player);

        if (FarmPolicy.hide(entity, player)) {
            if (optimizer$isTracking(player)) {
                removePlayer(player);
            }
            ci.cancel();
            return;
        }

        if (!optimizer$isTracking(player)
            && AutoPolicy.deferPairing(entity, player)) {
            ci.cancel();
        }
    }

    @Inject(
        method = "updatePlayer",
        at = @At(
            value = "INVOKE",
            target =
                "Lnet/minecraft/server/level/ServerEntity;"
                + "addPairing("
                + "Lnet/minecraft/server/level/ServerPlayer;)V",
            shift = At.Shift.AFTER
        )
    )
    private void optimizer$recordPairing(
            ServerPlayer player, CallbackInfo ci) {

        AutoPolicy.recordPairing(entity, player);
        AutoPolicy.recordExpansionPairing(entity, player);

    }
}
