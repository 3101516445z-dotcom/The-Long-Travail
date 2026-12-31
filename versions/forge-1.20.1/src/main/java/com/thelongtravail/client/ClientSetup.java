package com.thelongtravail.client;

import com.thelongtravail.client.diary.DiaryActionSounds;
import com.thelongtravail.client.diary.DiaryHintTooltip;
import com.thelongtravail.client.diary.DiaryProgressTooltip;
import com.thelongtravail.client.flight.PrinceFlightClient;
import com.thelongtravail.client.lighting.LanternLightingClient;
import com.thelongtravail.client.visual.VisualDeprivationClient;
import com.thelongtravail.compat.sounds.EffectSounds;
import com.thelongtravail.registry.ModRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;

// 客户端注册与网络接收绑定；工作由 ModBus 在客户端生命周期内调用。
final class ClientSetup {
    static void registerEntityRenderers(
            net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(
                ModRegistry.NEW_WORLD_PROJECTILE.get(),
                net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        event.registerEntityRenderer(
                ModRegistry.WAYGUIDE_ENTITY.get(),
                context ->
                        new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(
                                context, 1.0F, true));
    }

    private static void registerPrimeMoverProperties() {
        // 按物品栈实例判断，双持时只有正在使用的弓切换模型。
        if (!ModRegistry.PRIME_MOVER.isPresent()) return;
        var bow = ModRegistry.PRIME_MOVER.get();
        ItemProperties.register(
                bow,
                ResourceLocation.withDefaultNamespace("pulling"),
                (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem() && entity.getUseItem() == stack
                                ? 1.0F
                                : 0.0F);
        ItemProperties.register(
                bow,
                ResourceLocation.withDefaultNamespace("pull"),
                (stack, level, entity, seed) ->
                        entity != null && entity.getUseItem() == stack
                                ? entity.getTicksUsingItem() / 20.0F
                                : 0.0F);
    }

    static void setup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
        event.enqueueWork(
                () -> {
                    AbundanceUseClient.initialize();
                    registerPrimeMoverProperties();
                    com.thelongtravail.network.InsertedEffectPacket.receiver =
                            InsertedEffectClient::receive;
                    com.thelongtravail.item.ItemSummary.generator = ThemeTooltips::append;
                    com.thelongtravail.item.ThemeItemText.whisperKey =
                            () ->
                                    ThemeTooltips.keyName(BoundlessClient.WHISPER)
                                            .copy()
                                            .withStyle(
                                                    style ->
                                                            style.withColor(
                                                                    com.thelongtravail.text
                                                                            .TooltipStyle
                                                                            .ACCENT_COLOR));
                    net.minecraft.client.gui.screens.MenuScreens.register(
                            ModRegistry.COLORING_MENU.get(), ColoringScreen::new);
                    com.thelongtravail.network.PrinceFlightPacket.receiver =
                            PrinceFlightClient::receive;
                    com.thelongtravail.network.ExecutionTerminationPacket.receiver =
                            ExecutionTerminationClient::receive;
                    com.thelongtravail.network.LanternPacket.receiver =
                            LanternLightingClient::receive;
                    com.thelongtravail.network.EffectNotice.receiver = EffectSounds::receive;
                    com.thelongtravail.network.ItemSoundCue.receiver = DiaryActionSounds::receive;
                    com.thelongtravail.network.StiffPacket.receiver =
                            packet -> {
                                var player = Minecraft.getInstance().player;
                                if (player != null)
                                    com.thelongtravail.runtime.effects.StiffState.accept(
                                            player, packet.remaining());
                            };
                    com.thelongtravail.network.VisualDeprivationPacket.receiver =
                            packet -> {
                                if (packet.progress())
                                    VisualDeprivationClient.progress(packet.remaining());
                                else
                                    VisualDeprivationClient.accept(
                                            packet.remaining(), packet.total(), packet.immediate());
                            };
                });
    }

    static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(TravailClientEvents.OPEN_DIARY);
    }

    static void registerTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(DiaryProgressTooltip.class, DiaryProgressTooltip.Renderer::new);
        event.register(DiaryHintTooltip.class, DiaryHintTooltip.Renderer::new);
    }

    private ClientSetup() {}
}
