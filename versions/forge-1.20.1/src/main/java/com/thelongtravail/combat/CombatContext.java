package com.thelongtravail.combat;

import com.thelongtravail.config.Ability;
import com.thelongtravail.TravailAspect;
import com.thelongtravail.abyss.holiday.SeaSaltHoliday;
import com.thelongtravail.abyss.FluidErosionDamage;
import com.thelongtravail.config.ModeEffectRules;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.equipment.TravailCurios;
import com.thelongtravail.event.TravailEvents;
import com.thelongtravail.farreach.PrimeMover;
import com.thelongtravail.journey.LongTravailData;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;

// 每次服务端 hurt 调用独占上下文，嵌套伤害即使来源相同也使用独立上下文。
public final class CombatContext implements AutoCloseable {
    private static final ThreadLocal<CombatContext> CURRENT = new ThreadLocal<>();
    private final CombatContext previous;
    private final LivingEntity target;
    private final DamageSource source;
    private final DamageSource effectiveSource;
    private final boolean sunStrike;
    private final com.thelongtravail.combat.DamagePolicy policy;
    private final com.thelongtravail.farreach.SunChaser.Hit sun;
    private final com.thelongtravail.underworld.Wuchang.Hit wuchang;
    private final SeaSaltHoliday.Hit holiday;
    private boolean sunFinished;
    private final ServerPlayer attacker;
    private final boolean penetrating;
    private final TravailConfig.FluidProtection protection;
    private final TravailConfig.ReceivedTrigger receivedTrigger;
    private final TravailConfig.ReceivedTrigger phosphophylliteTrigger;
    private boolean externallyCancelled;
    private boolean immunityEvaluated;
    private boolean attackerOutputBlocked;
    private final double singleHitCap;
    private final double endDamageBonus;
    private boolean victimInternallyImmune;
    private boolean ekiImmune, skipReceivedPenalty;
    private double ekiDamageBonus;
    private double maidBonus;
    private boolean maidImmune;
    private double icarusDamageBonus;
    private double lafiteDamageBonus;
    private double swordLanternBonus;
    private final double witherBonus;
    private boolean icarusImmune;
    private final boolean floralPoison;
    private final boolean roseDamage;
    private final boolean allowsDerived;
    private final double floralBonus;
    private boolean feedbackHandled;
    private boolean phosphophylliteReceived;
    private final CombatDamageRecord damageRecord = new CombatDamageRecord();
    private boolean hurtEvaluated;
    private float protectedDamage;
    private final boolean execution;
    private PrimeMover primeMover;
    private boolean damageConfirmed;
    private boolean provocationRecorded;
    private final boolean settledStrike;
    private final com.thelongtravail.farreach.DonQuixoteCombat.Snapshot quixote;
    private final double relicBonus;
    private final ItemStack relicHealing;
    private final double growthBonus;
    private boolean outputApplied;
    private boolean effectOutputApplied;
    private final com.thelongtravail.combat.AttributeDamage attributeDamage;
    private final boolean lorentzStrike;
    private final double lorentzBonus;
    private final boolean insightRetaliation;
    private boolean attributeOutputApplied;
    private final int previousInvulnerability;
    private final float previousLastHurt;
    private boolean nestedDamageConfirmed;
    private final com.thelongtravail.combat.DamageReplay.Frame replay;

    public boolean isReplay() {
        return replay != null;
    }

    // 重放与毒伤认领会消耗本次伤害状态，必须保持此处的调用顺序。
    // 构造过程包含上述状态变更，不能作为纯只读快照处理。
    private CombatContext(LivingEntity target, DamageSource source, DamageSource effectiveSource) {
        this.effectiveSource = effectiveSource;
        source = com.thelongtravail.combat.DamageIdentity.original(source);
        this.sunStrike = com.thelongtravail.farreach.SunChaser.strike(source);
        this.sun = com.thelongtravail.farreach.SunChaser.snapshot(target, source);
        this.lorentzStrike = com.thelongtravail.boundless.LorentzFantasy.secondary(source);
        this.lorentzBonus =
                lorentzStrike
                        ? 0
                        : com.thelongtravail.boundless.LorentzFantasy.bonus(target, source);
        this.previous = CURRENT.get();
        this.target = target;
        this.source = source;
        this.previousInvulnerability = target.invulnerableTime;
        this.previousLastHurt =
                ((com.thelongtravail.mixin.combat.DamageReplayStateAccessor) target)
                        .travail$lastHurt();
        this.replay = com.thelongtravail.combat.DamageReplay.claim(target, source);
        this.execution =
                com.thelongtravail.valley.execution.AzraelExecution.matches(target, source);
        this.allowsDerived = DerivedDamage.allowsTriggers(source, replay != null);
        this.settledStrike = com.thelongtravail.farreach.DonQuixoteCombat.secondary(source)
                || DerivedDamage.matches(source, DerivedDamage.Origin.PRIME_MOVER);
        this.insightRetaliation = com.thelongtravail.combat.InsightRetaliation.isInsight(source);
        this.policy =
                new com.thelongtravail.combat.DamagePolicy(
                        sunStrike,
                        settledStrike,
                        replay != null,
                        insightRetaliation,
                        lorentzStrike,
                        execution);
        this.holiday = policy.commonFinish() ? SeaSaltHoliday.snapshot(target, source) : null;
        this.wuchang = policy.commonFinish()
                ? com.thelongtravail.underworld.Wuchang.snapshot(target, source) : null;
        com.thelongtravail.diagnostics.DamageTrace.policy(policy);
        this.attributeDamage =
                new com.thelongtravail.combat.AttributeDamage(
                        target,
                        source,
                        execution
                                || source.is(
                                        com.thelongtravail.valley.execution.AzraelExecution.TYPE)
                                || source.is(
                                        com.thelongtravail.valley.execution.AzraelExecution.SELF),
                        policy.settled());
        this.quixote =
                policy.quixoteSnapshot()
                        ? com.thelongtravail.farreach.DonQuixoteCombat.snapshot(target, source)
                        : null;
        this.witherBonus =
                execution
                        ? 0
                        : com.thelongtravail.underworld.UnderworldItems.bonus(target, source)
                                + com.thelongtravail.integration.MaidIntegration.witherBonus(
                                        target, source);
        this.floralPoison = com.thelongtravail.flourishing.FloralEvents.claimPoison(target, source);
        this.roseDamage = com.thelongtravail.flourishing.FloralCombat.rose(source);
        this.floralBonus =
                execution ? 0 : com.thelongtravail.flourishing.FloralCombat.bonus(target, source);
        this.growthBonus =
                !execution
                                && !roseDamage
                                && source.getEntity() instanceof LivingEntity living
                                && living != target
                        ? com.thelongtravail.flourishing.Mistletoe.bonus(living)
                                + com.thelongtravail.flourishing.EverlastingFlower.bonus(living)
                        : 0;
        this.relicBonus =
                !policy.relicSnapshot(roseDamage)
                        ? 0
                        : com.thelongtravail.underworld.DemonKingCombat.bonus(target, source);
        this.relicHealing =
                !policy.relicSnapshot(roseDamage)
                        ? ItemStack.EMPTY
                        : com.thelongtravail.underworld.DemonKingCombat.healingStack(
                                target, source);
        this.attacker = source.getEntity() instanceof ServerPlayer player ? player : null;
        var boundless =
                com.thelongtravail.api.TravailStateApi.state(attacker, TravailAspect.BOUNDLESS);
        singleHitCap =
                Ability.hitCap.enabled()
                                && !execution
                                && boundless
                                        == com.thelongtravail.api.TravailStateApi.AspectState.MALICE
                                && ModeEffectRules.diaryApplies(attacker)
                        ? target.getMaxHealth() * TravailConfig.BOUNDLESS_CAP.get()
                        : Double.POSITIVE_INFINITY;
        endDamageBonus =
                Ability.endBonus.enabled()
                                && attacker != null
                                && attacker.level()
                                        .dimension()
                                        .equals(net.minecraft.world.level.Level.END)
                                && boundless
                                        == com.thelongtravail.api.TravailStateApi.AspectState
                                                .WITNESS
                        ? TravailConfig.BOUNDLESS_END.get()
                        : 0;
        this.protection =
                roseDamage
                        ? TravailConfig.FluidProtection.ENFORCED
                        : source.is(FluidErosionDamage.FLUID)
                                        && TravailConfig.FLUID_EROSION_UNAVOIDABLE.get()
                                ? TravailConfig.FLUID_PROTECTION.get()
                                : TravailConfig.FluidProtection.STANDARD;
        this.penetrating = protection != TravailConfig.FluidProtection.STANDARD;
        this.receivedTrigger = TravailConfig.RECEIVED_TRIGGER.get();
        this.phosphophylliteTrigger =
                com.thelongtravail.config.DeepValleyItemsConfig.PHOSPHOPHYLLITE_HEAL_TRIGGER.get();
        if (!execution
                && !roseDamage
                && attacker != null
                && attacker != target
                && com.thelongtravail.abyss.rain.RainState.ekiMalice(attacker))
            ekiDamageBonus = com.thelongtravail.config.RainConfig.DAMAGE.get();
        if (!execution && !roseDamage && attacker != null && attacker != target)
            icarusDamageBonus = com.thelongtravail.farreach.FarReachCombat.bonus(attacker);
        if (!execution && !roseDamage && attacker != null && attacker != target)
            lafiteDamageBonus = com.thelongtravail.abyss.MidnightLafite.bonus(attacker);
        if (!execution && !roseDamage && attacker != null && attacker != target)
            swordLanternBonus =
                    com.thelongtravail.valley.lantern.SwordLanternState.bonus(attacker, target);
        if (!execution && !roseDamage)
            maidBonus = com.thelongtravail.integration.MaidIntegration.bonus(target, source);
        CURRENT.set(this);
    }

    // 在原版修改 lastHurt、受伤冷却或分发事件前完成校验；仅允许实际处决实例使用非有限数值。
    public static boolean acceptsInput(LivingEntity target, DamageSource source, float amount) {
        return Float.isFinite(amount) && amount > 0
                || com.thelongtravail.valley.execution.AzraelExecution.matches(target, source);
    }

    public static CombatContext open(LivingEntity target, DamageSource source) {
        return new CombatContext(target, source, source);
    }

    public static CombatContext open(
            LivingEntity target, DamageSource source, DamageSource effectiveSource) {
        return new CombatContext(target, source, effectiveSource);
    }

    public static CombatContext current(LivingEntity target, DamageSource source) {
        CombatContext context = CURRENT.get();
        return context != null
                        && context.target == target
                        && context.source
                                == com.thelongtravail.combat.DamageIdentity.original(source)
                ? context
                : null;
    }

    public static boolean replacesKnockback(LivingEntity target, DamageSource source) {
        CombatContext context = current(target, source);
        return context != null && (context.primeMover != null
                || DerivedDamage.matches(source, DerivedDamage.Origin.PRIME_MOVER));
    }

    public static boolean blockedByOverlord(LivingEntity target, DamageSource source) {
        CombatContext context = current(target, source);
        return context != null && context.attributeDamage.blockedByOverlord();
    }

    public static boolean allowsKillHealthChange(LivingEntity target) {
        // 仅当前受击目标继承该笔标准 kill 的放行资格。
        CombatContext context = CURRENT.get();
        return context != null
                && context.target == target
                && EffectCombatRules.allowsKill(context.source);
    }

    public boolean isFloralPoison() {
        return floralPoison;
    }

    public static void recordHealthLoss(LivingEntity target, float before, float after) {
        CombatContext context = CURRENT.get();
        if (context != null
                && context.target == target
                && context.damageRecord.healthLost(before, after)) {
            context.recordProvocation();
            context.confirmDamage();
        }
    }

    public static void recordAbsorptionLoss(LivingEntity target, float before, float after) {
        CombatContext context = CURRENT.get();
        if (context != null
                && context.target == target
                && context.damageRecord.absorptionLost(before, after)) {
            context.recordProvocation();
            context.confirmDamage();
        }
    }

    public static void recordDummyDamage(LivingEntity target, DamageSource source, float amount) {
        if (target.level().isClientSide || !Float.isFinite(amount) || amount <= 0) return;
        CombatContext context = current(target, source);
        if (context != null) {
            context.damageRecord.dummyDamage(amount);
            context.confirmDamage();
        }
    }

    private void recordProvocation() {
        if (!provocationRecorded) {
            provocationRecorded = true;
            com.thelongtravail.farreach.babel.BabelProtection.damaged(target, source);
        }
    }

    private void confirmDamage() {
        for (CombatContext parent = previous; parent != null; parent = parent.previous)
            if (parent.target == target) parent.nestedDamageConfirmed = true;
        if (damageConfirmed
                || execution
                || com.thelongtravail.valley.execution.AzraelExecution.active()) return;
        damageConfirmed = true;
        EffectCombatRules.confirmed(target, source);
        com.thelongtravail.farreach.HorizonTheory.confirmed(target, source);
        com.thelongtravail.diagnostics.DamageTrace.confirmed(
                damageRecord.total(), damageRecord.healthLoss());
        com.thelongtravail.underworld.Kagotsurube.confirmed(target, source);
        com.thelongtravail.farreach.SunChaser.confirmed(target, source, sun);
        if (sunStrike) return;
        if (settledStrike) return;
        if (replay != null) {
            replay.confirmed = true;
            return;
        }
        if (!policy.commonConfirmation()) return;
        if (allowsDerived && source.getDirectEntity() instanceof AbstractArrow arrow)
            primeMover = PrimeMover.prepare(arrow, target, source);
        if (wuchang != null) wuchang.confirmed(target, source);
        if (holiday != null) holiday.confirmed();
        CombatConsequences.confirmedLoss(target, source, attacker, roseDamage);
        com.thelongtravail.integration.MaidIntegration.confirmed(target, source, roseDamage);
    }

    public void finish() {
        if (damageRecord.healthLoss() > 0)
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(
                    new DamageHealthLossEvent(target, source, damageRecord.healthLoss()));
        if (allowsDerived && damageConfirmed && !execution && !sunFinished) {
            sunFinished = true;
            com.thelongtravail.farreach.SunChaser.finish(target, source, sun);
        }
        if (attributeDamage.zeroed() && !damageConfirmed && !nestedDamageConfirmed) {
            target.invulnerableTime = previousInvulnerability;
            ((com.thelongtravail.mixin.combat.DamageReplayStateAccessor) target)
                    .travail$lastHurt(previousLastHurt);
        }
        if (!policy.commonFinish()) {
            if (policy.finishAttributes()) attributeDamage.finish(allowsDerived);
            return;
        }
        if (primeMover != null) primeMover.start(target, damageRecord.total());
        if (damageConfirmed)
            com.thelongtravail.farreach.DonQuixoteCombat.finish(
                    target, source, quixote, damageRecord.total());
        if (allowsDerived && attackAttemptObserved) {
            com.thelongtravail.flourishing.FloralEvents.received(target, source);
            com.thelongtravail.integration.MaidIntegration.retaliate(target, source);
        }
        if (damageRecord.committed() && !maidImmune && !icarusImmune && !victimInternallyImmune) {
            if (!skipReceivedPenalty
                    && receivedTrigger == TravailConfig.ReceivedTrigger.HEALTH_LOSS)
                ReceivedMalice.trigger(target, source);
            if (phosphophylliteTrigger == TravailConfig.ReceivedTrigger.HEALTH_LOSS)
                phosphophylliteReceived |=
                        com.thelongtravail.valley.Phosphophyllite.acquireHealing(target, source);
        }
        if (phosphophylliteReceived) com.thelongtravail.valley.Phosphophyllite.received(target);
        // 造成伤害的统计包含生命值和伤害吸收量的损失；受击惩罚的 HEALTH_LOSS 仍只读取 damageRecord.committed()。
        if (damageConfirmed && !roseDamage && attacker != null && attacker != target)
            com.thelongtravail.runtime.effects.TravailEffectActions.processSuccessfulAttack(
                    attacker, target, damageRecord.healthLoss());
        if (damageConfirmed) {
            com.thelongtravail.flourishing.FloralEvents.successful(target, source);
            com.thelongtravail.integration.MaidIntegration.successful(target, source);
        }
        if (damageConfirmed && !roseDamage && !source.is(DamageTypes.THORNS))
            com.thelongtravail.flourishing.EverlastingFlower.successfulHit(
                    target,
                    source,
                    (float) Math.min(Float.MAX_VALUE, damageRecord.total()),
                    allowsDerived);
        com.thelongtravail.underworld.DemonKingCombat.heal(
                target, source, relicHealing, damageRecord.healthLoss());
        attributeDamage.finish(allowsDerived);
    }

    @Override
    public void close() {
        if (previous == null) CURRENT.remove();
        else CURRENT.set(previous);
    }

    private boolean attackAttemptObserved;

    public boolean prepareAttack(float amount) {
        if (settledStrike || sunStrike) return true;
        if (!attackAttemptObserved
                && policy.attackAttempt(roseDamage)
                && !com.thelongtravail.valley.execution.AzraelExecution.active()
                && amount > 0
                && Float.isFinite(amount)
                && target.isAlive()
                && !target.isSpectator()) {
            attackAttemptObserved = true;
            CombatConsequences.attackAttempt(target, source);
        }
        if (execution) return true;
        if (roseDamage) return true;
        if (!immunityEvaluated) {
            immunityEvaluated = true;
            maidImmune =
                    com.thelongtravail.integration.MaidIntegration.immune(
                            target, effectiveSource, amount);
            if (target instanceof ServerPlayer player) {
                icarusImmune =
                        com.thelongtravail.farreach.FarReachCombat.immune(player, effectiveSource);
                ItemStack diary = TravailCurios.stack(player);
                boolean ekiActive =
                        com.thelongtravail.abyss.rain.RainState.ekiState(player, diary)
                                != com.thelongtravail.abyss.rain.RainState.EkiState.INACTIVE;
                boolean witness =
                        !diary.isEmpty() && LongTravailData.hasWitness(diary, TravailAspect.ABYSS);
                boolean ekiEligible =
                        ekiActive
                                && witness
                                && amount > 0
                                && !source.is(DamageTypes.GENERIC_KILL)
                                && !com.thelongtravail.config.RainConfig.IMMUNITY_EXCLUSIONS
                                        .get()
                                        .contains(
                                                source.typeHolder()
                                                        .unwrapKey()
                                                        .map(k -> k.location().toString())
                                                        .orElse(""));
                if (ekiEligible) {
                    ekiImmune =
                            player.getRandom().nextDouble()
                                    < com.thelongtravail.config.RainConfig.IMMUNITY.get();
                    if (ekiImmune)
                        skipReceivedPenalty =
                                com.thelongtravail.config.RainConfig.IMMUNE_SKIP.get();
                }
                if (!ekiImmune
                        && (!ekiEligible || com.thelongtravail.config.RainConfig.FALLBACK.get())
                        && !diary.isEmpty()
                        && LongTravailData.hasWitness(diary, TravailAspect.ABYSS)) {
                    victimInternallyImmune =
                            Ability.environmentImmunity.enabled()
                                            && CombatRules.abyssEnvironmentDamage(effectiveSource)
                                    || (Ability.fluidImmunity.enabled()
                                            && amount > 0
                                            && !source.is(DamageTypes.GENERIC_KILL)
                                            && (TravailEvents.touchesFluid(player)
                                                    || SeaSaltHoliday.celebrating(player))
                                            && player.getRandom().nextDouble()
                                                    < TravailConfig.ABYSS_CANCEL_CHANCE.get());
                }
            }
            if (attacker != null) {
                ItemStack diary = TravailCurios.stack(attacker);
                attackerOutputBlocked =
                        ModeEffectRules.diaryApplies(attacker)
                                && !diary.isEmpty()
                                && !LongTravailData.hasWitness(diary, TravailAspect.BOUNDLESS)
                                && Ability.flightDamage.enabled()
                                && TravailEvents.isFlyingAttack(attacker, source);
            }
        }
        if (replay == null && !feedbackHandled) {
            feedbackHandled = true;
            if (!lorentzStrike && !maidImmune && !icarusImmune && !victimInternallyImmune) {
                if (!skipReceivedPenalty
                        && receivedTrigger == TravailConfig.ReceivedTrigger.ATTACK_ATTEMPT)
                    ReceivedMalice.trigger(target, source);
                if (phosphophylliteTrigger == TravailConfig.ReceivedTrigger.ATTACK_ATTEMPT)
                    phosphophylliteReceived |=
                            com.thelongtravail.valley.Phosphophyllite.acquireHealing(
                                    target, source);
            }
        }
        return !blocked();
    }

    public boolean blocked() {
        return EffectCombatRules.blocked(target, source)
                || maidImmune
                || attackerOutputBlocked
                || victimInternallyImmune
                || ekiImmune
                || icarusImmune;
    }

    private double outgoingMultiplier() {
        if (!policy.outgoingBonus()) return 1 + EffectCombatRules.bonus(source);
        double bonus =
                (quixote == null ? 0 : quixote.bonus())
                        + ekiDamageBonus
                        + floralBonus
                        + icarusDamageBonus
                        + lafiteDamageBonus
                        + swordLanternBonus
                        + maidBonus
                        + growthBonus
                        + witherBonus
                        + relicBonus
                        + com.thelongtravail.abyss.SeaBottle.bonus(effectiveSource)
                        + com.thelongtravail.farreach.HorizonTheory.bonus(target, effectiveSource)
                        + lorentzBonus
                        + com.thelongtravail.underworld.Kagotsurube.physicalBonus(
                                target, effectiveSource)
                        + sun.bonus()
                        + (wuchang == null ? 0 : wuchang.bonus())
                        + (holiday == null ? 0 : holiday.bonus())
                        + EffectCombatRules.bonus(source);
        return 1 + bonus + endDamageBonus;
    }

    public boolean penetrating() {
        return penetrating;
    }

    public boolean overridesCancellation() {
        return protection == TravailConfig.FluidProtection.ENFORCED;
    }

    public static void observeCancellation(
            net.minecraftforge.eventbus.api.Event event, boolean cancelled) {
        CombatContext context =
                event instanceof net.minecraftforge.event.entity.living.LivingHurtEvent hurt
                        ? current(hurt.getEntity(), hurt.getSource())
                        : event
                                        instanceof
                                        net.minecraftforge.event.entity.living.LivingDamageEvent
                                                        damage
                                ? current(damage.getEntity(), damage.getSource())
                                : null;
        if (context != null && cancelled) context.attributeDamage.cancelled();
        if (context != null
                && cancelled
                && context.protection == TravailConfig.FluidProtection.RESPECT_CANCELLATION)
            context.externallyCancelled = true;
    }

    public float prepareHurt(float amount) {
        if (replay != null) return replay.amount;
        if (penetrating && !hurtEvaluated) {
            hurtEvaluated = true;
            protectedDamage = internalAmount(amount);
        }
        return penetrating ? protectedDamage : amount;
    }

    public float finishHurt(float external) {
        if (execution) return external;
        external = safeDamage(external);
        if (blocked() || externallyCancelled) return 0;
        if (sunStrike || settledStrike || replay != null) {
            attributeDamage.begin();
            return external;
        }
        float amount =
                roseDamage
                        ? protectedDamage
                        : penetrating ? protect(external) : internalAmount(external);
        if (amount > 0 && attributeDamage.begin() && !attributeOutputApplied) {
            attributeOutputApplied = true;
            amount = attributeDamage.critical(amount);
            if (penetrating) protectedDamage = amount;
        }
        return amount;
    }

    public float finishDamage(float external) {
        if (EffectCombatRules.blocked(target, source)) return 0;
        if (!execution) external = safeDamage(external);
        if (external <= 0 && !attributeDamage.zeroed() && !damageConfirmed)
            attributeDamage.cancelled();
        if (attributeDamage.active() && attributeDamage.defended()) {
            if (attributeDamage.zeroed() || blocked() || externallyCancelled) return 0;
            if (roseDamage) return protectedDamage;
            return penetrating && !attributeDamage.settled() ? protect(external) : external;
        }
        if (sunStrike || settledStrike) return external;
        if (replay != null) return blocked() || externallyCancelled ? 0 : external;
        if (execution) return external;
        if (roseDamage) return multiply(protectedDamage, 1 + witherBonus);
        float amount =
                blocked() || externallyCancelled
                        ? 0
                        : penetrating && hurtEvaluated ? protect(external) : external;
        return amount > 0 && !outputApplied ? multiply(amount, outgoingMultiplier()) : amount;
    }

    public float limitHit(float amount, boolean afterAbsorption) {
        if (!Double.isFinite(singleHitCap)) return amount;
        double spent = afterAbsorption ? damageRecord.absorptionLoss() : 0;
        return (float) Math.min(amount, Math.max(0, singleHitCap - spent));
    }

    public float beforeAbsorption(float amount) {
        if (EffectCombatRules.blocked(target, source)) return 0;
        if (execution) return effectOutput(amount, false);
        if (replay == null && !settledStrike && !outputApplied) {
            amount =
                    multiply(
                            amount,
                            roseDamage
                                    ? 1 + witherBonus + EffectCombatRules.bonus(source)
                                    : outgoingMultiplier());
            outputApplied = true;
        }
        amount = effectOutput(amount, outputApplied);
        // 重放金额已结算防御；普通百分比减伤在输出增幅之后统一乘算。
        if (replay == null)
            amount =
                    DamageReduction.apply(
                            target,
                            source,
                            effectiveSource,
                            amount,
                            !roseDamage && !penetrating && !settledStrike,
                            !penetrating && !settledStrike,
                            floralPoison);
        if (!attributeDamage.begin()) return safeDamage(amount);
        if (penetrating && !attributeDamage.settled()) {
            amount = roseDamage ? amount : protect(amount);
        }
        amount = attributeDamage.defend(amount);
        // 强制伤害不得重新计入已被见切或霸主抵消的部分。
        if (penetrating && !attributeDamage.settled()) protectedDamage = amount;
        return amount;
    }

    private float effectOutput(float amount, boolean bonusIncluded) {
        // 已结算的重放保留原金额；普通结算只补齐一次效果倍率。
        if (replay != null || effectOutputApplied) return amount;
        effectOutputApplied = true;
        double bonus = EffectCombatRules.bonus(source),
                remaining = EffectCombatRules.remaining(source);
        if (bonus == 0 && remaining == 1) return amount;
        if (!bonusIncluded) amount = multiply(amount, 1 + EffectCombatRules.bonus(source));
        amount = multiply(amount, remaining);
        if (penetrating && remaining < 1 && hurtEvaluated)
            protectedDamage = Math.min(protectedDamage, amount);
        return amount;
    }

    private static float safeDamage(float amount) {
        return Float.isFinite(amount) && amount > 0 ? amount : 0;
    }

    private float protect(float external) {
        // 本模组规则判定为零的伤害必须保持为零，即使其他模组随后增大伤害。
        if (protectedDamage <= 0) return 0;
        return Float.isFinite(external) ? Math.max(external, protectedDamage) : protectedDamage;
    }

    private float internalAmount(float amount) {
        if (sunStrike || lorentzStrike) return amount;
        return CombatRules.internalAmount(
                target, insightRetaliation ? null : attacker, roseDamage, effectiveSource, amount);
    }

    private static float multiply(float amount, double multiplier) {
        return CombatRules.multiply(amount, multiplier);
    }
}
