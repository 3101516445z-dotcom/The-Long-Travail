package com.thelongtravail.boundless.timestop;

import com.thelongtravail.TheLongTravail;
import com.thelongtravail.diagnostics.HotPathMetrics.Counter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import java.util.*;

@EventBusSubscriber(modid = TheLongTravail.MODID)
public final class ProjectileIndex {
    private static final long AUDIT_INTERVAL = 200;
    private static final Map<ServerLevel, State> WORLDS = new IdentityHashMap<>();

    private static final class State {
        final Set<Projectile> entities = Collections.newSetFromMap(new IdentityHashMap<>());
        long audited = Long.MIN_VALUE;
    }

    public static List<Projectile> snapshot(ServerLevel level) {
        State state = WORLDS.computeIfAbsent(level, ignored -> new State());
        long now = level.getGameTime();
        if (state.audited == Long.MIN_VALUE
                || now < state.audited
                || now - state.audited >= AUDIT_INTERVAL) {
            state.entities.clear();
            for (var entity : level.getAllEntities()) {
                Counter.SYNC_ENTITY_VISITS.add(1);
                if (entity instanceof Projectile projectile) state.entities.add(projectile);
            }
            state.audited = now;
        }
        state.entities.removeIf(
                entity -> {
                    Counter.PROJECTILE_INDEX_CHECKS.add(1);
                    // JoinLevelEvent 发生在真正加入实体管理器之前；排除后续监听器取消的生成。
                    return entity.isRemoved()
                            || entity.level() != level
                            || level.getEntity(entity.getUUID()) != entity;
                });
        return List.copyOf(state.entities);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void joined(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level
                && event.getEntity() instanceof Projectile projectile) {
            State state = WORLDS.get(level);
            if (state != null) state.entities.add(projectile);
        }
    }

    @SubscribeEvent
    public static void left(EntityLeaveLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            State state = WORLDS.get(level);
            if (state != null) state.entities.remove(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void unloaded(LevelEvent.Unload event) {
        WORLDS.remove(event.getLevel());
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        clear();
    }

    public static void clear() {
        WORLDS.clear();
    }

    private ProjectileIndex() {}
}
