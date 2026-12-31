package com.thelongtravail.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.datafixers.util.Either;
import com.thelongtravail.TheLongTravail;
import com.thelongtravail.boundless.delay.DelayPose;
import com.thelongtravail.client.diary.DiaryActionSounds;
import com.thelongtravail.client.diary.DiaryDialogue;
import com.thelongtravail.client.diary.DiaryInputRouter;
import com.thelongtravail.client.diary.DiarySession;
import com.thelongtravail.client.visual.VisualDeprivationClient;
import com.thelongtravail.client.visual.VisualDeprivationFog;
import com.thelongtravail.item.NameColoring;
import com.thelongtravail.network.JourneySync;

import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import org.lwjgl.glfw.GLFW;

public final class TravailClientEvents {
    public static final KeyMapping OPEN_DIARY =
            new KeyMapping(
                    "key.the_long_travail.open_diary",
                    KeyConflictContext.GUI,
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_LEFT_SHIFT,
                    "key.categories.the_long_travail");

    @EventBusSubscriber(
            modid = TheLongTravail.MODID,
            value = Dist.CLIENT,
            bus = EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        @SubscribeEvent
        public static void registerScreens(
                net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) {
            event.register(
                    com.thelongtravail.registry.ModRegistry.COLORING_MENU.get(),
                    ColoringScreen::new);
        }

        @SubscribeEvent
        public static void registerEntityRenderers(
                net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
            ClientSetup.registerEntityRenderers(event);
        }

        @SubscribeEvent
        public static void setup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
            ClientSetup.setup(event);
        }

        @SubscribeEvent
        public static void registerExtensions(RegisterClientExtensionsEvent event) {
            var delay = com.thelongtravail.registry.ModRegistry.LORDS_DELAY;
            if (delay.isBound()) event.registerItem(new DelayPose(), delay.get());
        }

        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            ClientSetup.registerKeys(event);
        }

        @SubscribeEvent
        public static void registerTooltipComponents(
                RegisterClientTooltipComponentFactoriesEvent event) {
            ClientSetup.registerTooltipComponents(event);
        }
    }

    @EventBusSubscriber(
            modid = TheLongTravail.MODID,
            value = Dist.CLIENT,
            bus = EventBusSubscriber.Bus.GAME)
    public static final class ForgeBus {
        @SubscribeEvent
        public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
            if (true) {
                com.thelongtravail.compat.sounds.EffectSounds.tick();
                DiaryActionSounds.tick();
                VisualDeprivationClient.tick();
            }
        }

        @SubscribeEvent(
                priority = net.neoforged.bus.api.EventPriority.LOWEST,
                receiveCanceled = true)
        public static void renderFog(
                net.neoforged.neoforge.client.event.ViewportEvent.RenderFog event) {
            VisualDeprivationFog.renderFog(event);
        }

        @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
        public static void fogColor(
                net.neoforged.neoforge.client.event.ViewportEvent.ComputeFogColor event) {
            VisualDeprivationFog.color(event);
        }

        @SubscribeEvent
        public static void logout(
                net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
            if (event.getPlayer() != null)
                com.thelongtravail.runtime.effects.StiffState.accept(event.getPlayer(), 0);
            JourneySync.reset();
            DiaryDialogue.clear();
            DiaryActionSounds.clear();
            com.thelongtravail.compat.sounds.EffectSounds.clear();
            com.thelongtravail.network.TooltipConfigSync.reset();
            VisualDeprivationClient.reset();
            DiaryInputRouter.clear();
            DiarySession.logout();
        }

        @SubscribeEvent
        public static void tooltipText(ItemTooltipEvent event) {
            DiarySession.tooltipText(event);
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void render(ScreenEvent.Render.Pre event) {
            DiarySession.render(event);
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void renderReadingLayer(ScreenEvent.Render.Post event) {
            DiarySession.renderReadingLayer(event);
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void tooltip(RenderTooltipEvent.GatherComponents event) {
            // 物品提示事件组装完名称后，对标题整行应用施色。
            var elements = event.getTooltipElements();
            int choice = NameColoring.selection(event.getItemStack());
            if (choice >= 0
                    && choice != NameColoring.CLEAR
                    && !elements.isEmpty()
                    && elements.get(0).left().orElse(null) instanceof Component title) {
                elements.set(0, Either.left(NameColoring.decorate(event.getItemStack(), title)));
            }
            DiarySession.tooltip(event);
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void keyPressed(ScreenEvent.KeyPressed.Pre event) {
            DiaryInputRouter.keyPressed(event);
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
        public static void keyReleased(ScreenEvent.KeyReleased.Pre event) {
            DiaryInputRouter.keyReleased(event);
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void character(ScreenEvent.CharacterTyped.Pre event) {
            DiaryInputRouter.character(event);
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void mousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
            DiaryInputRouter.mousePressed(event);
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
        public static void mouseReleased(ScreenEvent.MouseButtonReleased.Pre event) {
            DiaryInputRouter.mouseReleased(event);
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void mouseDragged(ScreenEvent.MouseDragged.Pre event) {
            DiaryInputRouter.mouseDragged(event);
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void scroll(ScreenEvent.MouseScrolled.Pre event) {
            DiaryInputRouter.scroll(event);
        }

        @SubscribeEvent
        public static void screenClosed(ScreenEvent.Closing event) {
            DiarySession.screenClosed(event);
        }
    }

    public static Component holdKeyLabel(KeyMapping binding) {
        return DiaryInputRouter.holdKeyLabel(binding);
    }

    public static boolean suppressBackgroundTooltip() {
        return DiarySession.suppressBackgroundTooltip();
    }

    public static boolean isReading() {
        return DiarySession.isReading();
    }

    private TravailClientEvents() {}
}
