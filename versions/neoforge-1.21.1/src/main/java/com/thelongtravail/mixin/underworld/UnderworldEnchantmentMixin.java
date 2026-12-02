package com.thelongtravail.mixin.underworld;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.thelongtravail.underworld.AttackMobTypeContext;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.world.item.enchantment.Enchantment.class)
public abstract class UnderworldEnchantmentMixin {
    @WrapMethod(method = "modifyDamage")
    private void travail$damage(net.minecraft.server.level.ServerLevel level, int rank,
            net.minecraft.world.item.ItemStack stack, Entity victim, net.minecraft.world.damagesource.DamageSource source,
            org.apache.commons.lang3.mutable.MutableFloat damage, Operation<Void> original) {
        try (var ignored = AttackMobTypeContext.open(source.getEntity() instanceof LivingEntity actor ? actor : null, victim)) {
            original.call(level, rank, stack, victim, source, damage);
        }
    }

    @WrapMethod(method = "doPostAttack(Lnet/minecraft/server/level/ServerLevel;ILnet/minecraft/world/item/enchantment/EnchantedItemInUse;Lnet/minecraft/world/item/enchantment/EnchantmentTarget;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;)V")
    private void travail$post(net.minecraft.server.level.ServerLevel level, int rank,
            net.minecraft.world.item.enchantment.EnchantedItemInUse item, net.minecraft.world.item.enchantment.EnchantmentTarget side,
            Entity victim, net.minecraft.world.damagesource.DamageSource source, Operation<Void> original) {
        try (var ignored = AttackMobTypeContext.open(side == net.minecraft.world.item.enchantment.EnchantmentTarget.ATTACKER
                && source.getEntity() instanceof LivingEntity actor ? actor : null, victim)) {
            original.call(level, rank, item, side, victim, source);
        }
    }
}
