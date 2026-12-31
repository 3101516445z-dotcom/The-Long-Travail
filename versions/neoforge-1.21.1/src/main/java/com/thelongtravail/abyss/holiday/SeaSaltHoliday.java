package com.thelongtravail.abyss.holiday;

import com.thelongtravail.TravailAspect;
import com.thelongtravail.api.TravailStateApi.AspectState;
import com.thelongtravail.combat.DamageActors;
import com.thelongtravail.config.HolidayConfig;
import com.thelongtravail.equipment.AccessoryEquipRules;
import com.thelongtravail.registry.ModRegistry;
import com.thelongtravail.runtime.attributes.GroundSpeed;
import com.thelongtravail.runtime.effects.EffectInsertion;
import com.thelongtravail.runtime.effects.InsertedEffectSync;
import com.thelongtravail.runtime.scheduling.PeriodicSchedule;
import com.thelongtravail.valley.lantern.SwordLanternState;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

public final class SeaSaltHoliday {
    private static final String COOLDOWN = "the_long_travail:holiday_cooldown";
    private static final int PULSE = 0x73616c74;
    private static final ResourceLocation SPEED =
            ResourceLocation.fromNamespaceAndPath("the_long_travail", "sea_salt_holiday");

    public static ItemStack equipped(LivingEntity actor) {
        return AccessoryEquipRules.equippedStack(actor, ModRegistry.SEA_SALT_HOLIDAY, "body");
    }

    public static boolean celebrating(LivingEntity actor) {
        return actor.hasEffect(ModRegistry.HOLIDAY_CARNIVAL);
    }

    public record Hit(LivingEntity actor, double bonus, boolean witness) {
        public void confirmed() {
            if (!witness || !actor.isAlive() || celebrating(actor)) return;
            long now = actor.level().getGameTime();
            var data = actor.getPersistentData();
            if (data.getLong(COOLDOWN) > now) return;
            var stack = equipped(actor);
            if (stack.isEmpty()) return;
            var pool = HolidayEffects.collected(stack, MobEffectCategory.BENEFICIAL);
            if (pool.size() < HolidayConfig.BENEFICIAL.get()) return;
            var carnival = ModRegistry.HOLIDAY_CARNIVAL;
            if (!actor.addEffect(new MobEffectInstance(carnival,
                    HolidayEffects.ticks(HolidayConfig.CARNIVAL.get())))) return;
            var actual = actor.getEffect(carnival);
            if (actual == null) return;
            data.putLong(COOLDOWN, now + HolidayEffects.ticks(HolidayConfig.COOLDOWN.get()));
            HolidayEffects.roll(actor, pool, HolidayConfig.BUFF.get()
                    + actual.getAmplifier() * HolidayConfig.EXTRA.get());
        }
    }

    public static Hit snapshot(LivingEntity target, DamageSource source) {
        var actor = DamageActors.wearer(source);
        if (actor == null || actor == target) return null;
        var stack = equipped(actor);
        if (stack.isEmpty()) return null;
        boolean witness = DamageActors.phase(actor, TravailAspect.ABYSS) == AspectState.WITNESS;
        return new Hit(actor, HolidayCollection.total(stack) * HolidayConfig.DAMAGE.get(), witness);
    }

    public static void tick(LivingEntity actor) {
        var stack = equipped(actor);
        double speed = HolidayCollection.total(stack) * HolidayConfig.SPEED.get();
        GroundSpeed.update(actor, SPEED, speed);
        if (stack.isEmpty() || !PeriodicSchedule.due(actor.level().getGameTime(),
                actor.getUUID().hashCode(), PULSE, HolidayEffects.ticks(HolidayConfig.PULSE.get()))
                || DamageActors.phase(actor, TravailAspect.ABYSS) != AspectState.MALICE) return;
        var owner = actor instanceof OwnableEntity pet ? pet.getOwner() : actor;
        if (!(owner instanceof ServerPlayer player)) return;
        var pool = HolidayEffects.collected(stack, MobEffectCategory.HARMFUL);
        if (pool.size() < HolidayConfig.HARMFUL.get()) return;
        double radius = HolidayConfig.RADIUS.get();
        for (var target : actor.level().getEntitiesOfClass(
                LivingEntity.class, actor.getBoundingBox().inflate(radius))) {
            if (target == actor || !target.isAlive() || target.isSpectator()
                    || actor != player && (actor.isAlliedTo(target) || target.isAlliedTo(actor))
                    || actor.distanceToSqr(target) > radius * radius
                    || !(target instanceof Enemy || target instanceof Mob mob && mob.getTarget() == actor
                            || target == actor.getLastHurtByMob())
                    || !SwordLanternState.canHarm(player, target)) continue;
            if (erode(actor, target)) HolidayEffects.roll(target, pool, HolidayConfig.DEBUFF.get());
        }
    }

    private static boolean erode(LivingEntity actor, LivingEntity target) {
        var incoming = new MobEffectInstance(ModRegistry.SEA_SALT_EROSION,
                HolidayEffects.ticks(HolidayConfig.EROSION.get()));
        var actual = EffectInsertion.addOrGet(target, incoming, actor);
        // 拒绝常规刷新的目标仍可续时，不覆盖更高级或无限时长的侵蚀。
        if (actual != null && actual.getAmplifier() == 0 && !actual.isInfiniteDuration()
                && actual.getDuration() < incoming.getDuration() && actual.update(incoming))
            InsertedEffectSync.synchronize(target, actual);
        return actual != null;
    }

    private SeaSaltHoliday() {}
}
