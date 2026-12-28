package com.thelongtravail.client;

import com.thelongtravail.TheLongTravail;
import com.thelongtravail.item.ColoringItem;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = TheLongTravail.MODID, value = Dist.CLIENT)
public final class ColoringUseClient {
    private static InteractionHand brushingHand;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (brushingHand == null) return;
        var mc = Minecraft.getInstance();
        if (mc.player == null
                || mc.screen != null
                || !mc.options.keyUse.isDown()
                || !(mc.player.getItemInHand(brushingHand).getItem() instanceof ColoringItem))
            brushingHand = null;
    }

    // 两个游戏刻之间也可能松开并重新按下使用键。
    @SubscribeEvent
    public static void mouse(InputEvent.MouseButton.Post event) {
        if (brushingHand != null
                && event.getAction() == GLFW.GLFW_RELEASE
                && Minecraft.getInstance().options.keyUse.matchesMouse(event.getButton()))
            brushingHand = null;
    }

    @SubscribeEvent
    public static void key(InputEvent.Key event) {
        if (brushingHand != null
                && event.getAction() == GLFW.GLFW_RELEASE
                && Minecraft.getInstance().options.keyUse.matches(event.getKey(), event.getScanCode()))
            brushingHand = null;
    }

    // 刷完或移开准星后，原版可能在同一次长按中再次发起使用。允许接着刷下一块。
    @SubscribeEvent
    public static void interaction(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem()) return;
        var mc = Minecraft.getInstance();
        var hand = event.getHand();
        if (mc.player == null || !(mc.player.getItemInHand(hand).getItem() instanceof ColoringItem))
            return;
        if (mc.hitResult instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK
                && ColoringItem.canBrush(mc.player.level(), hit.getBlockPos())) {
            brushingHand = hand;
        } else if (hand == brushingHand) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }
}
