package com.thelongtravail.underworld;

import com.thelongtravail.config.Ability;
import com.thelongtravail.api.TravailStateApi;
import com.thelongtravail.common.EntityEnvironment;
import com.thelongtravail.common.TickDurations;
import com.thelongtravail.config.ModeEffectRules;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.runtime.effects.BeneficialEffects;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.WeakHashMap;

public final class UnderworldMalice {
    private static final Map<ServerPlayer, Long> LAST_CLEAR = new WeakHashMap<>();

    public static boolean active(LivingEntity target) {
        return target instanceof ServerPlayer player
                && player.isAlive()
                && ModeEffectRules.diaryApplies(player)
                && TravailStateApi.hasUnderworldMalice(player)
                && EntityEnvironment.isInHeatHazard(player);
    }

    public static void tick(ServerPlayer player) {
        if (!Ability.heatBuff.enabled() || !active(player)) {
            forget(player);
            return;
        }
        long now = player.level().getGameTime();
        Long previous = LAST_CLEAR.putIfAbsent(player, now);
        if (previous == null) return;
        int interval =
                Math.max(
                        1,
                        TickDurations.ceilNonNegative(
                                TravailConfig.UNDERWORLD_ENVIRONMENT_CLEAR_INTERVAL_SECONDS.get()));
        if (now < previous) {
            LAST_CLEAR.put(player, now);
        } else if (now - previous >= interval) {
            LAST_CLEAR.put(player, now);
            BeneficialEffects.removeRandom(player, true);
        }
    }

    public static void forget(ServerPlayer player) {
        LAST_CLEAR.remove(player);
    }

    private UnderworldMalice() {}
}
