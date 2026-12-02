package com.thelongtravail.mixin.underworld;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.thelongtravail.underworld.AttackMobTypeContext;
import com.thelongtravail.underworld.UnderworldItems;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public abstract class UnderworldAttackMixin {
    @WrapMethod(method = "attack")
    private void travail$separateAttack(Entity target, Operation<Void> original) {
        try (var ignored = AttackMobTypeContext.suspend()) {
            original.call(target);
        }
    }

}
