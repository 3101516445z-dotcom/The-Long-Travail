package com.thelongtravail.mixin.flourishing;

import com.thelongtravail.config.Ability;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.thelongtravail.flourishing.FlourishingHunger;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public abstract class FlourishingSprintMixin {
    @ModifyReturnValue(method = "hasEnoughFoodToStartSprinting", at = @At("RETURN"))
    private boolean travail$sprintWhileHungry(boolean original) {
        return original
                || Ability.sprint.enabled(true)
                        && FlourishingHunger.applies((LocalPlayer) (Object) this, true);
    }
}
