package com.thelongtravail.compat.fluid;

import com.thelongtravail.abyss.copy.CopyStorage;
import com.wintercogs.beyonddimensions.api.storage.key.IStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.KeyAmount;
import com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey;

import net.minecraft.nbt.*;
import net.minecraft.world.item.ItemStack;

import java.util.*;

// Beyond Dimensions 0.7.30: 只处理物质球的实际库存，不解释过滤样本或网络绑定。
final class FluidBeyondStore {
    private static final String API = "com.wintercogs.beyonddimensions.api.storage.key.";
    private static final String ITEM = API + "impl.ItemStackKey";
    private static final Set<String> IMPLEMENTATIONS =
            Set.of(
                    ITEM,
                    API + "impl.FluidStackKey",
                    API + "impl.EnergyStackKey",
                    "com.wintercogs.beyonddimensions.integration.module.botania.storage.ManaStackKey",
                    "com.wintercogs.beyonddimensions.integration.module.ars.storage.SourceStackKey",
                    "com.wintercogs.beyonddimensions.integration.module.mekanism.storage.GasStackKey",
                    "com.wintercogs.beyonddimensions.integration.module.mekanism.storage.InfusionStackKey",
                    "com.wintercogs.beyonddimensions.integration.module.mekanism.storage.PigmentStackKey",
                    "com.wintercogs.beyonddimensions.integration.module.mekanism.storage.SlurryStackKey");

    static void transform(CopyStorage.Context graph, CompoundTag data, int depth) throws Exception {
        var components = data.getCompound("components");
        String inventory = "beyonddimensions:istack_slots";
        if (components.contains(inventory)) {
            var codec = KeyAmount.CODEC.listOf();
            var ops = graph.registries().createSerializationContext(NbtOps.INSTANCE);
            var entries = codec.parse(ops, components.get(inventory)).getOrThrow();
            var result = new ArrayList<KeyAmount>();
            for (var entry : entries) {
                var key = entry.key();
                if (entry.isEmpty() || !IMPLEMENTATIONS.contains(key.getClass().getName()))
                    throw new IllegalStateException("Unsupported or empty matter ball resource");
                if (key instanceof ItemStackKey item) {
                    var copy = graph.item(item.copyStackWithCount(1), depth + 4);
                    if (copy.isEmpty()) continue;
                    key = new ItemStackKey(copy);
                }
                result.add(new KeyAmount(key, entry.amount()));
            }
            components.put(inventory, codec.encodeStart(ops, result).getOrThrow());
        }
        for (String key : components.getAllKeys())
            if (!key.equals(inventory)) graph.transform(components.get(key), depth + 2);
    }

    private FluidBeyondStore() {}
}
