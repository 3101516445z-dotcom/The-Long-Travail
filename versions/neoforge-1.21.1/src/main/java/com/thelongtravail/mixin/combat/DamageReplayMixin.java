package com.thelongtravail.mixin.combat;

import com.thelongtravail.config.Ability;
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
        LivingEntity target = (LivingEntity) (Object) this;
        if (DamageReplay.active(target, source)) return amount;
        float remaining = original.call(source, amount);
        if (Ability.movingArmor.enabled()
                && target instanceof net.minecraft.world.entity.player.Player player
                && (player.isSprinting() || player.getAbilities().flying || player.isFallFlying())
                && com.thelongtravail.config.ModeEffectRules.diaryApplies(player)
                && com.thelongtravail.api.TravailStateApi.hasBoundlessMalice(player))
            return com.thelongtravail.combat.DamageReduction.weakenMitigation(
                    amount,
                    remaining,
                    com.thelongtravail.config.TravailConfig.BOUNDLESS_ARMOR.get());
        return remaining;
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
        float settled = context.limitHit(context.beforeAbsorption(container.getNewDamage()), false);
        container.setNewDamage(settled);
        return settled;
    }

    @WrapMethod(method = "isDamageSourceBlocked")
    private boolean travail$replayShield(DamageSource source, Operation<Boolean> original) {
        return !DamageReplay.active((LivingEntity) (Object) this, source) && original.call(source);
    }
}
