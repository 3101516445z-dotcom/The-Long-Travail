package com.thelongtravail.mixin.flourishing;

import com.thelongtravail.config.Ability;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.flourishing.FlourishingHunger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(FoodData.class)
public abstract class FlourishingHungerMixin implements FlourishingHunger.FoodOwner {
    @Unique private ServerPlayer travail$owner;
    @Unique private static final String TRAVAIL_FOOD_REMAINDER = "TravailFlourishingFoodFraction";

    @Override
    public void travail$bindOwner(Player player) {
        if (player instanceof ServerPlayer serverPlayer) travail$owner = serverPlayer;
    }

    @ModifyVariable(method = "addExhaustion", at = @At("HEAD"), argsOnly = true)
    private float travail$exhaustion(float amount) {
        if (!(amount > 0)
                || !Ability.exhaustion.enabled()
                || !FlourishingHunger.applies(travail$owner, false)) return amount;
        return (float) (amount * (1 + TravailConfig.FLOURISHING_EXHAUSTION_INCREASE.get()));
    }

    @WrapMethod(method = "add")
    private void travail$recovery(int nutrition, float saturation, Operation<Void> original) {
        double multiplier = travail$recoveryMultiplier();
        if (multiplier == 1) {
            original.call(nutrition, saturation);
            return;
        }

        if (nutrition > 0 && multiplier == 0) nutrition = 0;
        if (nutrition > 0) {
            var data = travail$owner.getPersistentData();
            double scaled = nutrition * multiplier + data.getDouble(TRAVAIL_FOOD_REMAINDER);
            nutrition = (int) scaled;
            data.putDouble(TRAVAIL_FOOD_REMAINDER, scaled - nutrition);
        }
        if (saturation > 0) saturation *= (float) multiplier;
        original.call(nutrition, saturation);
    }

    @Unique
    private double travail$recoveryMultiplier() {
        return Ability.food.enabled() && FlourishingHunger.applies(travail$owner, false)
                ? 1 - TravailConfig.FLOURISHING_FOOD_RECOVERY_REDUCTION.get()
                : 1;
    }

    @WrapOperation(
            method = "tick",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/entity/player/Player;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean travail$starvation(
            Player player, DamageSource source, float amount, Operation<Boolean> original) {
        return (!Ability.starvation.enabled() || !FlourishingHunger.applies(player, true))
                && original.call(player, source, amount);
    }
}
