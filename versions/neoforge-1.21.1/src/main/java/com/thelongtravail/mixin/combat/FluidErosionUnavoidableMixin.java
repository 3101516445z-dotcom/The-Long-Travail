package com.thelongtravail.mixin.combat;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.thelongtravail.combat.CombatContext;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = CommonHooks.class, remap = false)
public abstract class FluidErosionUnavoidableMixin {
    @WrapMethod(method = "onEntityIncomingDamage", remap = false)
    private static boolean travail$incoming(LivingEntity entity, DamageContainer damage, Operation<Boolean> original) {
        CombatContext context = CombatContext.current(entity, damage.getSource());
        if (context == null) return original.call(entity, damage);
        if (!context.prepareAttack(damage.getNewDamage()) || context.blocked()) return true;
        damage.setNewDamage(context.prepareHurt(damage.getNewDamage()));
        if (original.call(entity, damage)) {
            context.observeCancellation();
            if (!context.overridesCancellation()) return true;
        }
        damage.setNewDamage(context.finishHurt(damage.getNewDamage()));
        return false;
    }

    @WrapMethod(method = "onLivingDamagePre", remap = false)
    private static float travail$damage(LivingEntity entity, DamageContainer damage, Operation<Float> original) {
        CombatContext context = CombatContext.current(entity, damage.getSource());
        if (context == null) return original.call(entity, damage);
        return context.blocked()
                ? 0
                : context.limitHit(context.finishDamage(original.call(entity, damage)), true);
    }
}
