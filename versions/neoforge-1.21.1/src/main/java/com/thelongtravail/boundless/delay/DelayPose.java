package com.thelongtravail.boundless.delay;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.thelongtravail.boundless.delay.LordsDelayItem.Mode;

import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public final class DelayPose implements IClientItemExtensions {
    // 卷轴模式沿用铁魔法常态持杖姿势，聚晶模式仅在施法时接管。
    private static IClientItemExtensions casterExtensions(ItemStack stack) {
        return IClientItemExtensions.of(((LordsDelayItem) stack.getItem()).caster(stack));
    }

    @Override
    public ArmPose getArmPose(LivingEntity user, InteractionHand hand, ItemStack stack) {
        Mode mode = LordsDelayItem.mode(stack);
        if (mode != Mode.SPELL && (!user.isUsingItem() || user.getUsedItemHand() != hand)) return null;
        return switch (mode) {
            case SPELL, FOCUS -> casterExtensions(stack).getArmPose(user, hand, stack);
            case TIME -> ArmPose.BRUSH;
            default -> null;
        };
    }

    @Override
    public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm,
            ItemStack stack, float partialTick, float equip, float swing) {
        InteractionHand hand = arm == player.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (!player.isUsingItem() || player.getUsedItemHand() != hand) return false;
        Mode mode = LordsDelayItem.mode(stack);
        if (mode == Mode.FOCUS)
            return casterExtensions(stack).applyForgeHandTransform(
                    pose, player, arm, stack, partialTick, equip, swing);
        if (mode != Mode.TIME) return false;

        float lift = Math.min(1.0F, (player.getTicksUsingItem() + partialTick) / 5.0F);
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        pose.translate(side * (0.56F - 0.09F * lift), -0.52F - 0.6F * equip + 0.1F * lift, -0.72F);
        pose.mulPose(Axis.XP.rotationDegrees(-22.0F * lift));
        return true;
    }
}
