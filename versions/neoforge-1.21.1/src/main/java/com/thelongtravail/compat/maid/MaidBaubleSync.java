package com.thelongtravail.compat.maid;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.neoforged.neoforge.network.PacketDistributor;
import com.github.tartaricacid.touhoulittlemaid.network.message.SyncBaublePackage;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.*;

// 所有苦旅女仆饰品均按槽位同步；不能将筛选后的列表作为 fullSync 发送。
public final class MaidBaubleSync {
    private static final Map<EntityMaid, CompoundTag> PREVIOUS = new WeakHashMap<>();

    public static CompoundTag snapshot(EntityMaid maid) {
        CompoundTag out = new CompoundTag();
        var slots = maid.getMaidBauble();
        for (int i = 0; i < slots.getSlots(); i++) {
            ItemStack s = slots.getStackInSlot(i);
            if (MaidAccessories.items().contains(s.getItem()))
                out.put(Integer.toString(i), s.save(maid.registryAccess()));
        }
        return out;
    }

    public static List<SyncBaublePackage> changes(
            EntityMaid maid, CompoundTag previous, CompoundTag current) {
        Set<String> keys = new TreeSet<>();
        if (previous != null) keys.addAll(previous.getAllKeys());
        if (current != null) keys.addAll(current.getAllKeys());
        List<SyncBaublePackage> out = new ArrayList<>();
        var slots = maid.getMaidBauble();
        for (String key : keys) {
            if (previous != null
                    && current != null
                    && Objects.equals(previous.get(key), current.get(key))) continue;
            int slot = Integer.parseInt(key);
            if (slot >= 0 && slot < slots.getSlots())
                out.add(
                        SyncBaublePackage.partialSync(
                                maid.getId(), slot, slots.getStackInSlot(slot).copy()));
        }
        return out;
    }

    public static void watch(EntityMaid maid) {
        if (!maid.level().isClientSide) PREVIOUS.putIfAbsent(maid, new CompoundTag());
    }

    @SubscribeEvent
    public void end(ServerTickEvent.Post e) {
        for (var maid : new ArrayList<>(PREVIOUS.keySet())) {
            if (maid.isRemoved()) {
                PREVIOUS.remove(maid);
                continue;
            }
            CompoundTag current = snapshot(maid);
            if (!Objects.equals(PREVIOUS.get(maid), current)) MaidSeaBottleSlots.changed(maid);
            for (var message : changes(maid, PREVIOUS.get(maid), current))
                PacketDistributor.sendToPlayersTrackingEntity(maid, message);
            PREVIOUS.put(maid, current);
        }
    }

    @SubscribeEvent
    public void tracking(PlayerEvent.StartTracking e) {
        if (e.getTarget() instanceof EntityMaid maid
                && e.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
            for (var message : changes(maid, null, snapshot(maid)))
                PacketDistributor.sendToPlayer(player, message);
            watch(maid);
        }
    }

    @SubscribeEvent
    public void stop(net.neoforged.neoforge.event.server.ServerStoppedEvent e) {
        PREVIOUS.clear();
    }
}
