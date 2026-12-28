package com.thelongtravail.loot;

import com.thelongtravail.TheLongTravail;
import com.thelongtravail.config.ItemAcquisitionConfig;
import com.thelongtravail.mixin.execution.ExecutionLootPoolAccessor;
import com.thelongtravail.mixin.loot.LootSingletonAccess;

import net.minecraft.world.level.storage.loot.Deserializers;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.TagEntry;

// 可选标签允许物品未注册。关闭内置获取时保留空项权重，避免提高其他奖励的概率。
public final class StructureLoot {
    private static final String PREFIX = "the_long_travail:acquisition/";

    public static void applySwitches(LootTable table) {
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

        var entries = ((ExecutionLootPoolAccessor) pool).travail$entries();
        var gson = Deserializers.createLootTableSerializer().create();
        for (int i = 0; i < entries.length; i++) {
            if (!(entries[i] instanceof TagEntry)) continue;
            var json = gson.toJsonTree(entries[i], LootPoolEntryContainer.class)
                    .getAsJsonObject();
            String tag = json.get("name").getAsString();
            if (tag.startsWith(PREFIX)
                    && !ItemAcquisitionConfig.enabled(tag.substring(PREFIX.length()))) {
                int weight = ((LootSingletonAccess) entries[i]).travail$weight();
                entries[i] = EmptyLootItem.emptyItem().setWeight(weight).build();
            }
        }
    }

    private StructureLoot() {}
}
