package com.thelongtravail.mixin.abyss;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.alchemy.PotionContents;
import com.thelongtravail.abyss.abundance.LiquefiedAbundance;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ThrownPotion.class)
public abstract class AbundanceLingeringPotionMixin {
    @WrapOperation(
            method = "makeAreaOfEffectCloud",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/entity/AreaEffectCloud;setPotionContents(Lnet/minecraft/world/item/alchemy/PotionContents;)V"),
            require = 1)
    private void travail$abundanceCloud(
            AreaEffectCloud cloud,
            PotionContents contents,
            Operation<Void> original) {
        ItemStack stack = ((ThrownPotion) (Object) this).getItem();
        var effects = contents.customEffects().stream()
                .map(effect -> LiquefiedAbundance.cloudEffect(stack, effect)).toList();
        original.call(cloud, new PotionContents(contents.potion(), contents.customColor(), effects));
    }
}
