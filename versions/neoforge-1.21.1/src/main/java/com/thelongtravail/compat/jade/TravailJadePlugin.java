package com.thelongtravail.compat.jade;

import com.thelongtravail.text.TooltipStyle;

import com.thelongtravail.TheLongTravail;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.JadeIds;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public final class TravailJadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.addTooltipCollectedCallback(
                (box, accessor) -> {
                    var tooltip = box.getTooltip();
                    if (!(accessor instanceof EntityAccessor entityAccessor)
                            || !(entityAccessor.getEntity() instanceof ItemEntity item)
                            || !TheLongTravail.MODID.equals(
                                    BuiltInRegistries.ITEM
                                            .getKey(item.getItem().getItem())
                                            .getNamespace())) {
                        return;
                    }
                    if (tooltip.get(JadeIds.MC_ITEM_TOOLTIP).isEmpty()) {
                        return;
                    }
                    tooltip.remove(JadeIds.MC_ITEM_TOOLTIP);
                    tooltip.add(
                            Component.translatable(
                                            "tooltip.the_long_travail.jade.pick_up_for_details")
                                    .withStyle(style -> style.withColor(TooltipStyle.BODY_COLOR)),
                            JadeIds.MC_ITEM_TOOLTIP);
                });
    }
}
