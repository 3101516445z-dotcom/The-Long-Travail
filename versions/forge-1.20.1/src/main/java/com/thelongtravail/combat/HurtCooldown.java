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

    private HurtCooldown() {}
}
