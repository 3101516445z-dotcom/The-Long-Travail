package com.thelongtravail.client.visual;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.io.IOException;

@EventBusSubscriber(
        modid = "the_long_travail",
        value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.MOD)
public final class VisualDeprivationRenderer {
    private static ShaderInstance shader;

    @SubscribeEvent
    public static void register(RegisterShadersEvent event) throws IOException {
        event.registerShader(
                new ShaderInstance(
                        event.getResourceProvider(),
                        ResourceLocation.fromNamespaceAndPath("the_long_travail", "visual_deprivation"),
                        DefaultVertexFormat.POSITION),
                value -> shader = value);
    }

    public static void render(float partial) {
        var mc = Minecraft.getInstance();
        float envelope = VisualDeprivationClient.envelope(mc.player, partial);
        if (shader == null || envelope <= 0) return;
        var style = VisualDeprivationClient.style(partial);
        float pulse = VisualDeprivationClient.pulse(partial, style);
        float radius = style.radius() * (1 + (1 - pulse) * style.pulseRadius());
        shader.safeGetUniform("Veil")
                .set(envelope * pulse, style.darkening(), style.opacity(), radius);
        shader.safeGetUniform("Softness").set(style.softness());
        var previous = RenderSystem.getShader();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        try {
            RenderSystem.setShader(() -> shader);
            var buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
            buffer.addVertex(-1, -1, 0);
            buffer.addVertex(1, -1, 0);
            buffer.addVertex(1, 1, 0);
            buffer.addVertex(-1, 1, 0);
            BufferUploader.drawWithShader(buffer.buildOrThrow());
        } finally {
            RenderSystem.setShader(() -> previous);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
        }
    }

    private VisualDeprivationRenderer() {}
}
