package com.thelongtravail.loot;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class SingleRollLootTest {
    private static final ResourceLocation TARGET = id("example:archaeology/site");
    private static final ResourceLocation RULE = id("the_long_travail:single_roll/example/archaeology/site");

    private static ResourceLocation id(String key) {
        return ResourceLocation.tryParse(key);
    }

    private static JsonObject original() {
        return JsonParser.parseString("""
                {"type":"minecraft:archaeology","random_sequence":"example:test",
                 "pools":[{"name":"example:original","rolls":1,"entries":[
                    {"type":"minecraft:item","name":"minecraft:stone","weight":4},
                    {"type":"minecraft:item","name":"example:coin","weight":3,
                     "functions":[{"function":"minecraft:set_count","count":2}]}
                 ]}]}
                """).getAsJsonObject();
    }

    private static JsonObject rule(String path) throws IOException {
        return table("single_roll/minecraft/" + path);
    }

    private static JsonObject table(String path) throws IOException {
        try (var file = SingleRollLootTest.class.getResourceAsStream(
                "/data/the_long_travail/loot_tables/" + path + ".json")) {
            if (file == null) throw new AssertionError(path);
            return JsonParser.parseReader(new InputStreamReader(file, StandardCharsets.UTF_8))
                    .getAsJsonObject();
        }
    }

    private static JsonObject pool(JsonObject table) {
        return table.getAsJsonArray("pools").get(0).getAsJsonObject();
    }

    private static JsonArray entries(JsonObject table) {
        return pool(table).getAsJsonArray("entries");
    }

    private static int weight(JsonArray entries, int index) {
        return entries.get(index).getAsJsonObject().get("weight").getAsInt();
    }

    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }

    private static void verify(String path, Map<String, Integer> perTenThousand, Set<String> closed)
            throws IOException {
        var child = rule(path);
        int total = 0;
        for (var entry : entries(child)) total += entry.getAsJsonObject().get("weight").getAsInt();
        check(total == 10000 && !pool(child).has("conditions"), path + " basis points");
        verify(path, child, perTenThousand, closed);
    }

    private static void verify(String path, JsonObject child, Map<String, Integer> perTenThousand,
                               Set<String> closed) {
        var parent = original();
        Map<ResourceLocation, JsonElement> tables = new HashMap<>();
        tables.put(TARGET, parent);
        tables.put(RULE, child);
        for (int i = 0; i < 2; i++)
            SingleRollLootInjector.apply(tables, item -> closed.contains(item.getPath()), item -> true);
        var candidates = entries(parent);
        check(candidates.size() == 3, path);
        var reference = candidates.get(2).getAsJsonObject();
        check(RULE.toString().equals(reference.get("name").getAsString()), "reference");
        int a = weight(candidates, 0), b = weight(candidates, 1), c = weight(candidates, 2);
        check(a * 3 == b * 4, "relative weights");
        check(!pool(child).has("conditions"), "chance applied once");
        var items = entries(child);
        check(items.size() == perTenThousand.size(), "candidate count");
        int sum = 0;
        for (int i = 0; i < items.size(); i++) sum += weight(items, i);
        for (int i = 0; i < items.size(); i++) {
            String name = id(items.get(i).getAsJsonObject().get("name").getAsString()).getPath();
            check(10000L * c * weight(items, i) == (long) perTenThousand.get(name) * sum * (a+b+c),
                    path + " " + name);
        }
        candidates.remove(2);
        candidates.get(0).getAsJsonObject().addProperty("weight", 4);
        candidates.get(1).getAsJsonObject().addProperty("weight", 3);
        check(parent.equals(original()), "names, sequence and original functions");
    }

    private static void skip(JsonObject parent, JsonObject rule, boolean disabled) {
        var before = parent.deepCopy();
        Map<ResourceLocation, JsonElement> tables = new HashMap<>();
        tables.put(TARGET, parent);
        tables.put(RULE, rule);
        SingleRollLootInjector.apply(tables, item -> disabled, item -> true);
        check(before.equals(tables.get(TARGET)), "unsupported table changed");
    }

    private static void verifyVelvet(String chest, int index, int expected) throws IOException {
        var table = table("additions/minecraft/chests/" + chest);
        var pool = table.getAsJsonArray("pools").get(index).getAsJsonObject();
        var entries = pool.getAsJsonArray("entries");
        int last = entries.size() - 1;
        check("minecraft:empty".equals(entries.get(last).getAsJsonObject().get("type").getAsString()),
                "velvet remainder");
        var allocation = WeightedLootSampler.Allocation.of(
                pool.get("name").getAsString(), entries.size(), weight(entries, last));
        check(allocation != null && allocation.points() == expected, "velvet chance " + chest);
        for (int i = 0; i < last; i++)
            check(allocation.scaledWeight(weight(entries, i)) == 10000L, "velvet unit weight");
    }

    public static void main(String[] args) throws IOException {
        verifyVelvet("abandoned_mineshaft", 0, 1500);
        verifyVelvet("abandoned_mineshaft", 1, 1200);
        verifyVelvet("ancient_city", 0, 1000);
        verify(
                "archaeology/desert_pyramid",
                Map.of("underworld_essence", 1000, "don_quixote", 1500, "sun_chaser", 1500),
                Set.of());
        verify(
                "archaeology/desert_well",
                Map.of("far_reach_essence", 1000, "don_quixote", 1500, "sun_chaser", 1500),
                Set.of());
        verify("archaeology/ocean_ruin_cold", Map.of("perfect_fluid", 1500), Set.of());
        verify("archaeology/ocean_ruin_warm", Map.of("perfect_fluid", 1500), Set.of());
        verify(
                "archaeology/trail_ruins_common",
                Map.of("deep_valley_essence", 1000, "phosphophyllite", 1000),
                Set.of());
        verify(
                "archaeology/trail_ruins_rare",
                Map.of("deep_valley_essence", 1000, "phosphophyllite", 2000),
                Set.of());
        verify("gameplay/cat_morning_gift", Map.of("boundless_essence", 2000), Set.of());
        verify("gameplay/fishing/treasure", Map.of("abyss_essence", 2000), Set.of());
        verify("gameplay/hero_of_the_village/cartographer_gift", Map.of("far_reach_essence", 1500), Set.of());
        verify("gameplay/piglin_bartering", Map.of("underworld_essence", 50), Set.of());
        verify("gameplay/sniffer_digging", Map.of("flourishing_essence", 2000), Set.of());
        String desert = "archaeology/desert_pyramid";
        verify(desert, Map.of("underworld_essence", 1000, "sun_chaser", 1500), Set.of("don_quixote"));
        var edited = rule(desert);
        entries(edited).get(0).getAsJsonObject().addProperty("weight", 1001);
        entries(edited).get(3).getAsJsonObject().addProperty("weight", 5999);
        verify(desert, edited, Map.of("underworld_essence", 1001, "don_quixote", 1500,
                "sun_chaser", 1500), Set.of());

        var legacy = rule(desert);
        entries(legacy).remove(3);
        pool(legacy).add("conditions", JsonParser.parseString(
                """
                [{"condition":"minecraft:random_chance","chance":0.4}]
                """));
        verify(desert, legacy, Map.of("underworld_essence", 1000, "sun_chaser", 1500),
                Set.of("don_quixote"));

        var full = rule(desert);
        entries(full).remove(3);
        var target = original();
        Map<ResourceLocation, JsonElement> tables = new HashMap<>();
        tables.put(TARGET, target);
        tables.put(RULE, full);
        SingleRollLootInjector.apply(tables, item -> false, item -> true);
        check(entries(target).size() == 1 && weight(entries(target), 0) > 0, "full allocation");

        var empty = rule(desert);
        for (int i = 0; i < 3; i++) entries(empty).remove(0);
        skip(original(), empty, false);
        skip(original(), rule(desert), true);
        skip(original(), JsonParser.parseString("{\"pools\":[]}").getAsJsonObject(), false);
        var multi = original();
        multi.getAsJsonArray("pools").add(pool(original()));
        skip(multi, rule(desert), false);
        for (String property : new String[]{"quality", "conditions", "type", "weight"}) {
            var parent = original();
            var entry = entries(parent).get(0).getAsJsonObject();
            switch (property) {
                case "quality" -> entry.addProperty(property, 1);
                case "conditions" -> entry.add(property, JsonParser.parseString("[{}]"));
                case "type" -> entry.addProperty(property, "minecraft:loot_table");
                case "weight" -> entry.addProperty(property, Integer.MAX_VALUE - 4);
            }
            skip(parent, rule(desert), false);
        }
        var cyclic = rule(desert);
        entries(cyclic).get(0).getAsJsonObject().addProperty("type", "minecraft:loot_table");
        skip(original(), cyclic, false);
        System.out.println("SINGLE_ROLL_TEST_PASS tables=11");
    }
}
