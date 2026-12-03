package com.thelongtravail.mixin.flourishing;

import com.thelongtravail.flourishing.FlourishingHunger;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class FlourishingFoodRestoreMixin {
    @Inject(method = "restoreFrom", at = @At("RETURN"))
    private void travail$rebindFoodOwner(CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        ((FlourishingHunger.FoodOwner) player.getFoodData()).travail$bindOwner(player);
    }
}
