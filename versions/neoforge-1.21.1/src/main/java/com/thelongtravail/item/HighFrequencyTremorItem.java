package com.thelongtravail.item;

import com.thelongtravail.AspectTheme;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

import java.util.List;

public final class HighFrequencyTremorItem extends PickaxeItem {
    public HighFrequencyTremorItem() {
        super(Tiers.NETHERITE, new Properties().fireResistant().rarity(Rarity.RARE)
                .attributes(createAttributes(Tiers.NETHERITE, 1, -2.8F)));
    }

    @Override
    public Component getName(ItemStack stack) {
        return AspectTheme.DEEP_VALLEY.name(super.getName(stack));
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> out, TooltipFlag f) {
        ItemSummary.append(s, out);
    }
}
