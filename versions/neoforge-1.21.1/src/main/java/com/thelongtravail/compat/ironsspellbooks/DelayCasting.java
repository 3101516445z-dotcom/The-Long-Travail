package com.thelongtravail.compat.ironsspellbooks;

import com.thelongtravail.config.BoundlessItemsConfig;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.registries.ComponentRegistry;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.skillcasting.registry.SkillcastingAttributes;
import io.redspace.skillcasting.registry.SkillcastingDataComponents;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

public final class DelayCasting {
    // 版本号可能带 Minecraft 前缀，按施法组件的实际注册位置区分两代接口。
    static final boolean MODERN = ModList.get().isLoaded("skillcasting")
            && !BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(
                    ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "casting_implement"));

    private DelayCasting() {}

    // 1.21.1 的铁魔法由右击事件识别此组件，退出卷轴模式必须移除。
    public static void select(ItemStack stack, boolean active) {
        var component = MODERN ? SkillcastingDataComponents.CASTING_IMPLEMENT : ComponentRegistry.CASTING_IMPLEMENT;
        if (stack.has(component) == active) return;
        if (active) stack.set(component, Unit.INSTANCE);
        else stack.remove(component);
    }

    public static Item staff() {
        return ItemRegistry.ARTIFICER_STAFF.get();
    }

    public static void attributes(ItemAttributeModifierEvent event) {
        event.addModifier(
                MODERN ? SkillcastingAttributes.CAST_TIME_REDUCTION : AttributeRegistry.CAST_TIME_REDUCTION,
                modifier("delay_cast_time_reduction", "delay.castTimeReduction"), EquipmentSlotGroup.MAINHAND);
        event.addModifier(
                MODERN ? SkillcastingAttributes.COOLDOWN_REDUCTION : AttributeRegistry.COOLDOWN_REDUCTION,
                modifier("delay_cooldown_reduction", "delay.cooldownReduction"), EquipmentSlotGroup.MAINHAND);
    }

    private static AttributeModifier modifier(String id, String key) {
        return new AttributeModifier(ResourceLocation.fromNamespaceAndPath("the_long_travail", id),
                BoundlessItemsConfig.get(key), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }
}
