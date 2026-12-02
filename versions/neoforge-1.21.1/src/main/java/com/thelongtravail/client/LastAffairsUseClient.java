package com.thelongtravail.client;

import com.thelongtravail.item.LastAffairsItem;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = "the_long_travail", value = Dist.CLIENT)
public final class LastAffairsUseClient {
    private static Component displayed;
    private static boolean active, yielded;

    @SubscribeEvent
    public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        var gui = (com.thelongtravail.mixin.presentation.SkillNoticeGuiAccessor) mc.gui;
        boolean using =
                mc.player != null
                        && mc.player.isUsingItem()
                        && mc.player.getUseItem().getItem() instanceof LastAffairsItem;
        if (!using) {
            if (displayed != null && gui.travail$getOverlayMessage() == displayed) {
                gui.travail$setOverlayMessage(Component.empty());
                gui.travail$setOverlayMessageTime(0);
            }
            active = yielded = false;
            displayed = null;
            return;
        }
        if (active && gui.travail$getOverlayMessage() != displayed) yielded = true;
        if (!active) {
            displayed =
                    LastAffairsItem.message(
                            LastAffairsItem.spawn(mc.player.getUseItem())
                                    ? "charging_spawn"
                                    : "charging_death");
            mc.gui.setOverlayMessage(displayed, false);
            active = true;
        }
        if (!yielded && !mc.isPaused()) gui.travail$setOverlayMessageTime(60);
    }

    @SubscribeEvent
    public static void render(RenderGuiLayerEvent.Post event) {
        if (!event.getName().equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.OVERLAY_MESSAGE)) return;
        var mc = Minecraft.getInstance();
        if (!active
                || yielded
                || displayed == null
                || mc.player == null
                || mc.options.hideGui
                || !mc.player.isUsingItem()) return;
        var stack = mc.player.getUseItem();
        if (!(stack.getItem() instanceof LastAffairsItem)) return;
        var gui = mc.gui;
        int width = mc.font.width(displayed);
        int baseline =
                event.getGuiGraphics().guiHeight()
                        - Math.max(Math.max(gui.leftHeight, gui.rightHeight) + 9, 68);
        ThinProgressBar.render(
                event.getGuiGraphics(),
                event.getGuiGraphics().guiWidth() / 2 - width / 2,
                baseline + mc.font.lineHeight - 1,
                width,
                (double) mc.player.getTicksUsingItem() / stack.getUseDuration(mc.player));
    }

    private LastAffairsUseClient() {}
}
