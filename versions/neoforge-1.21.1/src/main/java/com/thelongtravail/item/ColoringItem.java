package com.thelongtravail.item;

import com.thelongtravail.menu.ColoringMenu;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;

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

    // 由使用独立刷扫进度的兼容方块实体实现。
    public interface BrushTarget {}

    public static boolean canBrush(Level level, BlockPos pos) {
        if (level.getBlockState(pos).getBlock() instanceof BrushableBlock) return true;
        var entity = level.getBlockEntity(pos);
        return entity instanceof BrushableBlockEntity || entity instanceof BrushTarget;
    }

    // useOn 在方块交互之后执行，保留箱子、工作台等方块的原版优先级。
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (canBrush(context.getLevel(), context.getClickedPos())) return super.useOn(context);
        return use(context.getLevel(), player, context.getHand()).getResult();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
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
