package com.thelongtravail.valley.canopy;

import com.thelongtravail.AspectTheme;
import com.thelongtravail.item.ItemSummary;
import com.thelongtravail.valley.canopy.CanopyBlock.Mode;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BlockItemStateProperties;

import java.util.List;

public final class CanopyItem extends BlockItem {
    public CanopyItem(CanopyBlock block) {
        super(block, new Properties().stacksTo(1));
    }

    public static Mode mode(ItemStack stack) {
        var state = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
        return java.util.Objects.requireNonNullElse(state.get(CanopyBlock.MODE), Mode.MONSTER).available();
    }

    @Override
    public Component getName(ItemStack stack) {
        return AspectTheme.DEEP_VALLEY.name(super.getName(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> out, TooltipFlag flag) {
        ItemSummary.append(stack, out);
    }
}
