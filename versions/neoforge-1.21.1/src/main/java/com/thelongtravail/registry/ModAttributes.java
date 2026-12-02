package com.thelongtravail.registry;

import com.thelongtravail.TheLongTravail;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModAttributes {
    private static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(
                    net.minecraft.core.registries.Registries.ATTRIBUTE, TheLongTravail.MODID);
    public static final DeferredHolder<Attribute, Attribute> INSIGHT =
            register("insight", Float.MAX_VALUE);
    public static final DeferredHolder<Attribute, Attribute> CRITICAL_CHANCE =
            registerPercent("critical_chance", 1);
    public static final DeferredHolder<Attribute, Attribute> OVERLORD =
            registerPercent("overlord", Float.MAX_VALUE);

    public static final DeferredHolder<Attribute, Attribute> GROUND_SPEED_BONUS =
            register("ground_speed_bonus", Float.MAX_VALUE);

    private static DeferredHolder<Attribute, Attribute> register(String name, double maximum) {
        return ATTRIBUTES.register(
                name,
                () ->
                        new RangedAttribute(
                                        "attribute.name." + TheLongTravail.MODID + "." + name,
                                        0,
                                        0,
                                        maximum)
                                .setSyncable(true));
    }

    private static DeferredHolder<Attribute, Attribute> registerPercent(
            String name, double maximum) {
        return ATTRIBUTES.register(
                name,
                () ->
                        com.thelongtravail.compat.attributeslib.PercentAttributes.create(
                                name, maximum));
    }

    public static void register(IEventBus bus) {
        ATTRIBUTES.register(bus);
        bus.addListener(ModAttributes::attach);
    }

    private static void attach(EntityAttributeModificationEvent event) {
        for (var type : event.getTypes()) {
            for (var entry :
                    java.util.List.of(INSIGHT, CRITICAL_CHANCE, OVERLORD, GROUND_SPEED_BONUS)) {
                if (!event.has(type, entry)) event.add(type, entry);
            }
        }
    }

    private ModAttributes() {}
}
