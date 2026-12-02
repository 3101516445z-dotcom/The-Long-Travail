package com.thelongtravail.client;

import com.thelongtravail.TheLongTravail;
import com.thelongtravail.client.timestop.TimeStopClient;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

// 无垠客户端装配：先处理梦境，再处理时停，统一保持初始化和退出顺序。
public final class BoundlessClientEvents {
    @EventBusSubscriber(
            modid = TheLongTravail.MODID,
            value = Dist.CLIENT,
            bus = EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent event) {
            BoundlessClient.register(event);
            TimeStopClient.setup();
        }
    }

    @EventBusSubscriber(modid = TheLongTravail.MODID, value = Dist.CLIENT)
    public static final class BoundlessForgeBus {
        @SubscribeEvent
        public static void tick(ClientTickEvent.Post event) {
            BoundlessClient.tick(event);
        }

        @SubscribeEvent
        public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
            BoundlessClient.clear();
            TimeStopClient.clear();
        }
    }

    private BoundlessClientEvents() {}
}
