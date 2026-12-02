package com.thelongtravail.mixin.flourishing;

import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.Level;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.thelongtravail.flourishing.FloralEvents;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Player.class)
public abstract class FloralFoodMixin {
    @WrapOperation(method = "eat", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/food/FoodData;eat(Lnet/minecraft/world/food/FoodProperties;)V"))
    private void travail$food(FoodData data, FoodProperties food, Operation<Void> original,
            Level level, ItemStack stack, FoodProperties properties) {
        FloralEvents.food(data, stack, (Player) (Object) this, () -> original.call(data, food));
    }
}
