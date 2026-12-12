package com.thelongtravail.farreach;

import com.thelongtravail.api.TravailStateApi;
import com.thelongtravail.config.FarReachItemsConfig;
import com.thelongtravail.config.ModeEffectRules;
import com.thelongtravail.farreach.icarus.IcarusCombat;
import com.thelongtravail.farreach.icarus.IcarusEnvironment;
import com.thelongtravail.mixin.effects.EffectDurationAccessor;
import com.thelongtravail.registry.ModRegistry;
import com.thelongtravail.runtime.effects.EffectInsertion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public final class FarReachCombat {
    public static void applyIcarusEffect(LivingEntity actor, LivingEntity target) {
        int seconds = FarReachItemsConfig.EROSION_SECONDS.get();
        if (seconds <= 0 || actor == target || !ModeEffectRules.ICARUS_FIRE.applies(target)) return;
        int duration = seconds * 20;
        var actual =
                EffectInsertion.addOrGet(
                        target,
                        new MobEffectInstance(ModRegistry.SOLAR_FLAME.get(), duration, 0),
                        actor);
        // 拒绝常规效果更新的目标会返回旧实例，仅刷新同级有限时长。
        if (actual != null
                && actual.getAmplifier() == 0
                && !actual.isInfiniteDuration()
                && actual.getDuration() < duration) {
            ((EffectDurationAccessor) actual).travail$duration(duration);
            EffectInsertion.synchronize(target, actual);
        }
    }

    public static double bonus(ServerPlayer p) {
        if (!FarReachEquipment.equipped(p, false)) return 0;
        if (TravailStateApi.hasFarReachWitness(p)) return IcarusCombat.witnessBonus(p);
        if (!TravailStateApi.hasFarReachMalice(p)) return 0;
        double sun = IcarusEnvironment.sunlight(p.level().getDayTime());
        return sun == 0 ? 0 : IcarusCombat.maliceBonus(p, sun);
    }

    public static boolean immune(ServerPlayer p, DamageSource source) {
        if (!FarReachEquipment.equipped(p, false)) return false;
        if (IcarusCombat.baseImmune(source)) return true;
        return TravailStateApi.hasFarReachWitness(p) && IcarusCombat.witnessImmune(source);
    }

    private FarReachCombat() {}
}
