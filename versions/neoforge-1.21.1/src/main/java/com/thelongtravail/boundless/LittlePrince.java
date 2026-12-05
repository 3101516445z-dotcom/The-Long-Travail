package com.thelongtravail.boundless;

import com.thelongtravail.TheLongTravail;
import com.thelongtravail.api.CarryingApi;
import com.thelongtravail.config.BoundlessItemsConfig;
import com.thelongtravail.registry.ModRegistry;
import com.thelongtravail.equipment.AccessoryEquipRules;
import net.minecraft.server.level.ServerPlayer;


import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = TheLongTravail.MODID)
public final class LittlePrince {
    private static final double STEP_MARGIN = 0.2D;

    public interface StepFloor {
        void travail$setStepFloor(float height);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void end(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer p) refresh(p);
    }

    public static void refresh(ServerPlayer p) {
        boolean equipped =
                AccessoryEquipRules.hasDiary(p)
                        && CarryingApi.isCarrying(p, ModRegistry.LITTLE_PRINCE);
        boolean active = LittlePrinceFlight.update(p, equipped);
        double target = active ? BoundlessItemsConfig.get("prince.stepHeight") : 0;
        ((StepFloor) p).travail$setStepFloor(target > 0 ? (float) (target + STEP_MARGIN) : 0);
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) LittlePrinceFlight.resync(p);
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) LittlePrinceFlight.resync(p);
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) LittlePrinceFlight.resync(p);
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone e) {
        if (e.getOriginal() instanceof ServerPlayer p) {
            LittlePrinceFlight.forget(p);
            CarryingApi.forget(p);
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            LittlePrinceFlight.forget(p);
            CarryingApi.forget(p);
        }
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent e) {
        LittlePrinceFlight.clear();
        CarryingApi.clear();
    }

    private LittlePrince() {}
}
