package com.thelongtravail.registry;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.thelongtravail.config.ItemAcquisitionConfig;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

// 配方解析前仅替换仍匹配原材料的槽位，保留数据包自定义的材料。
public final class RecipeFallbacks {
    public static void apply(Map<ResourceLocation, JsonElement> recipes) {
        var flower = recipe(recipes, "everlasting_flower", "minecraft:crafting_shaped");
        replace(flower, "C", "spring_corner", "minecraft:flowering_azalea");
        var canopy = recipe(recipes, "treasure_beneath_the_canopy", "minecraft:crafting_shaped");
        replace(canopy, "V", "underground_velvet", "minecraft:sculk");
        var tremor = recipe(recipes, "high_frequency_tremor", "the_long_travail:nbt_inheriting_shaped");
        replace(tremor, "A", "azrael", "minecraft:recovery_compass");
        replace(tremor, "B", "immortal_bud", "the_long_travail:flourishing_stone");
    }

    private static JsonObject recipe(
            Map<ResourceLocation, JsonElement> recipes, String output, String type) {
        String id = "the_long_travail:" + output;
        var json = recipes.get(ResourceLocation.tryParse(id));
        if (!(json instanceof JsonObject recipe) || !type.equals(text(recipe, "type"))
                || !(recipe.get("result") instanceof JsonObject result)
                || !id.equals(text(result, "id"))) return null;
        return recipe;
    }

    private static void replace(JsonObject recipe, String slot, String item, String fallback) {
        if (recipe == null || ItemAcquisitionConfig.enabled(item)
                || !(recipe.get("key") instanceof JsonObject key)
                || !(key.get(slot) instanceof JsonObject ingredient)
                || ingredient.size() != 1) return;
        String source = "the_long_travail:" + item;
        if (!source.equals(text(ingredient, "item"))) return;
        ingredient.addProperty("item", fallback);
        if (recipe.get("neoforge:conditions") instanceof com.google.gson.JsonArray conditions) {
            conditions.asList().removeIf(value -> value instanceof JsonObject condition
                    && "neoforge:item_exists".equals(text(condition, "type"))
                    && source.equals(text(condition, "item")));
        }
    }

    private static String text(JsonObject object, String key) {
        var value = object.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : "";
    }

    private RecipeFallbacks() {}
}
