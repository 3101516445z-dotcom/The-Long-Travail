package com.thelongtravail.mixin.underworld;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.thelongtravail.underworld.BookRevival;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.*;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerList.class)
public abstract class BookPlayerListMixin {
    @WrapOperation(method = "respawn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;findRespawnPositionAndUseSpawnBlock(ZLnet/minecraft/world/level/portal/DimensionTransition$PostDimensionTransition;)Lnet/minecraft/world/level/portal/DimensionTransition;"))
    private DimensionTransition travail$destination(ServerPlayer old, boolean keep,
            DimensionTransition.PostDimensionTransition after, Operation<DimensionTransition> original) {
        var state = BookRevival.respawn();
        if (state == null || state.old() != old) return original.call(old, keep, after);
        return new DimensionTransition(state.level(), state.position(), Vec3.ZERO,
                old.getYRot(), old.getXRot(), after);
    }

    @WrapOperation(
            method = "respawn",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/server/level/ServerPlayer;moveTo(DDDFF)V"))
    private void travail$position(
            ServerPlayer p,
            double x,
            double y,
            double z,
            float yaw,
            float pitch,
            Operation<Void> original) {
        var s = BookRevival.respawn();
        if (s == null || !p.getUUID().equals(s.old().getUUID()))
            original.call(p, x, y, z, yaw, pitch);
        else {
            p.setRespawnPosition(s.spawnDimension(), s.spawnPosition(), s.spawnAngle(), s.spawnForced(), false);
            original.call(
                    p,
                    s.position().x,
                    s.position().y,
                    s.position().z,
                    s.old().getYRot(),
                    s.old().getXRot());
        }
    }
}
