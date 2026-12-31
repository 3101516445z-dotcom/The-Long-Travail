package com.thelongtravail.compat.ironsspellbooks;

import com.thelongtravail.config.BoundlessItemsConfig;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.registries.ComponentRegistry;
import io.redspace.ironsspellbooks.registries.ItemRegistry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

public final class DelayCasting {
    private DelayCasting() {}

    // 1.21.1 的铁魔法由右击事件识别此组件，退出卷轴模式必须移除。
    public static void select(ItemStack stack, boolean active) {
        if (stack.has(ComponentRegistry.CASTING_IMPLEMENT) == active) return;
        if (active) stack.set(ComponentRegistry.CASTING_IMPLEMENT, Unit.INSTANCE);
        else stack.remove(ComponentRegistry.CASTING_IMPLEMENT);
    }

    public static Item staff() {
        return ItemRegistry.ARTIFICER_STAFF.get();
    }

    public static void attributes(ItemAttributeModifierEvent event) {
        event.addModifier(AttributeRegistry.CAST_TIME_REDUCTION, new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath("the_long_travail", "delay_cast_time_reduction"),
                BoundlessItemsConfig.get("delay.castTimeReduction"), AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                EquipmentSlotGroup.MAINHAND);
        event.addModifier(AttributeRegistry.COOLDOWN_REDUCTION, new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath("the_long_travail", "delay_cooldown_reduction"),
                BoundlessItemsConfig.get("delay.cooldownReduction"), AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                EquipmentSlotGroup.MAINHAND);
    }
}
