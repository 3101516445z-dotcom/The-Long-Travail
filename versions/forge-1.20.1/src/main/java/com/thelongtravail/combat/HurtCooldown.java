package com.thelongtravail.combat;

import net.minecraft.world.entity.LivingEntity;

import java.util.HashSet;
import java.util.Set;

// 仅清除原版受伤冷却，不解除独立无敌、免伤状态或上次受伤量记录。
public final class HurtCooldown {
    private static final ThreadLocal<Set<LivingEntity>> PENDING = new ThreadLocal<>();

    public static void clearAfterDamage(LivingEntity target) {
        Set<LivingEntity> pending = PENDING.get();
        if (pending == null) clear(target);
        else pending.add(target);
    }

    static void beginScope() {
        PENDING.set(new HashSet<>());
    }

    static void finishScope() {
        Set<LivingEntity> pending = PENDING.get();
        PENDING.remove();
        if (pending != null) pending.forEach(HurtCooldown::clear);
    }

    public static void clear(LivingEntity target) {
        target.invulnerableTime = 0;
    }

    public static final int EFFECTIVE_THRESHOLD = 10;

    public static int extend(int value, double bonus) {
        return (int)
                Math.min(
                        Integer.MAX_VALUE,
                        value + Math.round(Math.max(0, value - EFFECTIVE_THRESHOLD) * bonus));
    }

    private HurtCooldown() {}
}
