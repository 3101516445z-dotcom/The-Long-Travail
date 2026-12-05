package com.thelongtravail.runtime.attributes;

public final class FlourishingBonus {
    public static int extraHealth(int biomeCount, int step) {
        return Math.max(0, biomeCount) / Math.max(1, step);
    }

    public static double healing(int biomeCount, int step, double perStep, int cap) {
        return calculate(biomeCount / Math.max(1, step), perStep, cap);
    }

    public static double calculate(int biomeCount, double perBiome, int cap) {
        double bonus = Math.max(0, biomeCount) * Math.max(0, perBiome);
        return cap > 0 ? Math.min(bonus, cap) : bonus;
    }

    private FlourishingBonus() {}
}
