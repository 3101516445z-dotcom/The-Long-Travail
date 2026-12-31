package com.thelongtravail.boundless;

import com.thelongtravail.TheLongTravail;
import com.thelongtravail.boundless.delay.Daylight;
import com.thelongtravail.boundless.delay.LordsDelayItem;
import com.thelongtravail.boundless.dream.DreamLandingSearch;
import com.thelongtravail.boundless.dream.DreamState;
import com.thelongtravail.boundless.timestop.FrozenBlockEvents;
import com.thelongtravail.boundless.timestop.FrozenContainers;
import com.thelongtravail.boundless.timestop.FrozenEntityClock;
import com.thelongtravail.boundless.timestop.StarVoiceState;
import com.thelongtravail.boundless.timestop.TimeStopManager;
import com.thelongtravail.compat.ironsspellbooks.DelayCasting;
import com.thelongtravail.runtime.player.PlayerCooldowns;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = TheLongTravail.MODID)
public final class BoundlessEvents {
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void changeStaff(LivingEquipmentChangeEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && (LordsDelayItem.castsScrolls(event.getFrom())
                        || LordsDelayItem.castsScrolls(event.getTo())))
            DelayCasting.equipmentChanged(player);
    }

    @SubscribeEvent
    public static void tickPre(ServerTickEvent.Pre e) {
        tick(e, false);
    }

    @SubscribeEvent
    public static void tickPost(ServerTickEvent.Post e) {
        tick(e, true);
    }

    private static void tick(ServerTickEvent e, boolean end) {
        if (end) {
            DreamLandingSearch.tick(e.getServer());
            Daylight.tick();
        } else Daylight.prepare();
        for (var l : e.getServer().getAllLevels()) {
            TimeStopManager.get(l).tick(end);
            FrozenBlockEvents.get(l).tick(l);
        }
        if (!end)
            for (ServerPlayer p : e.getServer().getPlayerList().getPlayers()) {
                if (!TimeStopManager.frozen(p)) {
                    StarVoiceState.tick(p);
                    DreamState.tick(p);
                }
                if (e.getServer().getTickCount() % 20 == 0)
                    com.thelongtravail.network.BoundlessPacket.sendDream(p, DreamState.active(p));
                if (p.containerMenu != p.inventoryMenu
                        && FrozenContainers.frozen(e.getServer(), p.containerMenu))
                    p.closeContainer();
            }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        interact(event);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        interact(event);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        interact(event);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        interact(event);
        // 新物品和配置变更后的第一次右击可能早于物品栏更新。
        if (!event.isCanceled()) LordsDelayItem.syncCasting(event.getItemStack());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        interact(event);
    }

    private static void interact(PlayerInteractEvent e) {
        boolean block =
                e instanceof PlayerInteractEvent.LeftClickBlock
                        || e instanceof PlayerInteractEvent.RightClickBlock;
        if (e instanceof net.neoforged.bus.api.ICancellableEvent cancellable
                && (TimeStopManager.frozen(e.getEntity())
                        || block && TimeStopManager.frozen(e.getLevel(), e.getPos())))
            cancellable.setCanceled(true);
    }

    @SubscribeEvent
    public static void spawned(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) {
        if (!(e.getLevel() instanceof net.minecraft.server.level.ServerLevel level)
                || !TimeStopManager.active(level)) return;
        var entity = e.getEntity();
        if (entity instanceof net.minecraft.world.entity.projectile.Projectile
                || entity instanceof net.minecraft.world.entity.OwnableEntity
                || entity instanceof net.minecraft.world.entity.animal.allay.Allay
                || entity instanceof net.minecraft.world.entity.projectile.EvokerFangs
                || entity instanceof net.minecraft.world.entity.LightningBolt
                || entity instanceof net.minecraft.world.entity.player.Player
                || TimeStopManager.fields(level).stream()
                        .anyMatch(f -> f.allies.contains(entity.getUUID())))
            TimeStopManager.get(level).markSyncDirty();
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            com.thelongtravail.boundless.timestop.TimeStopSync.forget(p);
            TimeStopManager.login(p);
            DreamState.finish(p);
            com.thelongtravail.network.TimeStopPacket.send(p.serverLevel());
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p)
            com.thelongtravail.network.BoundlessPacket.sendDream(p, DreamState.active(p));
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            com.thelongtravail.boundless.timestop.TimeStopSync.forget(p);
            DreamState.finish(p);
            DreamLandingSearch.cancel(p);
        }
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            com.thelongtravail.boundless.timestop.TimeStopSync.forget(p);
            DreamState.finish(p, p.isAlive());
            com.thelongtravail.network.TimeStopPacket.send(p.serverLevel());
        }
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone e) {
        for (String key :
                new String[] {
                    DreamState.COOLDOWN,
                    StarVoiceState.COOLDOWN,
                    StarVoiceState.INTERVAL,
                    StarVoiceState.RECEIVED_INTERVAL
                })
            PlayerCooldowns.startTicks(
                    e.getEntity(), key, PlayerCooldowns.storedTicks(e.getOriginal(), key));
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent e) {
        Daylight.stop();
        for (ServerPlayer p : e.getServer().getPlayerList().getPlayers()) DreamState.finish(p);
        DreamLandingSearch.clear();
        TimeStopManager.stopping(e.getServer());
        for (var l : e.getServer().getAllLevels()) FrozenBlockEvents.get(l).tick(l);
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent e) {
        DreamLandingSearch.clear();
        TimeStopManager.clear();
        FrozenEntityClock.clear();
    }

    private BoundlessEvents() {}
}
