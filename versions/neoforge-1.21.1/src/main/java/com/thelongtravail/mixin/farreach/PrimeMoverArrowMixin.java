package com.thelongtravail.mixin.farreach;

import com.thelongtravail.farreach.PrimeMover;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

@Mixin(AbstractArrow.class)
public abstract class PrimeMoverArrowMixin {
    // 只取一次附魔系统计算出的强度，保留其条件及模组修正。
    @ModifyExpressionValue(method = "doKnockback", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;modifyKnockback("
                    + "Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;"
                    + "Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;F)F"))
    private float travail$knockback(float strength, LivingEntity target) {
        return PrimeMover.takeKnockback((AbstractArrow) (Object) this, target, strength) ? 0 : strength;
    }
}
