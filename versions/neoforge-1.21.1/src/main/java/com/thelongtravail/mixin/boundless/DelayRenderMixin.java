package com.thelongtravail.mixin.boundless;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.thelongtravail.boundless.delay.LordsDelayItem;
import com.thelongtravail.config.BoundlessItemsConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
abstract class DelayRenderMixin {
    @Inject(method = "renderItem", at = @At("TAIL"))
    private void travail$stars(LivingEntity user, ItemStack stack, ItemDisplayContext view,
            boolean left, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (!LordsDelayItem.controlsTime(stack) || !user.isUsingItem()
                || user.getUsedItemHand() != InteractionHand.MAIN_HAND
                || !LordsDelayItem.controlsTime(user.getUseItem())
                || left != (user.getMainArm() == HumanoidArm.LEFT)) return;

        Minecraft mc = Minecraft.getInstance();
        float time = user.getTicksUsingItem() + mc.getTimer().getGameTimeDeltaPartialTick(false);
        int ramp = Math.max(1, BoundlessItemsConfig.ticks("delay.accelerationSeconds"));
        float progress = Math.min(1, time / ramp);
        pose.pushPose();
        // 手臂姿势由调用方提供，复用物品视角变换。晶体中心为模型坐标 (8, 25, 8)。
        mc.getItemRenderer().getModel(stack, user.level(), user, user.getId() + view.ordinal())
                .applyTransform(view, pose, left);
        pose.translate(0, 17 / 16.0, 0);
        var vertices = buffers.getBuffer(RenderType.debugQuads());
        double rotation = time * (.035 + .05 * progress) - .025 * progress * progress * ramp;
        Vector3f center = new Vector3f();
        for (int i = 0; i < 10; i++) {
            float fade = Math.min(1, progress * 10 + 2 - i);
            if (fade <= 0) break;
            double phase = rotation + i * 2.4;
            float x = (float) Math.cos(phase) * .19f;
            float y = (float) Math.sin(phase * .7 + i) * .28f;
            float z = (float) Math.sin(phase) * .19f;
            pose.last().pose().transformPosition(x, y, z, center);
            int color = (i & 1) == 0 ? 0xffca54 : 0x74d7ff;
            float size = (.009f + .005f * (float) Math.sin(phase * 2)) * fade;
            travail$quad(vertices, center, size, size / 3, color);
            travail$quad(vertices, center, size / 3, size, color);
        }
        pose.popPose();
    }

    @Unique
    private static void travail$quad(VertexConsumer out, Vector3f p, float dx, float dy, int color) {
        int r = color >> 16, g = color >> 8 & 255, b = color & 255;
        out.addVertex(p.x - dx, p.y - dy, p.z).setColor(r, g, b, 235);
        out.addVertex(p.x + dx, p.y - dy, p.z).setColor(r, g, b, 235);
        out.addVertex(p.x + dx, p.y + dy, p.z).setColor(r, g, b, 235);
        out.addVertex(p.x - dx, p.y + dy, p.z).setColor(r, g, b, 235);
    }
}
