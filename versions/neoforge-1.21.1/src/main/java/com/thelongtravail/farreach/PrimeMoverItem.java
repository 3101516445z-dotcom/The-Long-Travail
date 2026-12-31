package com.thelongtravail.farreach;

import com.thelongtravail.AspectTheme;
import com.thelongtravail.item.ItemSummary;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;

import java.util.List;

public final class PrimeMoverItem extends BowItem {
    public PrimeMoverItem() {
        super(new Properties().durability(1536));
    }

    @Override
    public Component getName(ItemStack stack) {
        return AspectTheme.FAR_REACH.name(super.getName(stack));
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, List<Component> out, TooltipFlag flag) {
        ItemSummary.append(stack, out);
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return 20;
    }

    @Override
    public boolean isValidRepairItem(ItemStack bow, ItemStack material) {
        return material.is(Items.GOLD_INGOT) || super.isValidRepairItem(bow, material);
    }

    @Override
    public AbstractArrow customArrow(AbstractArrow arrow, ItemStack ammo, ItemStack weapon) {
        // 女仆在创建箭矢前已结束使用物品，按满弓处理。
        if (!arrow.level().isClientSide && arrow.getOwner() instanceof LivingEntity shooter) {
            int ticks = shooter.getTicksUsingItem();
            PrimeMover.mark(arrow, ticks > 0 ? getPowerForTime(ticks) : 1);
        }
        return arrow;
    }
}
