package com.thelongtravail.mixin.farreach;

import com.thelongtravail.farreach.PrimeMover;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

@Mixin(AbstractArrow.class)
public abstract class PrimeMoverArrowMixin {
    @WrapWithCondition(method = "onHitEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;push(DDD)V"))
    private boolean travail$knockback(LivingEntity target, double x, double y, double z) {
        return !PrimeMover.takesKnockback((AbstractArrow) (Object) this, target);
    }
}
