package com.thelongtravail.item;

import com.thelongtravail.AspectTheme;
import com.thelongtravail.config.WuchangConfig;
import com.thelongtravail.equipment.AccessoryEquipRules;
import com.thelongtravail.text.ActionMessages;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

public final class WuchangItem extends Item implements ICurioItem {
    private static final String KEY = "TravailSoulCollection";

    public WuchangItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.RARE));
    }

    @Override
    public Component getName(ItemStack stack) {
        return AspectTheme.UNDERWORLD.name(super.getName(stack));
    }

    @Override
    public boolean canEquip(SlotContext context, ItemStack stack) {
        return AccessoryEquipRules.canEquipUnique(context, this, "head");
    }

    @Override
    public boolean canEquipFromUse(SlotContext context, ItemStack stack) {
        return !context.entity().isShiftKeyDown();
    }

    @Override
    public boolean canRightClickEquip(ItemStack stack) {
        return true;
    }

    public static boolean collecting(ItemStack stack) {
        return collecting(stack, WuchangConfig.COLLECTION.get());
    }

    public static boolean collecting(ItemStack stack, boolean fallback) {
        var tag = stack.getTag();
        return tag != null && tag.contains(KEY) ? tag.getBoolean(KEY) : fallback;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) return InteractionResultHolder.pass(stack);
        if (!level.isClientSide) {
            boolean enabled = !collecting(stack);
            stack.getOrCreateTag().putBoolean(KEY, enabled);
            player.displayClientMessage(
                    ActionMessages.text(
                            "message.the_long_travail.wuchang.collection_"
                                    + (enabled ? "on" : "off")),
                    true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        ItemSummary.append(stack, lines);
    }
}
