package com.thelongtravail.mixin.flourishing;

import com.thelongtravail.config.Ability;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.flourishing.FlourishingHunger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(FoodData.class)
public abstract class FlourishingHungerMixin implements FlourishingHunger.FoodOwner {
    @Unique private ServerPlayer travail$owner;
    @Unique private static final String TRAVAIL_FOOD_REMAINDER = "TravailFlourishingFoodFraction";

    @Shadow private int foodLevel;
    @Shadow private float saturationLevel;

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

    @WrapOperation(
            method = "eat(IF)V",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(II)I"))
    private int travail$nutrition(int proposed, int limit, Operation<Integer> original) {
        double multiplier = travail$recoveryMultiplier();
        if (proposed <= foodLevel || multiplier == 1) return original.call(proposed, limit);
        if (multiplier == 0) return original.call(foodLevel, limit);

        var data = travail$owner.getPersistentData();
        double scaled =
                (proposed - foodLevel) * multiplier + data.getDouble(TRAVAIL_FOOD_REMAINDER);
        int whole = (int) scaled;
        data.putDouble(TRAVAIL_FOOD_REMAINDER, scaled - whole);
        return original.call(foodLevel + whole, limit);
    }

    @WrapOperation(
            method = "eat(IF)V",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(FF)F"))
    private float travail$saturation(float proposed, float limit, Operation<Float> original) {
        double multiplier = travail$recoveryMultiplier();
        if (proposed <= saturationLevel || multiplier == 1) return original.call(proposed, limit);
        return original.call(
                (float) (saturationLevel + (proposed - saturationLevel) * multiplier), limit);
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
