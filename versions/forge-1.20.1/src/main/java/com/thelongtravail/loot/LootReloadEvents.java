package com.thelongtravail.loot;

import com.thelongtravail.TheLongTravail;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TheLongTravail.MODID)
public final class LootReloadEvents {
    @SubscribeEvent
    public static void beforeResourceReload(AddReloadListenerEvent event) {
        LootItemCollector.clearCache();
    }

    @SubscribeEvent
    public static void stopped(net.minecraftforge.event.server.ServerStoppedEvent event) {
        LootItemCollector.clearCache();
    }

    private LootReloadEvents() {}
}
