package com.thelongtravail.compat.goety;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.Polarice3.Goety.init.ModAttributes;
import com.thelongtravail.boundless.delay.LordsDelayItem;
import com.thelongtravail.config.BoundlessItemsConfig;
import com.thelongtravail.registry.ModRegistry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

import java.util.List;

public final class FocusStaff extends LordsDelayItem implements IWand {
    // 让公共物品工厂在未安装 Goety 时无需加载 IWand。
    public static Item newWand() {
        return new FocusStaff();
    }

    public static void register(RegisterCapabilitiesEvent event) {
        if (ModRegistry.LORDS_DELAY.isBound())
            event.registerItem(Capabilities.ItemHandler.ITEM,
                    (stack, context) -> new SoulUsingItemHandler(stack), ModRegistry.LORDS_DELAY.get());
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.NONE;
    }

    @Override
    protected Item caster(ItemStack stack) {
        return mode(stack) == Mode.FOCUS ? ModItems.DARK_WAND.get() : super.caster(stack);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        if (mode(stack) == Mode.FOCUS)
            ModItems.DARK_WAND.get().appendHoverText(stack, context, lines, flag);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity actor, int slot, boolean selected) {
        super.inventoryTick(stack, level, actor, slot, selected);
        if (mode(stack) == Mode.FOCUS)
            ModItems.DARK_WAND.get().inventoryTick(stack, level, actor, slot, selected);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity target) {
        return mode(stack) == Mode.FOCUS && ModItems.DARK_WAND.get().onLeftClickEntity(stack, player, target);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return mode(context.getItemInHand()) == Mode.FOCUS
                ? ModItems.DARK_WAND.get().useOn(context) : InteractionResult.PASS;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
            InteractionHand hand) {
        return mode(stack) == Mode.FOCUS
                ? ModItems.DARK_WAND.get().interactLivingEntity(stack, player, target, hand)
                : InteractionResult.PASS;
    }

    public static void attributes(ItemAttributeModifierEvent event) {
        event.addModifier(ModAttributes.CASTING_SPEED, new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath("the_long_travail", "delay_casting_speed"),
                BoundlessItemsConfig.get("delay.castTimeReduction"), AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND);
        event.addModifier(ModAttributes.COOLDOWN_DISCOUNT, new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath("the_long_travail", "delay_cooldown_discount"),
                BoundlessItemsConfig.get("delay.cooldownReduction"), AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND);
    }
}
