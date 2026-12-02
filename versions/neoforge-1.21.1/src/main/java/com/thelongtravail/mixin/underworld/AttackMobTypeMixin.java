package com.thelongtravail.mixin.underworld;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.thelongtravail.underworld.AttackMobTypeContext;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.EntityTypePredicate;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityPredicate.class)
public abstract class AttackMobTypeMixin {
    @WrapOperation(method = "matches(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/critereon/EntityTypePredicate;matches(Lnet/minecraft/world/entity/EntityType;)Z"))
    private boolean travail$attackType(EntityTypePredicate predicate, EntityType<?> type,
            Operation<Boolean> original, @Local(argsOnly = true) Entity target) {
        if (AttackMobTypeContext.treatsAsUndead(target)) {
            var key = predicate.types().unwrapKey();
            if (key.filter(tag -> tag.equals(EntityTypeTags.UNDEAD)
                    || tag.equals(EntityTypeTags.SENSITIVE_TO_SMITE)).isPresent()) return true;
            if (key.filter(tag -> tag.equals(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS)
                    || tag.equals(EntityTypeTags.SENSITIVE_TO_IMPALING)).isPresent()) return false;
        }
        return original.call(predicate, type);
    }
}
