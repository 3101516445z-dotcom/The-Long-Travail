package com.thelongtravail.valley.lantern;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.neoforged.neoforge.event.*;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = "the_long_travail")
public final class SwordLanternEvents {
    private static boolean immune(Holder<MobEffect> e) {
        return e == MobEffects.BLINDNESS || e == MobEffects.DARKNESS || e == MobEffects.CONFUSION;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void effect(MobEffectEvent.Applicable e) {
        if (e.getEntity() instanceof ServerPlayer p
                && immune(e.getEffectInstance().getEffect())
                && SwordLanternState.equipped(p)) e.setResult(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    @SubscribeEvent
    public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) {
        for (ServerPlayer p : e.getServer().getPlayerList().getPlayers()) {
            SwordLanternState.tick(p);
            LanternSync.tick(p);
            if (!SwordLanternState.equipped(p)) continue;
            for (Holder<MobEffect> effect :
                    java.util.List.of(
                        MobEffects.BLINDNESS, MobEffects.DARKNESS, MobEffects.CONFUSION
                    ))
                if (p.hasEffect(effect))
                    com.thelongtravail.runtime.effects.EffectChanges.remove(p, effect, false);
        }
        LanternLight.tick();
    }

    private static void reset(ServerPlayer p) {
        SwordLanternState.forget(p);
        LanternSync.forget(p);
    }

    @SubscribeEvent
    public static void tracking(PlayerEvent.StartTracking e) {
        if (e.getEntity() instanceof ServerPlayer viewer
                && e.getTarget() instanceof ServerPlayer target)
            LanternSync.tracking(viewer, target);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) reset(p);
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) reset(p);
    }

    @SubscribeEvent
    public static void death(LivingDeathEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) reset(p);
    }

    @SubscribeEvent
    public static void stop(ServerStoppingEvent e) {
        LanternLight.stop();
        LanternSync.clear();
        SwordLanternState.clear();
    }

    private SwordLanternEvents() {}
}
