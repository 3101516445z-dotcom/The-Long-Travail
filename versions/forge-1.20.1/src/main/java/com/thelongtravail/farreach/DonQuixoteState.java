package com.thelongtravail.farreach;

import com.thelongtravail.config.FarReachRelicsConfig;
import com.thelongtravail.farreach.babel.BabelCarrying;
import com.thelongtravail.integration.MaidIntegration;
import com.thelongtravail.runtime.player.PlayerCooldowns;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.*;

@Mod.EventBusSubscriber(modid = "the_long_travail")
public final class DonQuixoteState {
    public static final String COOLDOWN = "TravailDonQuixoteCooldown";
    public static final String STRIKE_INTERVAL = "TravailDonQuixoteStrikeInterval";

    private record Guard(
            UUID target,
            long until,
            net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,
            UUID owner) {}

    private static final Map<LivingEntity, Guard> GUARDS = new WeakHashMap<>();

    public static boolean tryStartStrikeInterval(LivingEntity actor) {
        // 在追加伤害尝试前占用间隔，后续伤害取消也不回退。
        if (cooldown(actor, STRIKE_INTERVAL) > 0) return false;
        cooldown(actor, STRIKE_INTERVAL, FarReachRelicsConfig.ticks("don_quixote.strikeInterval"));
        return true;
    }

    public static void trigger(LivingEntity p, LivingEntity target) {
        if (DonQuixoteCombat.phase(p) != 2 || cooldown(p, COOLDOWN) > 0) return;
        cooldown(p, COOLDOWN, FarReachRelicsConfig.ticks("don_quixote.cooldown"));
        GUARDS.put(
                p,
                new Guard(
                        target.getUUID(),
                        p.level().getGameTime()
                                + FarReachRelicsConfig.ticks("don_quixote.duration"),
                        p.level().dimension(),
                        MaidIntegration.quixoteOwner(p)));
    }

    public static double remainingMultiplier(LivingEntity target, DamageSource source) {
        LivingEntity p = target;
        Guard guard = GUARDS.get(p);
        if (guard == null) return 1;
        if (!DonQuixoteCombat.equipped(p)
                || DonQuixoteCombat.phase(p) != 2
                || p.level().getGameTime() >= guard.until
                || p.level().dimension() != guard.dimension
                || !Objects.equals(guard.owner, MaidIntegration.quixoteOwner(p))) {
            GUARDS.remove(p);
            return 1;
        }
        return source.getEntity() != null && source.getEntity().getUUID().equals(guard.target)
                ? com.thelongtravail.combat.DamageReduction.remaining(
                        FarReachRelicsConfig.value("don_quixote.reduction"))
                : 1;
    }

    public static void tick(LivingEntity p) {
        for (String key : List.of(COOLDOWN, STRIKE_INTERVAL)) {
            if (p instanceof ServerPlayer player) PlayerCooldowns.tick(player, key);
            else {
                int ticks = cooldown(p, key);
                if (ticks > 0) cooldown(p, key, ticks - 1);
            }
        }
        Guard guard = GUARDS.get(p);
        if (!DonQuixoteCombat.equipped(p)
                || DonQuixoteCombat.phase(p) != 2
                || guard != null && !Objects.equals(guard.owner, MaidIntegration.quixoteOwner(p)))
            GUARDS.remove(p);
    }

    public static void forget(LivingEntity e) {
        GUARDS.remove(e);
    }

    private static int cooldown(LivingEntity e, String key) {
        return e instanceof ServerPlayer player
                ? PlayerCooldowns.remainingTicks(player, key)
                : MaidIntegration.quixoteCooldown(e, key);
    }

    private static void cooldown(LivingEntity e, String key, int ticks) {
        if (e instanceof ServerPlayer player) PlayerCooldowns.startTicks(player, key, ticks);
        else MaidIntegration.quixoteCooldown(e, key, ticks);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase == TickEvent.Phase.END && e.player instanceof ServerPlayer p) tick(p);
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone e) {
        for (String key : List.of(COOLDOWN, STRIKE_INTERVAL))
            PlayerCooldowns.startTicks(
                    e.getEntity(), key, PlayerCooldowns.storedTicks(e.getOriginal(), key));
        if (e.getOriginal() instanceof ServerPlayer p) GUARDS.remove(p);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            GUARDS.remove(p);
            BabelCarrying.forget(p);
        }
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) GUARDS.remove(p);
    }

    private DonQuixoteState() {}
}
