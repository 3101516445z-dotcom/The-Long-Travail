package com.thelongtravail.item;

import com.thelongtravail.AspectTheme;
import com.thelongtravail.equipment.AccessoryEquipRules;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public final class SeaSaltHolidayItem extends Item implements ICurioItem {
    public SeaSaltHolidayItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.RARE));
    }

    @Override
    public Component getName(ItemStack stack) {
        return AspectTheme.ABYSS.name(super.getName(stack));
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ItemSummary.append(stack, lines);
    }

    @Override
    public boolean canEquip(SlotContext context, ItemStack stack) {
        return AccessoryEquipRules.canEquipUnique(context, this, "body");
    }

    @Override
    public boolean canEquipFromUse(SlotContext context, ItemStack stack) {
        return !context.entity().isShiftKeyDown();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) return InteractionResultHolder.pass(stack);
        if (level.isClientSide) com.thelongtravail.client.HolidayBook.open(stack);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
