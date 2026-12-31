package com.thelongtravail.valley.canopy;

import com.thelongtravail.AspectTheme;
import com.thelongtravail.item.ItemSummary;
import com.thelongtravail.valley.canopy.CanopyBlock.Mode;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.util.List;

public final class CanopyItem extends BlockItem {
    public CanopyItem(CanopyBlock block) {
        super(block, new Properties().stacksTo(1));
    }

    public static Mode mode(ItemStack stack) {
        var state = stack.getTagElement(BLOCK_STATE_TAG);
        return state == null ? Mode.MONSTER
                : CanopyBlock.MODE.getValue(state.getString(CanopyBlock.MODE.getName()))
                        .orElse(Mode.MONSTER).available();
    }

    @Override
    public Component getName(ItemStack stack) {
        return AspectTheme.DEEP_VALLEY.name(super.getName(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> out, TooltipFlag flag) {
        ItemSummary.append(stack, out);
    }
}
