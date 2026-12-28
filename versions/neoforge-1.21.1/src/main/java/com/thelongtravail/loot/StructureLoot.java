package com.thelongtravail.loot;

import com.mojang.serialization.JsonOps;
import com.thelongtravail.TheLongTravail;
import com.thelongtravail.config.ItemAcquisitionConfig;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;

// 可选标签允许物品未注册。关闭内置获取时保留空项权重，避免提高其他奖励的概率。
@net.neoforged.fml.common.EventBusSubscriber(modid = TheLongTravail.MODID)
public final class StructureLoot {
    @net.neoforged.bus.api.SubscribeEvent
    public static void load(net.neoforged.neoforge.event.LootTableLoadEvent event) {
        applySwitches(event.getTable(), event.getRegistries());
    }

    private static final String PREFIX = "the_long_travail:acquisition/";

    static void applySwitches(LootTable table, HolderLookup.Provider registries) {
        var id = table.getLootTableId();
        if (id == null || !TheLongTravail.MODID.equals(id.getNamespace())) return;

        String poolName = switch (id.getPath()) {
            case "chests/tidal_offerings" -> "the_long_travail:tidal_offerings/relics";
            case "archaeology/mirage_dojo" -> "the_long_travail:mirage_dojo/relics";
            default -> null;
        };
        if (poolName == null) return;
        var pool = table.getPool(poolName);
        if (pool == null) return;

        var ops = registries.createSerializationContext(JsonOps.INSTANCE);
        var encoded = LootPool.CODEC.encodeStart(ops, pool).result();
        if (encoded.isEmpty()) return;

        var entries = encoded.get().getAsJsonObject().getAsJsonArray("entries");
        boolean changed = false;
        for (var element : entries) {
            var entry = element.getAsJsonObject();
            if (!"minecraft:tag".equals(entry.get("type").getAsString())) continue;
            String tag = entry.get("name").getAsString();
            if (tag.startsWith(PREFIX)
                    && !ItemAcquisitionConfig.enabled(tag.substring(PREFIX.length()))) {
                entry.addProperty("type", "minecraft:empty");
                entry.remove("name");
                entry.remove("expand");
                changed = true;
            }
        }

        if (changed) {
            var replacement = LootPool.CODEC.parse(ops, encoded.get()).getOrThrow();
            table.removePool(poolName);
            table.addPool(replacement);
        }
    }

    private StructureLoot() {}
}
