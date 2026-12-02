package com.thelongtravail.compat.maid;

import com.github.tartaricacid.touhoulittlemaid.api.event.MaidAndItemTransformEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.network.message.SyncBaublePackage;
import com.thelongtravail.TravailAspect;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.bus.api.*;
import net.minecraft.core.registries.BuiltInRegistries;

import top.theillusivec4.curios.api.event.CurioCanEquipEvent;

import java.util.List;
import java.util.UUID;

// 承接 Forge 事件和兼容入口；可变状态由 MaidRuntimeState 管理。
public final class MaidAccessoryRuntime {
    public enum Phase {
        INACTIVE,
        MALICE,
        WITNESS
    }

    public static void init() {
        NeoForge.EVENT_BUS.register(new MaidAccessoryRuntime());
        NeoForge.EVENT_BUS.register(new MaidBaubleSync());
    }

    public static List<Item> items() {
        return MaidAccessories.items();
    }

    public static boolean isMaid(Entity e) {
        return e instanceof EntityMaid;
    }

    public static void watch(EntityMaid m) {
        MaidRuntimeState.watch(m);
    }

    public static void equipmentChanged(EntityMaid m) {
        MaidRuntimeState.equipmentChanged(m);
    }

    public static void equipmentChanged(EntityMaid m, ItemStack changed) {
        MaidRuntimeState.equipmentChanged(m, changed);
    }

    public static ItemStack equipped(EntityMaid m, Item item) {
        return MaidAccess.equipped(m, item);
    }

    public static UUID lorentzOwner(LivingEntity e) {
        return e instanceof EntityMaid m ? m.getOwnerUUID() : null;
    }

    public static ServerPlayer owner(EntityMaid m) {
        return MaidAccess.owner(m);
    }

    public static LivingEntity quixoteAttacker(DamageSource source) {
        return attacker(source);
    }

    public static UUID quixoteOwner(LivingEntity e) {
        return e instanceof EntityMaid m ? m.getOwnerUUID() : null;
    }

    public static int quixoteCooldown(LivingEntity e, String key, int ticks) {
        return MaidRuntimeState.quixoteCooldown(e, key, ticks);
    }

    public static int relicPhase(LivingEntity e) {
        return MaidAccessoryRules.relicPhase(e);
    }

    public static Phase phase(EntityMaid m, TravailAspect aspect) {
        return MaidAccessoryRules.phase(m, aspect);
    }

    public static UUID identity(LivingEntity e) {
        return MaidAccess.identity(e);
    }

    public static void starCooldown(LivingEntity e, int ticks) {
        MaidRuntimeState.starCooldown(e, ticks);
    }

    public static boolean canHarm(LivingEntity attacker, Player other) {
        return MaidAccessoryRules.canHarm(attacker, other);
    }

    private static EntityMaid attacker(DamageSource source) {
        return MaidCombatCalculations.attacker(source);
    }

    public static double swimBonus(EntityMaid m) {
        return MaidAccessoryRules.swimBonus(m);
    }

    public static Phase eki(EntityMaid m) {
        return MaidAccessoryRules.eki(m);
    }

    public static void tick(EntityMaid m) {
        MaidPeriodicEffects.tick(m);
    }

    private static List<SyncBaublePackage> lanternChanges(
            EntityMaid m, CompoundTag previous, CompoundTag current) {
        return MaidBaubleSync.changes(m, previous, current);
    }

    // 在战斗记录写入前限伤，使万法皆通校验的记录与实际扣血一致。
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void horizonDamage(
            net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event) {
        if (event.getEntity() instanceof EntityMaid)
            event.setNewDamage(
                    com.thelongtravail.farreach.HorizonTheory.capDamage(
                            event.getEntity(), event.getSource(), event.getNewDamage()));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void denyCurios(CurioCanEquipEvent e) {
        if (e.getEntity() instanceof EntityMaid
                && "the_long_travail"
                        .equals(
                                net.minecraft.core.registries.BuiltInRegistries.ITEM
                                        .getKey(e.getStack().getItem())
                                        .getNamespace()))
            e.setEquipResult(net.neoforged.neoforge.common.util.TriState.FALSE);
    }

    @SubscribeEvent
    public void join(EntityJoinLevelEvent e) {
        if (e.getEntity() instanceof EntityMaid m) watch(m);
    }

    @SubscribeEvent
    public void leave(EntityLeaveLevelEvent e) {
        MaidRuntimeState.leave(e);
    }

    @SubscribeEvent
    public void transformOut(MaidAndItemTransformEvent.ToItem e) {
        MaidRuntimeState.transformOut(e);
    }

    @SubscribeEvent
    public void transformIn(MaidAndItemTransformEvent.ToMaid e) {
        MaidRuntimeState.transformIn(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void effect(MobEffectEvent.Applicable e) {
        MaidCombatFeedback.effect(e);
    }

    @SubscribeEvent
    public void death(LivingDeathEvent e) {
        MaidCombatFeedback.death(e);
    }

    @SubscribeEvent
    public void serverTick(ServerTickEvent.Post e) {
        MaidRuntimeMaintenance.serverTick(e);
    }

    @SubscribeEvent
    public void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e) {
        MaidRuntimeState.stopped(e);
    }
}
