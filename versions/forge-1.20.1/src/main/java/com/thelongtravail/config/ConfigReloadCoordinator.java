package com.thelongtravail.config;

import com.thelongtravail.effect.EffectAttributes;
import com.thelongtravail.config.storage.ConfigFiles;

import com.thelongtravail.abyss.rain.RainEvents;
import com.thelongtravail.runtime.pools.RuntimePools;
import com.thelongtravail.farreach.goldenage.GoldenAgeActions;
import com.thelongtravail.flourishing.Affection;
import com.thelongtravail.network.TravailNetwork;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

// 配置发布后，在服务端线程按顺序刷新运行状态，最后同步客户端提示快照。
public final class ConfigReloadCoordinator {
    public static void onConfigReloading(ModConfigEvent.Reloading event) {
        if (!ConfigFiles.isCommonSpec(event.getConfig().getSpec())) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null)
            server.execute(
                    () -> {
                        if (server.isStopped()) return;
                        DeepValleyItemsConfig.checkTremorBlacklist();
                        RuntimePools.reload();
                        if (event.getConfig().getSpec() == TravailConfig.SPECS.get("effects.toml"))
                            EffectAttributes.refresh(server);
                        com.thelongtravail.abyss.abundance.LiquefiedAbundance.reload();
                        GoldenAgeActions.reload();
                        Affection.resetAll();
                        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                            player.inventoryMenu.slotsChanged(player.getInventory());
                            if (player.containerMenu != player.inventoryMenu)
                                player.containerMenu.slotsChanged(player.getInventory());
                        }
                        RainEvents.configReloaded(server);
                        TravailNetwork.broadcastTooltipConfig(server);
                    });
    }

    private ConfigReloadCoordinator() {}
}
