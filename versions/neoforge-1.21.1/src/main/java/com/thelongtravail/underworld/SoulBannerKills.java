package com.thelongtravail.underworld;

import net.minecraft.core.registries.BuiltInRegistries;

import net.minecraft.world.entity.*;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.*;

@EventBusSubscriber(modid = "the_long_travail")
public final class SoulBannerKills {
    public record Claim(LivingEntity killer, ItemStack banner) {}

    private record Pending(
            LivingEntity victim, Claim claim, LivingDeathEvent event, boolean forced) {}

    private static final Map<LivingEntity, Pending> PENDING = new IdentityHashMap<>();
    private static final Set<LivingEntity> COUNTED = Collections.newSetFromMap(new WeakHashMap<>());

    static boolean eligible(LivingEntity victim) {
        if (victim instanceof Player || victim instanceof ArmorStand || victim.level().isClientSide)
            return false;
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType());
        return !com.thelongtravail.compat.dummmmmmy.DummySoulRules.excludesSoulCapture(id);
    }

    public static Claim capture(LivingEntity victim, Entity source) {
        if (!eligible(victim)) return null;
        Set<Entity> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        while (source instanceof Projectile p && seen.add(source)) source = p.getOwner();
        if (!(source instanceof LivingEntity actor)
                || actor == victim
                || !(actor instanceof Player
                        || com.thelongtravail.integration.MaidIntegration.isMaid(actor)))
            return null;
        ItemStack stack = UnderworldRelics.soulBanner(actor);
        return stack.isEmpty() ? null : new Claim(actor, stack);
    }

    @SubscribeEvent
    public static void death(LivingDeathEvent e) {
        Claim c = capture(e.getEntity(), e.getSource().getEntity());
        if (c != null)
            PENDING.compute(
                    e.getEntity(),
                    (victim, old) ->
                            old == null || !old.forced && old.event.isCanceled()
                                    ? new Pending(victim, c, e, false)
                                    : old);
    }

    public static void executed(LivingEntity target, Claim claim) {
        if (claim != null) PENDING.put(target, new Pending(target, claim, null, true));
    }

    @SubscribeEvent
    public static void living(net.neoforged.neoforge.event.tick.EntityTickEvent.Pre e) {
        if (e.getEntity() instanceof LivingEntity living
                && !living.level().isClientSide
                && living.isAlive()) COUNTED.remove(living);
    }

    @SubscribeEvent
    public static void end(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) {
        var batch = new ArrayList<>(PENDING.values());
        PENDING.clear();
        for (var p : batch) {
            if (!p.forced && (p.event.isCanceled() || p.victim.isAlive())) continue;
            if (!COUNTED.add(p.victim)) continue;
            var c = p.claim;
            if (UnderworldRelics.soulBanner(c.killer) != c.banner) continue;
            if (UnderworldRelics.addSoul(c.banner)) UnderworldRelics.refresh(c.killer);
        }
    }

    @SubscribeEvent
    public static void stop(net.neoforged.neoforge.event.server.ServerStoppedEvent e) {
        PENDING.clear();
        COUNTED.clear();
    }

    private SoulBannerKills() {}
}
