package com.thelongtravail.registry;

import com.thelongtravail.TheLongTravail;
import com.thelongtravail.compat.attributeslib.PercentAttributes;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModAttributes {
    private static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(ForgeRegistries.ATTRIBUTES, TheLongTravail.MODID);
    public static final RegistryObject<Attribute> INSIGHT = register("insight", Float.MAX_VALUE);
    public static final RegistryObject<Attribute> CRITICAL_CHANCE =
            registerPercent("critical_chance", 0, 1);
    public static final RegistryObject<Attribute> OVERLORD =
            registerPercent("overlord", 0, Float.MAX_VALUE);

    public static final RegistryObject<Attribute> GROUND_SPEED_BONUS =
            register("ground_speed_bonus", Float.MAX_VALUE);

    public static final RegistryObject<Attribute> FIRE_WEAKNESS =
            registerPercent("fire_weakness", 1, Float.MAX_VALUE);

    private static RegistryObject<Attribute> register(String name, double maximum) {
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

    private static RegistryObject<Attribute> registerPercent(
            String name, double defaultValue, double maximum) {
        return ATTRIBUTES.register(
                name, () -> PercentAttributes.create(name, defaultValue, maximum));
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
                if (!event.has(type, entry.get())) event.add(type, entry.get());
            }
        }
    }

    private ModAttributes() {}
}
