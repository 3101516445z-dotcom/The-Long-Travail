package com.thelongtravail.item;

import com.thelongtravail.AspectTheme;
import com.thelongtravail.equipment.AccessoryEquipRules;
import com.thelongtravail.flourishing.*;

import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.*;

public final class FlourishingAccessoryItem extends Item implements ICurioItem {
    private final boolean spring;

    public FlourishingAccessoryItem(boolean spring) {
        super(new Properties().stacksTo(1).rarity(Rarity.RARE));
        this.spring = spring;
    }

    @Override
    public Component getName(ItemStack stack) {
        return AspectTheme.FLOURISHING.name(super.getName(stack));
    }

    @Override
    public void onEquip(SlotContext context, ItemStack previous, ItemStack stack) {
        if (!spring && context.entity() instanceof net.minecraft.server.level.ServerPlayer p)
            Affection.reset(p);
    }

    @Override
    public void onUnequip(SlotContext context, ItemStack next, ItemStack stack) {
        if (!spring && context.entity() instanceof net.minecraft.server.level.ServerPlayer p)
            Affection.reset(p);
    }

    @Override
    public boolean canEquipFromUse(SlotContext context, ItemStack stack) {
        return spring || !context.entity().isShiftKeyDown();
    }

    @Override
    public boolean canRightClickEquip(ItemStack stack) {
        return true;
    }

    @Override
    public void inventoryTick(
            ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!spring && !level.isClientSide && entity.tickCount % 20 == 0)
            AffectionDeaths.get(level.getServer()).clean(stack);
    }

    @Override
    public boolean canEquip(SlotContext context, ItemStack stack) {
        if (!(context.entity() instanceof Player p)) return false;
        if (!AccessoryEquipRules.matchesSlot(context, Affection.declaredSlot(spring))
                || (!spring && !Affection.ownerAllowed(stack, p))) return false;
        return com.thelongtravail.equipment.AccessoryEquipRules.unique(context, this);
    }

    @Override
    public InteractionResult interactLivingEntity(
            ItemStack stack, Player p, LivingEntity target, InteractionHand hand) {
        if (spring) return InteractionResult.PASS;
        return Affection.bind(stack, p, target);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack stack = p.getItemInHand(hand);
        if (!spring && p.isShiftKeyDown()) {
            if (!level.isClientSide) {
                Affection.clear(stack);
                p.displayClientMessage(
                        com.thelongtravail.text.ActionMessages.text(
                                "message.the_long_travail.affection.cleared"),
                        true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        ItemSummary.append(stack, lines);
    }
}
