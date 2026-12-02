package com.thelongtravail.mixin.flourishing;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.thelongtravail.flourishing.FloralEvents;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "net.minecraft.world.effect.PoisonMobEffect")
public abstract class FloralPoisonMixin {
    @WrapMethod(method = "applyEffectTick")
    private boolean travail$poison(LivingEntity entity, int amplifier, Operation<Boolean> original) {
        var old = FloralEvents.poisonScope(entity);
        try {
            return original.call(entity, amplifier);
        } finally {
            FloralEvents.restorePoison(old);
        }
    }
}
