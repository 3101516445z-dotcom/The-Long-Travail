package com.thelongtravail.loot;

import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class ChestAdditionsTest {
    private static ResourceLocation id(String value) {
        return ResourceLocation.tryParse(value);
    }

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static JsonObject material(String path, int poolCount, int index) throws IOException {
        String resource = "/data/the_long_travail/loot_tables/additions/minecraft/" + path + ".json";
        try (var stream = ChestAdditionsTest.class.getResourceAsStream(resource)) {
            check(stream != null, resource);
            var pools = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8))
                    .getAsJsonObject().getAsJsonArray("pools");
            check(pools.size() == poolCount, path);
            var pool = pools.get(index).getAsJsonObject();
            check(pool.get("rolls").getAsInt() == 1 && pool.get("bonus_rolls").getAsInt() == 0, path);
            return pool;
        }
    }

    private static void chance(String chest, int pools, int index, double probability, String item, int max)
            throws IOException {
        var pool = material("chests/" + chest, pools, index);
        var entries = pool.getAsJsonArray("entries");
        check(!pool.has("conditions") && entries.size() == 2, chest);
        int points = entries.get(0).getAsJsonObject().get("weight").getAsInt();
        var empty = entries.get(1).getAsJsonObject();
        check(points / 10000.0 == probability && empty.get("weight").getAsInt() == 10000 - points
                && empty.get("type").getAsString().equals("minecraft:empty"), chest);
        checkItem(entries.get(0).getAsJsonObject(), item, max);
    }

    private static void checkItem(JsonObject entry, String item, int max) {
        check(entry.get("name").getAsString().equals(item), item);
        if (max == 1) {
            check(!entry.has("functions"), item);
            return;
        }
        var count = entry.getAsJsonArray("functions").get(0).getAsJsonObject().getAsJsonObject("count");
        check(count.get("min").getAsInt() == 1 && count.get("max").getAsInt() == max, item);
    }

    private static void materials() throws IOException {
        chance("pillager_outpost", 1, 0, 0.12, "minecraft:trident", 1);
        chance("woodland_mansion", 3, 1, 0.18, "minecraft:trident", 1);
        chance("desert_pyramid", 2, 1, 0.15, "minecraft:nautilus_shell", 2);
        chance("abandoned_mineshaft", 3, 1, 0.12, "minecraft:sponge", 2);
        String world = "the_long_travail:from_the_new_world";
        chance("jungle_temple", 2, 1, 0.25, world, 3);
        chance("woodland_mansion", 3, 2, 0.15, world, 3);
        chance("ancient_city", 2, 1, 0.10, world, 2);
        chance("stronghold_library", 3, 2, 0.20, world, 2);
        chance("abandoned_mineshaft", 3, 2, 0.05, world, 1);
        chance("shipwreck_supply", 2, 1, 0.08, world, 2);
        var fisher = material("chests/village/village_fisher", 2, 1).getAsJsonArray("entries");
        checkItem(fisher.get(0).getAsJsonObject(), "minecraft:nautilus_shell", 2);
        checkItem(fisher.get(1).getAsJsonObject(), "minecraft:sponge", 1);
        check(fisher.size() == 3 && fisher.get(0).getAsJsonObject().get("weight").getAsInt() == 3000
                && fisher.get(1).getAsJsonObject().get("weight").getAsInt() == 2250
                && fisher.get(2).getAsJsonObject().get("weight").getAsInt() == 4750
                && fisher.get(2).getAsJsonObject().get("type").getAsString().equals("minecraft:empty"),
                "exclusive fisherman draw");
        var amethyst = material("blocks/budding_amethyst", 1, 0);
        var condition = amethyst.getAsJsonArray("conditions").get(0).getAsJsonObject();
        check(condition.get("entity").getAsString().equals("this")
                && condition.getAsJsonObject("predicate").get("type").getAsString().equals("minecraft:player"),
                "player-only amethyst");
        essence(amethyst, "deep_valley_essence", 9950);
        essence(material("chests/stronghold_library", 3, 1), "boundless_essence", 9900);
    }

    private static void essence(JsonObject pool, String item, int emptyWeight) {
        var entries = pool.getAsJsonArray("entries");
        checkItem(entries.get(0).getAsJsonObject(), "the_long_travail:" + item, 1);
        check(entries.size() == 2 && entries.get(0).getAsJsonObject().get("weight").getAsInt() == 10000 - emptyWeight
                && entries.get(1).getAsJsonObject().get("type").getAsString().equals("minecraft:empty")
                && entries.get(1).getAsJsonObject().get("weight").getAsInt() == emptyWeight, item);
    }

    private static void blocks() {
        var target = id("demo:blocks/rock");
        var source = id("the_long_travail:additions/demo/blocks/rock");
        var base = JsonParser.parseString("""
                {"type":"minecraft:block","random_sequence":"demo:rock"}
                """);
        var addition = JsonParser.parseString("""
                {"type":"minecraft:block","pools":[{"rolls":1,"entries":[]}]}
                """);
        Map<ResourceLocation, JsonElement> tables = new HashMap<>();
        tables.put(target, base.deepCopy());
        tables.put(source, addition);
        for (int i = 0; i < 2; i++) LootAdditions.apply(tables, item -> false);
        var result = tables.get(target).getAsJsonObject();
        check(result.getAsJsonArray("pools").size() == 1 && result.has("random_sequence"), "block");
        tables.put(target, base.deepCopy());
        addition.getAsJsonObject().addProperty("type", "minecraft:chest");
        LootAdditions.apply(tables, item -> false);
        check(tables.get(target).equals(base), "do not inject chest rewards into blocks");
    }

    public static void main(String[] args) throws IOException {
        materials();
        blocks();
        var target = id("demo:chests/sub/room");
        var source = id("the_long_travail:additions/demo/chests/sub/room");
        var original = JsonParser.parseString("""
                {"type":"minecraft:chest","pools":[{"name":"demo:original","rolls":1,"entries":[]}]}
                """);
        var addition = JsonParser.parseString("""
                {"pools":[{"rolls":1,"entries":[
                  {"type":"minecraft:item","name":"the_long_travail:azrael","weight":3},
                  {"type":"minecraft:item","name":"minecraft:apple","weight":1}
                ]}]}
                """);
        Map<ResourceLocation, JsonElement> tables = new HashMap<>();
        tables.put(target, original.deepCopy());
        tables.put(source, addition.deepCopy());
        tables.put(id("the_long_travail:additions/absent/chests/room"), addition.deepCopy());
        tables.put(id("demo:archaeology/sand"), JsonParser.parseString(
                "{\"type\":\"minecraft:archaeology\",\"pools\":[]}"));
        tables.put(id("the_long_travail:additions/demo/archaeology/sand"), addition.deepCopy());
        for (int i = 0; i < 2; i++)
            LootAdditions.apply(tables, item -> item.equals(id("the_long_travail:azrael")));
        var pools = tables.get(target).getAsJsonObject().getAsJsonArray("pools");
        check(pools.size() == 2, "exactly one extra pool");
        check(pools.get(0).equals(original.getAsJsonObject().getAsJsonArray("pools").get(0)),
                "original pool untouched");
        var ref = pools.get(1).getAsJsonObject().getAsJsonArray("entries").get(0).getAsJsonObject();
        check(ref.get("name").getAsString().equals(source.toString()), "nested table reference");
        var entries = tables.get(source).getAsJsonObject().getAsJsonArray("pools")
                .get(0).getAsJsonObject().getAsJsonArray("entries");
        check(entries.get(0).getAsJsonObject().get("type").getAsString().equals("minecraft:empty")
                && entries.get(0).getAsJsonObject().get("weight").getAsInt() == 3, "disabled weight");
        check(entries.get(1).getAsJsonObject().get("name").getAsString().equals("minecraft:apple"),
                "other candidates retained");
        check(tables.size() == 5, "absent namespace");
        check(tables.get(id("demo:archaeology/sand")).getAsJsonObject()
                .getAsJsonArray("pools").size() == 0, "single roll untouched");
        tables.put(target, original.deepCopy());
        tables.put(source, JsonParser.parseString("{\"pools\":[]}"));
        LootAdditions.apply(tables, item -> false);
        check(original.equals(tables.get(target)), "empty override after reload");
        System.out.println("CHEST_ADDITIONS_PASS");
    }
}
