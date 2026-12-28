package com.thelongtravail.loot;

import com.thelongtravail.TheLongTravail;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@EventBusSubscriber(modid = TheLongTravail.MODID)
public final class LootReloadEvents {
    @SubscribeEvent
    public static void clearLootCache(AddReloadListenerEvent event) {
        LootItemCollector.clearCache();
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        LootItemCollector.clearCache();
    }

    private LootReloadEvents() {}
}
