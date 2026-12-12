package com.thelongtravail.registry;

import com.thelongtravail.TheLongTravail;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModAttributes {
    private static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(
                    net.minecraft.core.registries.Registries.ATTRIBUTE, TheLongTravail.MODID);
    public static final DeferredHolder<Attribute, Attribute> INSIGHT =
            register("insight", Float.MAX_VALUE);
    public static final DeferredHolder<Attribute, Attribute> CRITICAL_CHANCE =
            registerPercent("critical_chance", 0, 1);
    public static final DeferredHolder<Attribute, Attribute> OVERLORD =
            registerPercent("overlord", 0, Float.MAX_VALUE);

    public static final DeferredHolder<Attribute, Attribute> GROUND_SPEED_BONUS =
            register("ground_speed_bonus", Float.MAX_VALUE);

    public static final DeferredHolder<Attribute, Attribute> FIRE_WEAKNESS =
            registerPercent("fire_weakness", 1, Float.MAX_VALUE);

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
            String name, double defaultValue, double maximum) {
        return ATTRIBUTES.register(
                name,
                () ->
                        com.thelongtravail.compat.attributeslib.PercentAttributes.create(
                                name, defaultValue, maximum));
    }

    public static void register(IEventBus bus) {
        ATTRIBUTES.register(bus);
        bus.addListener(ModAttributes::attach);
    }

    private static void attach(EntityAttributeModificationEvent event) {
        for (var type : event.getTypes()) {
            for (var entry :
                    java.util.List.of(
                            INSIGHT,
                            CRITICAL_CHANCE,
                            OVERLORD,
                            GROUND_SPEED_BONUS,
                            FIRE_WEAKNESS)) {
                if (!event.has(type, entry)) event.add(type, entry);
            }
        }
    }

    private ModAttributes() {}
}
