package com.thelongtravail.effect;

// amplifier 从零开始，先提升到 double 再换算实际等级，避免高等级溢出。
public final class EffectNumbers {
    public static double remaining(int amplifier, double perLevel, double cap) {
        return 1 - Math.min(cap, (1.0 + Math.max(0, amplifier)) * perLevel);
    }

    public static double solarModifier(int amplifier, double multiplier) {
        // 总值乘算先给修饰量加 1；Ⅱ级及以上沿用原高等级规则。
        return (amplifier == 0 ? multiplier : 10.0 * (1.0 + amplifier)) - 1;
    }

    public static double erosionModifier(int amplifier, double perLevel) {
        return -Math.min(1, (1.0 + amplifier) * perLevel);
    }

    private EffectNumbers() {}
}
