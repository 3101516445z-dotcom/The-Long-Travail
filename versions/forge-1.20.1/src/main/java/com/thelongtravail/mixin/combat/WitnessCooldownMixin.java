package com.thelongtravail.mixin.combat;

import com.thelongtravail.config.Ability;
import com.thelongtravail.api.TravailStateApi;
import com.thelongtravail.combat.HurtCooldown;
import com.thelongtravail.config.TravailConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class WitnessCooldownMixin {
    @WrapOperation(
            method = "hurt",
            at =
                    @At(
                            value = "FIELD",
                            target = "Lnet/minecraft/world/entity/LivingEntity;invulnerableTime:I",
                            opcode = Opcodes.PUTFIELD),
            require = 1,
            allow = 1)
    private void travail$newCooldown(LivingEntity entity, int value, Operation<Void> original) {
        if (entity instanceof Player player
                && Ability.frames.enabled()
                && TravailStateApi.hasBoundlessWitness(player))
            value = HurtCooldown.extend(value, TravailConfig.BOUNDLESS_COOLDOWN.get());
        original.call(entity, value);
    }
}
