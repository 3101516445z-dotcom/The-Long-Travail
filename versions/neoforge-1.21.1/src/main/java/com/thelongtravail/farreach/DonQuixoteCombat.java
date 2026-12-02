package com.thelongtravail.farreach;

import com.thelongtravail.TravailAspect;

import com.thelongtravail.api.TravailStateApi;
import com.thelongtravail.config.FarReachRelicsConfig;
import com.thelongtravail.equipment.CurioLookup;
import com.thelongtravail.integration.MaidIntegration;
import com.thelongtravail.registry.ModRegistry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;

public final class DonQuixoteCombat {
    private static final class Strike extends DamageSource {
        Strike(LivingEntity actor) {
            super(
                    com.thelongtravail.combat.DirectStrikeDamage.source(actor.level(), actor, actor)
                            .typeHolder(),
                    actor);
        }
    }

    public static DamageSource strikeSource(LivingEntity actor) {
        return new Strike(actor);
    }

    // 保留旧类型键供已有数据包使用；本模组新伤害统一由直击伤害来源工厂创建。
    public static final ResourceKey<DamageType> STRIKE =
            ResourceKey.create(
                    Registries.DAMAGE_TYPE,
                    ResourceLocation.fromNamespaceAndPath("the_long_travail", "don_quixote_strike"));

    public record Snapshot(
            double bonus,
            double maxHealth,
            double currentHealth,
            boolean strike,
            boolean witness) {}

    public static boolean equipped(ServerPlayer p) {
        return p.isAlive()
                && !p.isSpectator()
                && CurioLookup.hasFunctional(p, ModRegistry.DON_QUIXOTE);
    }

    public static boolean equipped(LivingEntity e) {
        return e instanceof ServerPlayer p ? equipped(p) : MaidIntegration.quixote(e);
    }

    public static int phase(LivingEntity e) {
        return e instanceof ServerPlayer p
                ? TravailStateApi.state(p, TravailAspect.FAR_REACH).phase()
                : MaidIntegration.quixotePhase(e);
    }

    private static LivingEntity attacker(DamageSource source) {
        return source.getEntity() instanceof ServerPlayer p
                ? p
                : MaidIntegration.quixoteAttacker(source);
    }

    public static boolean secondary(DamageSource source) {
        source = com.thelongtravail.combat.DamageIdentity.original(source);
        return source instanceof Strike || source.is(STRIKE);
    }

    public static double sizeBonus(double volume) {
        if (!Double.isFinite(volume) || volume <= 0) return 0;
        return Math.min(
                FarReachRelicsConfig.value("don_quixote.maxBonus"),
                Math.max(0, Math.cbrt(volume / .648) - 1)
                        * FarReachRelicsConfig.value("don_quixote.sizeFactor"));
    }

    public static Snapshot snapshot(LivingEntity target, DamageSource source) {
        LivingEntity p = attacker(source);
        if (p == null
                || p == target
                || !equipped(p)
                || secondary(source)
                || source.is(DamageTypes.THORNS)
                || com.thelongtravail.flourishing.FloralCombat.rose(source)) return null;
        double volume = (double) target.getBbWidth() * target.getBbWidth() * target.getBbHeight();
        var typeId =
                net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                        .getResourceKey(target.getType())
                        .map(net.minecraft.resources.ResourceKey::location)
                        .orElse(null);
        if (typeId != null) {
            String id = typeId.toString();
            for (String entry : FarReachRelicsConfig.SIZES.get()) {
                String[] parts = entry.split("=", 2);
                if (parts[0].equals(id)) {
                    volume = Double.parseDouble(parts[1]);
                    break;
                }
            }
        }
        double hp = target.getHealth(), ph = p.getHealth(), max = target.getMaxHealth();
        int stage = phase(p);
        boolean witness = stage == 2;
        boolean strike =
                stage == 1
                        && Double.isFinite(hp)
                        && Double.isFinite(ph)
                        && ph > 0
                        && hp >= ph * FarReachRelicsConfig.value("don_quixote.healthRatio");
        return new Snapshot(
                sizeBonus(volume), Double.isFinite(max) && max > 0 ? max : 0, hp, strike, witness);
    }

    public static void finish(
            LivingEntity target, DamageSource source, Snapshot snapshot, double damage) {
        LivingEntity p = attacker(source);
        if (snapshot == null
                || snapshot.maxHealth <= 0
                || !(damage > 0)
                || p == null
                || !equipped(p)) return;
        if (snapshot.witness
                && damage
                        > snapshot.maxHealth
                                * FarReachRelicsConfig.value("don_quixote.witnessThreshold"))
            DonQuixoteState.trigger(p, target);
        if (snapshot.strike
                && target.isAlive()
                && !target.isRemoved()
                && target.level() == p.level())
            strike(
                    p,
                    target,
                    com.thelongtravail.combat.DirectStrikeDamage.fromHealthSnapshot(
                            snapshot.currentHealth,
                            FarReachRelicsConfig.value("don_quixote.trueFraction")));
    }

    private static void strike(LivingEntity p, LivingEntity target, double amount) {
        if (!(amount > 0) || !Double.isFinite(amount)) return;
        if (target instanceof net.minecraft.world.entity.player.Player player
                && !(p instanceof ServerPlayer sp
                        ? sp.canHarmPlayer(player)
                        : MaidIntegration.canHarm(p, player))) return;
        if (!DonQuixoteState.tryStartStrikeInterval(p)) return;
        DamageSource source = strikeSource(p);
        int invulnerable = target.invulnerableTime;
        var state = (com.thelongtravail.mixin.combat.DamageReplayStateAccessor) target;
        float last = state.travail$lastHurt();
        try {
            target.hurt(source, (float) Math.min(Float.MAX_VALUE, amount));
        } finally {
            target.invulnerableTime =
                    com.thelongtravail.farreach.SunChaser.suppressed(target) ? 0 : invulnerable;
            state.travail$lastHurt(last);
        }
    }

    private DonQuixoteCombat() {}
}
