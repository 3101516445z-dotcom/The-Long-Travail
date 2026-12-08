package com.thelongtravail.mixin.flourishing;

import com.thelongtravail.api.TravailStateApi;
import com.thelongtravail.config.Ability;
import com.thelongtravail.config.ModeEffectRules;
import com.thelongtravail.config.TravailConfig;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ImmortalBudHurtMixin {
    @Inject(method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V", at = @At("HEAD"), cancellable = true)
    private void travail$preventBreak(
            int amount,
            net.minecraft.server.level.ServerLevel level,
            net.minecraft.world.entity.LivingEntity wearer,
            java.util.function.Consumer<net.minecraft.world.item.Item> onBreak,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        // hurt() 根据局部计算值判断破损，仅阻止损伤写入不足以保护物品。
        if (amount > 0
                && com.thelongtravail.item.ItemDurabilityProtection.protects(
                        (ItemStack) (Object) this)) ci.cancel();
    }

    @ModifyVariable(
            method =
                    "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0)
    private int travail$helmetWear(
            int amount,
            int original,
            net.minecraft.server.level.ServerLevel level,
            net.minecraft.world.entity.LivingEntity wearer,
            java.util.function.Consumer<net.minecraft.world.item.Item> onBreak) {
        if (amount <= 0
                || !(wearer instanceof ServerPlayer player)
                || player.getItemBySlot(EquipmentSlot.HEAD) != (Object) this
                || !Ability.helmetWear.enabled()
                || !ModeEffectRules.diaryApplies(player)
                || !TravailStateApi.hasDeepValleyMalice(player)) return amount;
        return (int)
                Math.min(
                        Integer.MAX_VALUE,
                        (long) amount * TravailConfig.VALLEY_HELMET_WEAR_MULTIPLIER.get());
    }
}
