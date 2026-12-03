package com.thelongtravail.mixin.flourishing;

import com.thelongtravail.flourishing.FlourishingHunger;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class FlourishingFoodOwnerMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void travail$bindFoodOwner(CallbackInfo ci) {
        Player player = (Player) (Object) this;
        ((FlourishingHunger.FoodOwner) player.getFoodData()).travail$bindOwner(player);
    }
}
