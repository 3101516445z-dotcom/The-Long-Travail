package com.thelongtravail.combat;

import com.thelongtravail.config.EffectConfig;
import com.thelongtravail.registry.ModAttributes;
import com.thelongtravail.registry.ModRegistry;
import com.thelongtravail.runtime.effects.EffectInsertion;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

// 普通生物、玩家和女仆共用的效果规则，按原伤害来源解析攻击主体。
@Mod.EventBusSubscriber(modid = "the_long_travail")
public final class EffectCombatRules {
    public static LivingEntity actor(DamageSource source) {
        source = DamageIdentity.original(source);
        return source.getEntity() instanceof LivingEntity living
                ? living
                : com.thelongtravail.integration.MaidIntegration.damageActor(source);
    }

    public static boolean peaceful(LivingEntity entity) {
        return entity != null && entity.hasEffect(ModRegistry.AMONG_ALL_THINGS.get());
    }

    public static boolean mara(LivingEntity entity) {
        return entity != null && entity.hasEffect(ModRegistry.MARA_TRANSFORMATION.get());
    }

    public static boolean revival(LivingEntity entity) {
        return entity != null && entity.hasEffect(ModRegistry.REVIVAL.get());
    }

    public static boolean blocked(LivingEntity target, DamageSource source) {
        if (allowsKill(source)) return false;
        return peaceful(target) || peaceful(actor(source));
    }

    public static boolean allowsKill(DamageSource source) {
        return !com.thelongtravail.config.TravailConfig.AMONG_ALL_THINGS_IMMUNE_TO_KILL.get()
                && DamageIdentity.original(source)
                        .is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL);
    }

    public static DamageSource convert(LivingEntity target, DamageSource source) {
        return mara(actor(source)) ? DamageIdentity.convert(target, source) : source;
    }

    public static double bonus(DamageSource source) {
        return mara(actor(source)) ? EffectConfig.MARA_DAMAGE.get() : 0;
    }

    public static double remaining(DamageSource source) {
        return revival(actor(source)) ? 1 - EffectConfig.REVIVAL_DAMAGE.get() : 1;
    }

    public static void confirmed(LivingEntity target, DamageSource source) {
        LivingEntity actor = actor(source);
        if (actor == null || !target.isAlive()) return;
        if (mara(actor))
            EffectInsertion.addOrGet(
                    target,
                    new MobEffectInstance(MobEffects.WITHER,
                            EffectConfig.MARA_WITHER_SECONDS.get() * 20,
                            EffectConfig.MARA_WITHER_LEVEL.get() - 1),
                    actor);
        if (actor.hasEffect(ModRegistry.HATRED_FIRE.get())) {
            int seconds = EffectConfig.HATRED_SECONDS.get();
            target.setSecondsOnFire(seconds);
            EffectInsertion.addOrGet(
                    target, new MobEffectInstance(MobEffects.WITHER, seconds * 20), actor);
            EffectInsertion.addOrGet(
                    target, new MobEffectInstance(MobEffects.WEAKNESS, seconds * 20), actor);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void attack(LivingAttackEvent event) {
        if (!event.getEntity().level().isClientSide
                && blocked(event.getEntity(), event.getSource())) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void hurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide) return;
        if (blocked(event.getEntity(), event.getSource())) {
            event.setCanceled(true);
            return;
        }
        if (event.getSource().is(DamageTypeTags.IS_FIRE)) {
            var weakness = event.getEntity().getAttribute(ModAttributes.FIRE_WEAKNESS.get());
            if (weakness != null)
                event.setAmount(CombatRules.multiply(event.getAmount(), weakness.getValue()));
        }
        // 直接发布 Forge 事件的来源可能没有 hurt 上下文；此时在事件入口补齐效果倍率。
        if (CombatContext.current(event.getEntity(), event.getSource()) == null) {
            float amount = CombatRules.multiply(event.getAmount(), 1 + bonus(event.getSource()));
            event.setAmount(CombatRules.multiply(amount, remaining(event.getSource())));
        }
    }

    private EffectCombatRules() {}
}
