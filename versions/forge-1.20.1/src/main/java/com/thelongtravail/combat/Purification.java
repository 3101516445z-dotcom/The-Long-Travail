package com.thelongtravail.combat;

import com.thelongtravail.config.EffectConfig;
import com.thelongtravail.effect.EffectNumbers;
import com.thelongtravail.registry.ModRegistry;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public final class Purification {
    public static double remainingMultiplier(LivingEntity target, DamageSource source) {
        // 数据包若同时加入两类，以魔法类为准，同一段伤害不重复减免。
        MobEffectInstance effect;
        boolean magic = source.is(DamageClassTags.MAGIC);
        if (magic) {
            effect = target.getEffect(ModRegistry.MAGIC_PURIFICATION.get());
        } else if (source.is(DamageClassTags.PHYSICAL)) {
            effect = target.getEffect(ModRegistry.PHYSICAL_PURIFICATION.get());
        } else {
            return 1;
        }
        if (effect == null) return 1;
        return EffectNumbers.remaining(
                effect.getAmplifier(),
                (magic ? EffectConfig.MAGIC_PER_LEVEL : EffectConfig.PHYSICAL_PER_LEVEL).get(),
                (magic ? EffectConfig.MAGIC_CAP : EffectConfig.PHYSICAL_CAP).get());
    }

    private Purification() {}
}
