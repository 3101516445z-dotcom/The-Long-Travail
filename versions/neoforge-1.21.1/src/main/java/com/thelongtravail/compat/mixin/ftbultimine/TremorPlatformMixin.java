package com.thelongtravail.compat.mixin.ftbultimine;

import com.thelongtravail.compat.ftbultimine.TremorUltimine;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "dev.ftb.mods.ftbultimine.rightclick.RightClickDispatcher", remap = false)
public abstract class TremorPlatformMixin {
    @Inject(method = "dispatchRightClick", at = @At("HEAD"), cancellable = true, remap = false)
    private void travail$batch(
            dev.ftb.mods.ftbultimine.api.shape.ShapeContext context,
            InteractionHand hand,
            @Coerce Object data,
            CallbackInfoReturnable<Integer> cir) {
        if (TremorUltimine.dispatching())
            cir.setReturnValue(TremorUltimine.batch(context.player(), data));
    }
}
