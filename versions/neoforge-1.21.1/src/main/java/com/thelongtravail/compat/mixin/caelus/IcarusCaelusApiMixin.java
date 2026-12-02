package com.thelongtravail.compat.mixin.caelus;

import com.thelongtravail.farreach.icarus.IcarusFlight;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.illusivesoulworks.caelus.api.CaelusApi;

@Pseudo
@Mixin(targets = "com.illusivesoulworks.caelus.common.CaelusApiImpl", remap = false)
public abstract class IcarusCaelusApiMixin {
    @Inject(
            method =
                    "canFallFly(Lnet/minecraft/world/entity/LivingEntity;)Lcom/illusivesoulworks/caelus/api/CaelusApi$TriState;",
            at = @At("RETURN"),
            cancellable = true,
            remap = false)
    private void travail$icarusSource(
            LivingEntity entity, CallbackInfoReturnable<CaelusApi.TriState> cir) {
        if (com.thelongtravail.compat.OptionalCompatState.CAELUS.enabled()
                && cir.getReturnValue() == CaelusApi.TriState.DEFAULT
                && IcarusFlight.equipped(entity)) cir.setReturnValue(CaelusApi.TriState.ALLOW);
    }
}
