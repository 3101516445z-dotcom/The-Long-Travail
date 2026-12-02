package com.thelongtravail.boundless;

import com.thelongtravail.TheLongTravail;
import com.thelongtravail.api.CarryingApi;
import com.thelongtravail.config.BoundlessItemsConfig;
import com.thelongtravail.registry.ModRegistry;
import com.thelongtravail.equipment.AccessoryEquipRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.*;


import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import java.util.*;

@EventBusSubscriber(modid = TheLongTravail.MODID)
public final class LittlePrince {
    private static final net.minecraft.resources.ResourceLocation STEP = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "little_prince_step");
    private static final double STEP_MARGIN = 0.2D;
    private static final double STEP_EPSILON = 1.0E-6D;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void end(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer p) refresh(p);
    }

    public static void refresh(ServerPlayer p) {
        boolean equipped =
                AccessoryEquipRules.hasDiary(p)
                        && CarryingApi.isCarrying(p, ModRegistry.LITTLE_PRINCE);
        boolean active = LittlePrinceFlight.update(p, equipped);
        var attr = p.getAttribute(Attributes.STEP_HEIGHT);
        if (attr != null) {
            var old = attr.getModifier(STEP);
            // 计算高度时排除本模组的修饰符，避免上一刻的加成反过来影响本次判定。
            double current = old == null ? 0 : old.amount();
            double factor = 1, total = 1;
            for (var modifier : attr.getModifiers()) {
                if (modifier.id().equals(STEP)) continue;
                switch (modifier.operation()) {
                    case ADD_MULTIPLIED_BASE -> factor += modifier.amount();
                    case ADD_MULTIPLIED_TOTAL -> total *= 1 + modifier.amount();
                }
            }
            double multiplier = factor * total;
            double without = p.maxUpStep() - current * multiplier;
            double target = BoundlessItemsConfig.get("prince.stepHeight");
            if (target > 0) target += STEP_MARGIN;
            double amount =
                    active && multiplier > 0 ? Math.max(0, (target - without) / multiplier) : 0;
            if (Math.abs(current - amount) < STEP_EPSILON) return;
            if (old != null) attr.removeModifier(STEP);
            if (amount > 0)
                attr.addTransientModifier(
                        new AttributeModifier(
                                STEP,
                                amount,
                                AttributeModifier.Operation.ADD_VALUE));
        }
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
