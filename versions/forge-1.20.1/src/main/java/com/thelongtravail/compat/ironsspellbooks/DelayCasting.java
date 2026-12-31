package com.thelongtravail.compat.ironsspellbooks;

import com.thelongtravail.config.BoundlessItemsConfig;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.registries.ItemRegistry;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.ItemAttributeModifierEvent;

import java.util.UUID;

public final class DelayCasting {
    private DelayCasting() {}

    public static Item staff() {
        return ItemRegistry.ARTIFICER_STAFF.get();
    }

    public static void attributes(ItemAttributeModifierEvent event) {
        event.addModifier(AttributeRegistry.CAST_TIME_REDUCTION.get(), new AttributeModifier(
                UUID.fromString("b0f871e4-f474-5d02-bbdb-3e304588aea6"), "delay_cast_time_reduction",
                BoundlessItemsConfig.get("delay.castTimeReduction"), AttributeModifier.Operation.MULTIPLY_BASE));
        event.addModifier(AttributeRegistry.COOLDOWN_REDUCTION.get(), new AttributeModifier(
                UUID.fromString("405c0e50-74f6-5d8c-8527-8af7af36151b"), "delay_cooldown_reduction",
                BoundlessItemsConfig.get("delay.cooldownReduction"), AttributeModifier.Operation.MULTIPLY_BASE));
    }
}
