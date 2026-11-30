package com.thelongtravail.item;

import com.thelongtravail.AspectTheme;
import com.thelongtravail.equipment.AccessoryEquipRules;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

public final class FarReachAccessoryItem extends Item implements ICurioItem {
    private final boolean gold;

    public FarReachAccessoryItem(boolean gold) {
        super(new Properties().stacksTo(1).rarity(Rarity.RARE));
        this.gold = gold;
    }

    @Override
    public void inventoryTick(
            ItemStack stack,
            Level level,
            net.minecraft.world.entity.Entity entity,
            int slot,
            boolean selected) {
        if (gold && entity instanceof net.minecraft.server.level.ServerPlayer p)
            com.thelongtravail.api.CarryingApi.inventoryTick(p, this, slot);
    }

    @Override
    public Component getName(ItemStack stack) {
        return AspectTheme.FAR_REACH.name(super.getName(stack));
    }

    @Override
    public boolean canEquip(SlotContext c, ItemStack s) {
        return !gold && AccessoryEquipRules.canEquipUnique(c, this, "back");
    }

    @Override
    public boolean canEquipFromUse(SlotContext c, ItemStack s) {
        return !gold && !c.entity().isShiftKeyDown();
    }

    @Override
    public boolean canRightClickEquip(ItemStack s) {
        return !gold;
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(
            Level level,
            net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (gold || !player.isShiftKeyDown())
            return net.minecraft.world.InteractionResultHolder.pass(stack);
        if (!level.isClientSide) {
            boolean enabled = com.thelongtravail.farreach.icarus.IcarusFlight.toggle(stack);
            player.displayClientMessage(
                    com.thelongtravail.text.ActionMessages.text(
                            "message.the_long_travail.icarus.flight_" + (enabled ? "on" : "off")),
                    true);
        }
        return net.minecraft.world.InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, Level level, List<Component> out, TooltipFlag flag) {
        ItemSummary.append(stack, out);
    }
}
