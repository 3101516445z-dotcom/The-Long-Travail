package com.thelongtravail.runtime.effects;

import com.thelongtravail.config.Ability;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import com.thelongtravail.TravailAspect;
import com.thelongtravail.abyss.SeaBottle;
import com.thelongtravail.common.TickDurations;
import com.thelongtravail.common.weighted.WeightedTable;
import com.thelongtravail.config.ModeEffectRules;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.equipment.TravailCurios;
import com.thelongtravail.flourishing.FloralCombat;
import com.thelongtravail.journey.LongTravailData;
import com.thelongtravail.journey.PlayerJourneyData;
import com.thelongtravail.runtime.attributes.FlourishingBonus;
import com.thelongtravail.runtime.pools.EffectEntry;
import com.thelongtravail.runtime.pools.RuntimePools;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.*;

public final class TravailEffectActions {
    private static final String FLYING_PROJECTILE = "LongTravailFlyingProjectile";
    private static final String ATTACK_CLEANSE_COOLDOWN = "AttackCleanseCooldown";
    private static final ThreadLocal<java.util.Set<java.util.UUID>> ATTACK_CLEANSE_ACTIVE =
            new ThreadLocal<>();
    private static final String VALLEY_SWIFTNESS_COOLDOWN = "ValleySwiftnessCooldown";
    private static final String VALLEY_RANDOM_EFFECT_COOLDOWN = "ValleyRandomEffectCooldown";

    public static void processBeingAttacked(ServerPlayer player) {
        ItemStack travail = TravailCurios.stack(player);
        if (travail.isEmpty() || !ModeEffectRules.diaryApplies(player)) return;
        RandomSource random = player.getRandom();
        if (!LongTravailData.hasWitness(travail, TravailAspect.FAR_REACH)) {
            if (Ability.hitAll.enabled()
                    && random.nextDouble() < TravailConfig.FAR_ALL_CLEAR_CHANCE.get())
                BeneficialEffects.removeAll(player, true);
            else if (Ability.hitBuff.enabled()) BeneficialEffects.removeRandom(player, true);
            if (Ability.hitFrames.enabled()
                    && random.nextDouble() < TravailConfig.FAR_HIT_HURT_COOLDOWN_CLEAR_CHANCE.get())
                com.thelongtravail.combat.HurtCooldown.clearAfterDamage(player);
        }
        if (!LongTravailData.hasWitness(travail, TravailAspect.DEEP_VALLEY)
                && Ability.visual.enabled()
                && random.nextDouble() < TravailConfig.VALLEY_VISUAL_DEPRIVATION_CHANCE.get()) {
            VisualDeprivation.start(
                    player,
                    secondsToTicks(TravailConfig.VALLEY_VISUAL_DEPRIVATION_DURATION_SECONDS.get()));
        }
    }

    public static void processSuccessfulAttack(ServerPlayer player) {
        processSuccessfulAttack(player, null, 0);
    }

    public static void processSuccessfulAttack(
            ServerPlayer player, LivingEntity target, double healthLoss) {
        ItemStack travail = TravailCurios.stack(player);
        if (travail.isEmpty()) return;
        RandomSource random = player.getRandom();
        processAttackCleanse(player, travail, random);
        if (ModeEffectRules.diaryApplies(player)
                && !LongTravailData.hasWitness(travail, TravailAspect.FAR_REACH)
                && Ability.attackFrames.enabled()
                && random.nextDouble() < TravailConfig.FAR_ATTACK_HURT_COOLDOWN_CLEAR_CHANCE.get())
            com.thelongtravail.combat.HurtCooldown.clearAfterDamage(player);
        if (!LongTravailData.hasWitness(travail, TravailAspect.DEEP_VALLEY)) {
            if (!ModeEffectRules.diaryApplies(player)) return;
            if (target != null && target.isAlive()) {
                int duration =
                        TickDurations.ceilNonNegative(
                                TravailConfig.VALLEY_INVISIBILITY_SECONDS.get());
                if (Ability.invisibility.enabled() && duration > 0)
                    EffectInsertion.addOrGet(
                            target,
                            new MobEffectInstance(MobEffects.INVISIBILITY, duration),
                            player);
                double add =
                        Math.ceil(healthLoss * TravailConfig.VALLEY_DAMAGE_ABSORPTION_RATIO.get());
                if (Ability.enemyShield.enabled() && add > 0)
                    OverflowHealing.addAbsorption(target, (float) Math.min(Float.MAX_VALUE, add));
            }
            if (Ability.stiff.enabled()
                    && random.nextDouble() < TravailConfig.VALLEY_STIFF_CHANCE.get()) {
                StiffState.start(
                        player, secondsToTicks(TravailConfig.VALLEY_STIFF_DURATION_SECONDS.get()));
            }
        } else {
            long now = player.level().getGameTime();
            if (Ability.swiftness.enabled()
                    && startValleyCooldown(
                            travail,
                            VALLEY_SWIFTNESS_COOLDOWN,
                            now,
                            TravailConfig.VALLEY_SWIFTNESS_COOLDOWN_SECONDS.get())
                    && AutomaticEffectBudget.acquire(player))
                EffectChanges.add(
                        player,
                        new MobEffectInstance(
                                MobEffects.MOVEMENT_SPEED,
                                secondsToTicks(
                                        TravailConfig.VALLEY_SWIFTNESS_DURATION_SECONDS.get()),
                                TravailConfig.VALLEY_SWIFTNESS_LEVEL.get() - 1));
            if (Ability.randomBuff.enabled()
                    && startValleyCooldown(
                            travail,
                            VALLEY_RANDOM_EFFECT_COOLDOWN,
                            now,
                            TravailConfig.VALLEY_RANDOM_EFFECT_COOLDOWN_SECONDS.get())) {
                for (int i = 0; i < TravailConfig.VALLEY_RANDOM_EFFECT_COUNT.get(); i++) {
                    grantRandomBeneficial(
                            player,
                            RuntimePools.current().valley(),
                            secondsToTicks(
                                    TravailConfig.VALLEY_RANDOM_EFFECT_DURATION_SECONDS.get()));
                }
            }
        }
    }

    private static boolean startValleyCooldown(
            ItemStack travail, String key, long now, double seconds) {
        if (LongTravailData.isCooldownActive(travail, key, now)) return false;
        if (seconds > 0) LongTravailData.startCooldown(travail, key, now, secondsToTicks(seconds));
        return true;
    }

    static void processAttackCleanse(ServerPlayer player, ItemStack travail, RandomSource random) {
        if (!ModeEffectRules.diaryApplies(player)
                || LongTravailData.hasWitness(travail, TravailAspect.FAR_REACH)) return;
        var active = ATTACK_CLEANSE_ACTIVE.get();
        var id = player.getUUID();
        if (active != null && active.contains(id)) return;
        if (!Ability.attackBuff.enabled()) return;
        double seconds = TravailConfig.FAR_ATTACK_COOLDOWN_SECONDS.get();
        int cooldown = seconds <= 0 ? 0 : secondsToTicks(seconds);
        long now = player.level().getGameTime();
        if (cooldown > 0 && LongTravailData.isCooldownActive(travail, ATTACK_CLEANSE_COOLDOWN, now))
            return;
        if (random.nextDouble() >= TravailConfig.FAR_ATTACK_CLEAR_CHANCE.get()) return;
        if (active == null) {
            active = new java.util.HashSet<>();
            ATTACK_CLEANSE_ACTIVE.set(active);
        }
        active.add(id);
        try {
            LongTravailData.startCooldown(travail, ATTACK_CLEANSE_COOLDOWN, now, cooldown);
            BeneficialEffects.removeRandom(player, true);
        } finally {
            active.remove(id);
            if (active.isEmpty()) ATTACK_CLEANSE_ACTIVE.remove();
        }
    }

    public static void processFarReachWitness(ServerPlayer player) {
        int actions = TravailConfig.FAR_WITNESS_ACTION_COUNT.get();
        CleanseRotation.remove(player, actions, () -> AutomaticEffectBudget.acquire(player));
    }

    public static boolean isFlyingAttack(ServerPlayer player, DamageSource source) {
        Entity direct = source.getDirectEntity();
        return direct instanceof Projectile projectile
                ? projectile.getPersistentData().getBoolean(FLYING_PROJECTILE)
                : isFlying(player);
    }

    static boolean isFlying(ServerPlayer player) {
        return player.getAbilities().flying || player.isFallFlying();
    }

    static void grantRandomBeneficial(
            ServerPlayer player, WeightedTable<EffectEntry> configured, int duration) {
        if (configured.entries().isEmpty() || !AutomaticEffectBudget.acquire(player)) return;
        EffectEntry selected = configured.choose(player.getRandom());
        if (selected == null) return;
        Holder<MobEffect> effect =
                BuiltInRegistries.MOB_EFFECT.getHolder(selected.id()).orElse(null);
        int amplifier = player.getRandom().nextInt(selected.maxLevel());
        EffectChanges.add(player, new MobEffectInstance(effect, duration, amplifier));
    }

    public static void onHeal(LivingHealEvent event) {
        var entity = event.getEntity();
        if (entity.level().isClientSide || event.getAmount() <= 0) return;
        double bonus =
                flourishingHealingBonus(entity)
                        + SeaBottle.healingBonus(entity)
                        + FloralCombat.healingBonus(entity);
        if (bonus != 0)
            event.setAmount(safeMultiply(event.getAmount(), (float) Math.max(0, 1 + bonus)));
    }

    private static double flourishingHealingBonus(LivingEntity entity) {
        if (!(entity instanceof ServerPlayer player)) return 0;
        ItemStack travail = TravailCurios.stack(player);
        if (travail.isEmpty()) return 0;
        if (!LongTravailData.hasWitness(travail, TravailAspect.FLOURISHING))
            return Ability.healPenalty.enabled() && ModeEffectRules.diaryApplies(player)
                    ? -TravailConfig.FLOURISHING_HEALING_REDUCTION.get()
                    : 0;
        if (!Ability.healGrowth.enabled()) return 0;
        return FlourishingBonus.healing(
                PlayerJourneyData.discoveredBiomeCount(player),
                TravailConfig.BIOMES_PER_HEALING_STEP.get(),
                TravailConfig.HEALING_BONUS_PER_STEP.get(),
                TravailConfig.MAX_HEALING_BONUS.get());
    }

    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Holder<MobEffect> effect = event.getEffectInstance().getEffect();
        if (effect != MobEffects.DARKNESS && effect != MobEffects.BLINDNESS) return;
        ItemStack travail = TravailCurios.stack(player);
        if (Ability.vision.enabled()
                && !travail.isEmpty()
                && LongTravailData.hasWitness(travail, TravailAspect.DEEP_VALLEY)) {
            event.setResult(
                    net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result
                            .DO_NOT_APPLY);
        }
    }

    public static void onEffectAdded(MobEffectEvent.Added event) {
        var entity = event.getEntity();
        if (entity.level().isClientSide) return;
        MobEffectInstance added = event.getEffectInstance();
        if (entity instanceof ServerPlayer player)
            EffectChanges.externalChange(player, added.getEffect());
        int amplifier =
                com.thelongtravail.runtime.effects.IncomingEffectLevels.adjusted(
                        entity, added.getEffect(), added.getAmplifier());
        ((com.thelongtravail.mixin.effects.EffectDurationAccessor) added)
                .travail$amplifier(amplifier);
    }

    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (StiffState.active(event.getEntity())) {
            Vec3 motion = event.getEntity().getDeltaMovement();
            if (motion.y > 0.0D) event.getEntity().setDeltaMovement(motion.x, 0.0D, motion.z);
        }
    }

    public static void onProjectileCreated(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide
                || !(event.getEntity() instanceof Projectile projectile)
                || !(projectile.getOwner() instanceof ServerPlayer player)) return;
        if (isFlying(player)) projectile.getPersistentData().putBoolean(FLYING_PROJECTILE, true);
    }

    static float safeMultiply(float amount, float multiplier) {
        double result = (double) amount * multiplier;
        return !Double.isFinite(result) || result >= Float.MAX_VALUE
                ? Float.MAX_VALUE
                : (float) Math.max(0.0D, result);
    }

    public static int secondsToTicks(double seconds) {
        return TickDurations.roundAtLeastOne(seconds);
    }

    private TravailEffectActions() {}
}
