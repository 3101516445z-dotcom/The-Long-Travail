package com.thelongtravail.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public final class PurificationEffect extends MobEffect {
    public static final int DEFAULT_MAX_LEVEL = 5;

    public PurificationEffect(int color) {
        super(MobEffectCategory.BENEFICIAL, color);
    }
}
