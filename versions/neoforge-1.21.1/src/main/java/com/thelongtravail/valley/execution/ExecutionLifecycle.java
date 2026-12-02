package com.thelongtravail.valley.execution;

import com.thelongtravail.TheLongTravail;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = TheLongTravail.MODID)
public final class ExecutionLifecycle {
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void joining(EntityJoinLevelEvent event) {
        if (ExecutionCleanup.quarantined(event.getEntity())) event.setCanceled(true);
    }

    private ExecutionLifecycle() {}
}
