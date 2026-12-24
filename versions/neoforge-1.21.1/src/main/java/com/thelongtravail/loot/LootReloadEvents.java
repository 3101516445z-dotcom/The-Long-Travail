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
        // 1.21.1 此时战利品表已反序列化，配置在首张表注入前读取。
        LootItemCollector.clearCache();
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        LootItemCollector.clearCache();
        UnifiedLoot.reset();
    }

    private LootReloadEvents() {}
}
