package com.thelongtravail.registry;

import com.thelongtravail.config.ItemAcquisitionConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public record AcquisitionCondition(String item) implements ICondition {
    private static final MapCodec<AcquisitionCondition> CODEC =
            Codec.STRING.fieldOf("item").xmap(AcquisitionCondition::new, AcquisitionCondition::item);

    public static void register(IEventBus bus) {
        var conditions = DeferredRegister.create(
                NeoForgeRegistries.Keys.CONDITION_CODECS, "the_long_travail");
        conditions.register("acquisition", () -> CODEC);
        conditions.register(bus);
    }

    @Override
    public MapCodec<AcquisitionCondition> codec() {
        return CODEC;
    }

    @Override
    public boolean test(IContext context) {
        return ItemAcquisitionConfig.enabled(item);
    }
}
