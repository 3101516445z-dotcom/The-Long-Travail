package com.thelongtravail.compat.attributeslib;

import com.thelongtravail.TheLongTravail;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.fml.ModList;

public final class PercentAttributes {
    public static Attribute create(String name, double defaultValue, double maximum) {
        if (ModList.get().isLoaded("apothic_attributes")) {
            try {
                return com.thelongtravail.compat.DirectCalls.call(
                        () -> Direct.create(name, defaultValue, maximum));
            } catch (ReflectiveOperationException | LinkageError error) {
                TheLongTravail.LOGGER.warn(
                        "Apothic Attributes percent formatter unavailable for {}", name, error);
            }
        }
        return new RangedAttribute(
                        "attribute.name." + TheLongTravail.MODID + "." + name,
                        defaultValue,
                        0,
                        maximum)
                .setSyncable(true);
    }

    private static final class Direct {
        static Attribute create(String name, double defaultValue, double maximum) {
            return new net.neoforged.neoforge.common.PercentageAttribute(
                            "attribute.name." + TheLongTravail.MODID + "." + name,
                            defaultValue,
                            0D,
                            maximum)
                    .setSyncable(true);
        }
    }

    private PercentAttributes() {}
}
