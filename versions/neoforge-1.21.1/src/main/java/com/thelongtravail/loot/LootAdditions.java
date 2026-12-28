package com.thelongtravail.loot;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.thelongtravail.config.ItemAcquisitionConfig;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

// 在数据包已选定的 JSON 上追加引用，不缓存资源或替换目标表的原有池。
public final class LootAdditions {
    private static final String PREFIX = "additions/";
    private static final List<String> CHILDREN = List.of("pools", "entries", "children");
    static final String POOL = "the_long_travail:shared_items";

    public static void apply(Map<ResourceLocation, JsonElement> tables) {
        apply(tables, ItemAcquisitionConfig::disabled);
    }

    static void apply(Map<ResourceLocation, JsonElement> tables, Predicate<ResourceLocation> disabled) {
        tables.forEach((id, json) -> {
            if (!isAddition(id) || !json.isJsonObject()) return;
            JsonObject addition = json.getAsJsonObject();
            filterItems(addition, disabled);
            String path = id.getPath().substring(PREFIX.length());
            int split = path.indexOf('/');
            if (split <= 0 || split == path.length() - 1) return;
            ResourceLocation target = ResourceLocation.tryParse(
                    path.substring(0, split) + ":" + path.substring(split + 1));
            if (target == null || isAddition(target)) return;
            JsonElement original = tables.get(target);
            if (original == null || !original.isJsonObject()) return;
            JsonObject table = original.getAsJsonObject();
            if (!matchesTarget(target, table, addition)) return;
            if (!addition.has("pools") || !addition.get("pools").isJsonArray()
                    || addition.getAsJsonArray("pools").size() == 0) return;
            if (!table.has("pools")) table.add("pools", new JsonArray());
            if (!table.get("pools").isJsonArray()) return;
            JsonArray pools = table.getAsJsonArray("pools");
            for (JsonElement pool : pools) {
                if (pool.isJsonObject() && POOL.equals(text(pool.getAsJsonObject(), "name"))) return;
            }
            JsonObject reference = new JsonObject();
            reference.addProperty("type", "minecraft:loot_table");
            reference.addProperty("value", id.toString());
            JsonArray entries = new JsonArray();
            entries.add(reference);
            JsonObject pool = new JsonObject();
            pool.addProperty("name", POOL);
            pool.addProperty("rolls", 1);
            pool.add("entries", entries);
            pools.add(pool);
        });
    }

    // 未声明类型的旧追加表仍按宝箱处理。方块奖励必须显式声明，避免在错误的上下文中抽取。
    private static boolean matchesTarget(ResourceLocation target, JsonObject table, JsonObject addition) {
        String sourceType = text(addition, "type");
        boolean block = sourceType.equals("minecraft:block") || sourceType.equals("block");
        String type = text(table, "type");
        if (type.isEmpty() || type.equals("minecraft:generic") || type.equals("generic"))
            return target.getPath().startsWith(block ? "blocks/" : "chests/");
        return block
                ? type.equals("minecraft:block") || type.equals("block")
                : type.equals("minecraft:chest") || type.equals("chest");
    }

    private static boolean isAddition(ResourceLocation id) {
        return id.getNamespace().equals("the_long_travail") && id.getPath().startsWith(PREFIX);
    }

    private static String text(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : "";
    }

    // 注册关闭时物品 ID 不能参与反序列化。保留空项和权重，避免其他候选被动增产。
    private static void filterItems(JsonObject object, Predicate<ResourceLocation> disabled) {
        String type = text(object, "type");
        if (type.equals("minecraft:item") || type.equals("item")) {
            ResourceLocation item = ResourceLocation.tryParse(text(object, "name"));
            if (item != null && disabled.test(item)) {
                object.addProperty("type", "minecraft:empty");
                object.remove("name");
            }
        }
        for (String key : CHILDREN) {
            if (!object.has(key) || !object.get(key).isJsonArray()) continue;
            for (JsonElement child : object.getAsJsonArray(key)) {
                if (child.isJsonObject()) filterItems(child.getAsJsonObject(), disabled);
            }
        }
    }

    private LootAdditions() {}
}
