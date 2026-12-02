package com.thelongtravail.client;

import com.thelongtravail.client.diary.DiaryActionSounds;
import com.thelongtravail.client.diary.DiaryHintTooltip;
import com.thelongtravail.client.diary.DiaryProgressTooltip;
import com.thelongtravail.client.flight.PrinceFlightClient;
import com.thelongtravail.client.lighting.LanternLightingClient;
import com.thelongtravail.client.visual.VisualDeprivationClient;
import com.thelongtravail.registry.ModRegistry;

import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

// 客户端注册与网络接收绑定；工作由 ModBus 在客户端生命周期内调用。
final class ClientSetup {
    static void registerEntityRenderers(
            net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(
                ModRegistry.WAYGUIDE_ENTITY.get(),
                context ->
                        new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(
                                context, 1.0F, true));
    }

    static void setup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        event.enqueueWork(
                () -> {
                    AbundanceUseClient.initialize();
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
                    com.thelongtravail.network.PrinceFlightPacket.receiver =
                            PrinceFlightClient::receive;
                    com.thelongtravail.network.ExecutionTerminationPacket.receiver =
                            ExecutionTerminationClient::receive;
                    com.thelongtravail.network.LanternPacket.receiver =
                            LanternLightingClient::receive;
                    com.thelongtravail.network.EffectNotice.receiver =
                            com.thelongtravail.compat.sounds.EffectSounds::receive;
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
