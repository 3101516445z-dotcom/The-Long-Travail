package com.thelongtravail.mixin.combat;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.thelongtravail.combat.DamageReplay;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LivingEntity.class)
public abstract class DamageReplayMixin {
    @org.spongepowered.asm.mixin.Shadow
    protected java.util.Stack<net.neoforged.neoforge.common.damagesource.DamageContainer>
            damageContainers;

    @WrapMethod(method = "getDamageAfterArmorAbsorb")
    private float travail$replayArmor(
            DamageSource source, float amount, Operation<Float> original) {
        return DamageReplay.active((LivingEntity) (Object) this, source)
                ? amount
                : original.call(source, amount);
    }

    @WrapMethod(method = "getDamageAfterMagicAbsorb")
    private float travail$replayMagic(
            DamageSource source, float amount, Operation<Float> original) {
        float result =
                DamageReplay.active((LivingEntity) (Object) this, source)
                        ? amount
                        : original.call(source, amount);
        var context =
                com.thelongtravail.combat.CombatContext.current(
                        (LivingEntity) (Object) this, source);
        if (context == null || damageContainers.empty()) return result;
        var container = damageContainers.peek();
        if (container.getSource() != source) return result;
        // NeoForge consumes the container after magic mitigation, including maid damage.
        float settled = context.beforeAbsorption(container.getNewDamage());
        container.setNewDamage(settled);
        return settled;
    }

    @WrapMethod(method = "isDamageSourceBlocked")
    private boolean travail$replayShield(DamageSource source, Operation<Boolean> original) {
        return !DamageReplay.active((LivingEntity) (Object) this, source) && original.call(source);
    }
}
