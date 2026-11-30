package com.thelongtravail.item;

import com.thelongtravail.AspectTheme;
import com.thelongtravail.equipment.AccessoryEquipRules;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

public final class SwordLanternItem extends Item implements ICurioItem {
    public SwordLanternItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.RARE));
    }

    @Override
    public Component getName(ItemStack s) {
        return AspectTheme.DEEP_VALLEY.name(super.getName(s));
    }

    @Override
    public boolean canEquip(SlotContext c, ItemStack s) {
        return AccessoryEquipRules.canEquipUnique(c, this, "belt");
    }

    @Override
    public boolean canEquipFromUse(SlotContext c, ItemStack s) {
        return !c.entity().isShiftKeyDown();
    }

    @Override
    public boolean canRightClickEquip(ItemStack s) {
        return true;
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(
            Level level,
            net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown())
            return net.minecraft.world.InteractionResultHolder.pass(stack);
        if (!level.isClientSide) {
            boolean enabled = com.thelongtravail.valley.lantern.LanternSources.toggle(stack);
            player.displayClientMessage(
                    com.thelongtravail.text.ActionMessages.text(
                            "message.the_long_travail.sword_lantern.light_"
                                    + (enabled ? "on" : "off")),
                    true);
        }
        return net.minecraft.world.InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, Level l, List<Component> out, TooltipFlag f) {
        ItemSummary.append(s, out);
    }
}
