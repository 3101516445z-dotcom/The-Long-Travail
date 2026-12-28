package com.thelongtravail.item;

import com.thelongtravail.menu.ColoringMenu;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class ColoringItem extends BrushItem {
    public static int brushIncrement(Player player, int increment) {
        return player.getUseItem().getItem() instanceof ColoringItem ? 4 : increment;
    }

    public ColoringItem() {
        super(new Properties()
                .stacksTo(1)
                .component(
                        DataComponents.TOOL,
                        Tiers.DIAMOND.createToolProperties(BlockTags.MINEABLE_WITH_SHOVEL)));
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withStyle(NameColoring::travailStyle);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && player.isShiftKeyDown())
            return use(context.getLevel(), player, context.getHand()).getResult();
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) return super.use(level, player, hand);
        if (player instanceof ServerPlayer server)
            server.openMenu(
                    new SimpleMenuProvider(
                            (id, inventory, viewer) -> new ColoringMenu(id, inventory),
                            Component.translatable("item.the_long_travail.coloring")));
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ItemSummary.append(stack, lines);
    }
}
