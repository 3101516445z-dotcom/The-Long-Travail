package com.thelongtravail.mixin.underworld;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.thelongtravail.underworld.SoulCollection;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LivingEntity.class)
public abstract class SoulCollectionMixin {
    @Unique private DamageSource travail$deathSource;

    // 经验先于物品事件结算，只在本次死亡的经验回调内保留致死来源。
    @WrapOperation(
            method = "dropAllDeathLoot",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;dropExperience("
                            + "Lnet/minecraft/world/entity/Entity;)V"))
    private void travail$experienceSource(
            LivingEntity target, net.minecraft.world.entity.Entity attacker, Operation<Void> original,
            @Local(argsOnly = true) DamageSource source) {
        DamageSource previous = travail$deathSource;
        travail$deathSource = source;
        try {
            original.call(target, attacker);
        } finally {
            travail$deathSource = previous;
        }
    }

    @ModifyArg(
            method = "dropExperience",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/ExperienceOrb;award("
                            + "Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;I)V"),
            index = 1)
    private Vec3 travail$experiencePosition(Vec3 original) {
        if (travail$deathSource == null) return original;
        var pos = SoulCollection.destination((LivingEntity) (Object) this, travail$deathSource);
        return pos == null ? original : pos;
    }
}
