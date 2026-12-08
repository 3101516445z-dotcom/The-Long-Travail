package com.thelongtravail.combat;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

// 来源身份与注册伤害类型独立；普通直击仍可触发追击。
public final class DerivedDamage extends DamageSource {
    public enum Origin {
        SUN,
        QUIXOTE,
        LORENTZ,
        ROSE,
        INSIGHT
    }

    private final Origin origin;

    public DerivedDamage(Origin origin, DamageSource base, LivingEntity actor) {
        super(base.typeHolder(), actor);
        this.origin = origin;
    }

    public static DamageSource direct(Origin origin, LivingEntity actor) {
        return new DerivedDamage(
                origin, DirectStrikeDamage.source(actor.level(), actor, actor), actor);
    }

    public static void hurtPreservingCooldown(
            LivingEntity target,
            net.minecraft.world.entity.Entity hit,
            DamageSource source,
            float amount,
            boolean clearFirst) {
        int cooldown = target.invulnerableTime;
        var state = (com.thelongtravail.mixin.combat.DamageReplayStateAccessor) target;
        float last = state.travail$lastHurt();
        try {
            if (clearFirst) HurtCooldown.clear(target);
            hit.hurt(source, amount);
        } finally {
            target.invulnerableTime =
                    com.thelongtravail.farreach.SunChaser.suppressed(target) ? 0 : cooldown;
            state.travail$lastHurt(last);
        }
    }

    public static boolean matches(DamageSource source, Origin origin) {
        return DamageIdentity.original(source) instanceof DerivedDamage hit && hit.origin == origin;
    }

    public static boolean allowsTriggers(DamageSource source, boolean replay) {
        source = DamageIdentity.original(source);
        return !replay
                && !(source instanceof DerivedDamage)
                && !source.is(com.thelongtravail.farreach.DonQuixoteCombat.STRIKE)
                && !InsightRetaliation.isRetaliation(source);
    }
}
