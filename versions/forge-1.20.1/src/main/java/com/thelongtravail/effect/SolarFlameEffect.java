package com.thelongtravail.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public final class SolarFlameEffect extends MobEffect {
    public SolarFlameEffect() {
        super(MobEffectCategory.HARMFUL, 0xFFAA32);
    }

    @Override
    public double getAttributeModifierValue(int amplifier, AttributeModifier modifier) {
        // 总值乘算会先给修饰量加 1。
        return 10.0 * (amplifier + 1) - 1.0;
    }
}
