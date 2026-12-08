package com.thelongtravail.client.diary;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.thelongtravail.TheLongTravail;
import com.thelongtravail.client.DrawScopedCache;
import com.thelongtravail.item.NameColoring;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.io.IOException;

@EventBusSubscriber(
        modid = TheLongTravail.MODID,
        value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.MOD)
public final class DiaryFontEffects {
    private static ShaderInstance shader;
    private static long resourceGeneration;

    public static long resourceGeneration() {
        return resourceGeneration;
    }

    private static final com.thelongtravail.AspectTheme[] THEMES =
            com.thelongtravail.AspectTheme.values();
    public static final int AFFIX_DIARY = 15,
            AFFIX_ASPECT = 16,
            AFFIX_DIARY_HALO = 17,
            AFFIX_ASPECT_HALO = 18;
    private static final boolean[] loggedMaterials = new boolean[AFFIX_ASPECT_HALO + 1];
    private static final long EPOCH = System.nanoTime();

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(
                new ShaderInstance(
                        event.getResourceProvider(),
                        ResourceLocation.fromNamespaceAndPath(TheLongTravail.MODID, "diary_font"),
                        DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP),
                loaded -> {
                    shader = loaded;
                    resourceGeneration++;
                    DiaryDialogue.clear();
                    java.util.Arrays.fill(loggedMaterials, false);
                    TheLongTravail.LOGGER.info("Diary font shader loaded");
                });
    }

    private static final ThreadLocal<MaterialProbe> PROBE =
            ThreadLocal.withInitial(MaterialProbe::new);

    private static final class MaterialProbe implements net.minecraft.util.FormattedCharSink {
        int material;
        boolean mixed, busy;

        public boolean accept(int index, net.minecraft.network.chat.Style style, int codePoint) {
            if (Character.isWhitespace(codePoint)) return true;
            int current = materialForStyle(style);
            if (current < 0 || (material >= 0 && material != current)) {
                mixed = true;
                return false;
            }
            material = current;
            return true;
        }
    }

    private static String renderMarker(String marker) {
        return marker != null && marker.startsWith(NameColoring.MARKER_PREFIX)
                ? marker.substring(NameColoring.MARKER_PREFIX.length())
                : marker;
    }

    static boolean isColoring(String marker) {
        return marker != null
                && (marker.startsWith(NameColoring.MARKER_PREFIX)
                        || marker.startsWith("the_long_travail:prose:")
                                && marker.endsWith(":coloring:auto"));
    }

    static int materialForStyle(net.minecraft.network.chat.Style style) {
        return materialForMarker(renderMarker(style.getInsertion()));
    }

    private static int materialForMarker(String marker) {
        int current =
                "the_long_travail:name".equals(marker)
                        ? 0
                        : marker != null && marker.startsWith("the_long_travail:prose:") ? 1 : -1;
        var theme = com.thelongtravail.AspectTheme.fromMarker(marker);
        if (theme != null) current = theme.material();
        if ("the_long_travail:apotheosis:name".equals(marker)) current = AFFIX_DIARY;
        if ("the_long_travail:apotheosis:aspect".equals(marker)) current = AFFIX_ASPECT;
        return current;
    }

    public static int material(FormattedCharSequence text) {
        if (text instanceof DiaryText.Unmarked) return -1;
        MaterialProbe probe = PROBE.get();
        if (probe.busy) probe = new MaterialProbe();
        probe.busy = true;
        probe.material = -1;
        probe.mixed = false;
        try {
            text.accept(probe);
            return probe.mixed ? -1 : probe.material;
        } finally {
            probe.busy = false;
        }
    }

    public static float sweepWidth(FormattedCharSequence text) {
        float[] width = {1};
        text.accept(
                (index, style, codePoint) -> {
                    String marker = renderMarker(style.getInsertion());
                    if (marker != null && marker.startsWith("the_long_travail:prose:")) {
                        if (marker.endsWith(":coloring:auto")) {
                            width[0] =
                                    Math.max(
                                            1,
                                            net.minecraft.client.Minecraft.getInstance()
                                                    .font
                                                    .width(text));
                            if (marker.startsWith("the_long_travail:prose:flavor:"))
                                width[0] = -width[0];
                            return false;
                        }
                        try {
                            width[0] =
                                    Math.max(
                                            1,
                                            Float.parseFloat(
                                                    marker.substring(marker.lastIndexOf(':') + 1)));

                            if (marker.startsWith("the_long_travail:prose:flavor:"))
                                width[0] = -width[0];
                        } catch (NumberFormatException ignored) {
                        }
                        return false;
                    }
                    return true;
                });
        return width[0];
    }

    public static MultiBufferSource buffers(
            MultiBufferSource original, int material, float originX, float sweepWidth) {
        return new MaterialBuffers(original, material, originX, sweepWidth);
    }

    private static final class MaterialBuffers extends DrawScopedCache<RenderType, RenderType>
            implements MultiBufferSource {
        private final MultiBufferSource original;
        private final int material;
        private final float originX, sweepWidth;

        private MaterialBuffers(
                MultiBufferSource original, int material, float originX, float sweepWidth) {
            this.original = original;
            this.material = material;
            this.originX = originX;
            this.sweepWidth = sweepWidth;
        }

        public com.mojang.blaze3d.vertex.VertexConsumer getBuffer(RenderType type) {
            return original.getBuffer(value(type));
        }

        protected RenderType create(RenderType type) {
            return new MaterialType(type, material, originX, sweepWidth);
        }
    }

    private static final class MaterialType extends RenderType {
        private MaterialType(RenderType original, int material, float originX, float sweepWidth) {
            super(
                    "travail_font",
                    original.format(),
                    original.mode(),
                    original.bufferSize(),
                    false,
                    false,
                    () -> setup(original, material, originX, sweepWidth),
                    original::clearRenderState);
        }
    }

    private static void setup(RenderType original, int material, float originX, float sweepWidth) {
        original.setupRenderState();
        if (shader == null) return;
        ShaderInstance originalShader = RenderSystem.getShader();
        String name = originalShader == null ? "" : originalShader.getName();
        if (name.contains("stroke") || name.contains("background")) return;
        int atlas = name.contains("sdf") ? 2 : name.contains("intensity") ? 1 : 0;
        if (!loggedMaterials[material]) {
            loggedMaterials[material] = true;
            TheLongTravail.LOGGER.info(
                    "Diary text material active: {}, original shader: {}, atlas: {}",
                    material >= AFFIX_DIARY
                            ? "affix " + material
                            : material == 0
                                    ? "name"
                                    : material == 1
                                            ? "prose"
                                            : material == 2
                                                    ? "rippling halo"
                                                    : THEMES[(material - 3) % THEMES.length].name()
                                                            + (material >= 9 ? " halo" : ""),
                    name,
                    atlas);
        }
        RenderSystem.setShader(() -> shader);
        shader.safeGetUniform("Seconds").set((System.nanoTime() - EPOCH) / 1_000_000_000F % 3600F);
        shader.safeGetUniform("Material").set((float) material);
        shader.safeGetUniform("AtlasMode").set((float) atlas);
        shader.safeGetUniform("OriginX").set(originX);
        shader.safeGetUniform("SweepWidth").set(sweepWidth);
        if (material >= 3 && material < AFFIX_DIARY) {
            var theme = THEMES[(material - 3) % THEMES.length];
            setPalette("ThemeDark", theme.dark);
            setPalette("ThemeMain", theme.main);
            setPalette("ThemeHighlight", theme.highlight);
            shader.safeGetUniform("Barren")
                    .set(theme == com.thelongtravail.AspectTheme.FAR_REACH ? 1F : 0F);
        }
    }

    private static void setPalette(String uniform, int color) {
        shader.safeGetUniform(uniform)
                .set(
                        ((color >> 16) & 255) / 255F,
                        ((color >> 8) & 255) / 255F,
                        (color & 255) / 255F);
    }

    private DiaryFontEffects() {}
}
