package com.thelongtravail.boundless.delay;

import com.thelongtravail.boundless.timestop.TimeStopManager;
import com.thelongtravail.config.BoundlessItemsConfig;

import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.SleepFinishedTimeEvent;

@EventBusSubscriber(modid = "the_long_travail")
public final class Daylight {
    private static ServerPlayer owner;
    private static TimeAcceleration local;
    private static int elapsed;
    private static double fraction;

    private Daylight() {}

    private static boolean allowed(Player player) {
        return player.level().dimension() == Level.OVERWORLD && player.isAlive()
                && !player.isSpectator() && !player.isRemoved()
                && player.level().getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)
                && !TimeStopManager.frozen(player);
    }

    static boolean begin(Player player) {
        if (player.level().isClientSide) return player.level().dimension() == Level.OVERWORLD;
        if (!(player instanceof ServerPlayer p) || !allowed(p)
                || !BoundlessItemsConfig.TIME_ACCELERATION.get() || owner != null) return false;
        owner = p;
        local = new TimeAcceleration(p.serverLevel());
        elapsed = 0;
        fraction = 0;
        return true;
    }

    static void release(LivingEntity user) {
        if (owner == user) clear();
    }

    private static void clear() {
        owner = null;
        local = null;
        TimeAcceleration.clear();
    }

    public static void stop() {
        ServerPlayer player = owner;
        clear();
        if (player != null && player.getUseItem().getItem() instanceof LordsDelayItem) player.stopUsingItem();
    }

    @SubscribeEvent
    public static void sleep(SleepFinishedTimeEvent event) {
        if (owner != null && event.getLevel() == owner.level()) stop();
    }

    private static boolean using() {
        return owner != null && allowed(owner) && BoundlessItemsConfig.TIME_ACCELERATION.get()
                && owner.getUseItem() == owner.getMainHandItem()
                && LordsDelayItem.controlsTime(owner.getUseItem());
    }

    private static double progress() {
        int ramp = BoundlessItemsConfig.ticks("delay.accelerationSeconds");
        double value = ramp == 0 ? 1 : Math.min(1, (elapsed + .5) / ramp);
        return value * value;
    }

    public static void prepare() {
        TimeAcceleration.clear();
        if (using()) local.prepare(owner, BoundlessItemsConfig.get("delay.maxTimeMultiplier"), progress());
    }

    // 原版已推进一刻。额外昼夜时间不受局部更新预算影响。
    public static void tick() {
        TimeAcceleration.clear();
        if (owner == null) return;
        if (!owner.server.tickRateManager().runsNormally()) return;
        if (!using()) {
            stop();
            return;
        }
        fraction += (BoundlessItemsConfig.get("delay.maxTimeMultiplier") - 1) * progress();
        elapsed++;
        int extra = (int) fraction;
        if (extra == 0) return;
        fraction -= extra;
        var level = owner.serverLevel();
        level.setDayTime(level.getDayTime() + extra);
        // 原版每秒校时一次会让太阳跳动，仅在加速时向主世界逐刻校时。
        var packet = new ClientboundSetTimePacket(level.getGameTime(), level.getDayTime(), true);
        for (var player : level.players()) player.connection.send(packet);
    }
}
