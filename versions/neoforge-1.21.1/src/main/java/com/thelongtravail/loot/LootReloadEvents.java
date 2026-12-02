package com.thelongtravail.loot;

import com.thelongtravail.TheLongTravail;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = TheLongTravail.MODID)
public final class LootReloadEvents {
    @SubscribeEvent
    public static void beforeResourceReload(AddReloadListenerEvent event) {
        // 此事件早于资源重载任务启动；同步读取，确保战利品表反序列化使用本次规则。
        // 不能放进后置重载监听器，否则可能晚于战利品表加载。
        UnifiedLoot.reload();
        LootItemCollector.clearCache();
    }

    @SubscribeEvent
    public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
        LootItemCollector.clearCache();
        UnifiedLoot.reset();
    }

    private LootReloadEvents() {}
}
