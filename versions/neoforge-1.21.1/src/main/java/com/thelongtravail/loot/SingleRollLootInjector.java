package com.thelongtravail.loot;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.thelongtravail.config.ItemAcquisitionConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.function.Predicate;

// 在数据包已选定的单抽表中追加一个子表候选。所有校验通过后才改动目标。
public final class SingleRollLootInjector {
    private static final String PREFIX = "single_roll/";
    private static final int SCALE = 1_000_000;

    public static void apply(Map<ResourceLocation, JsonElement> tables) {
        apply(tables, ItemAcquisitionConfig::disabled, BuiltInRegistries.ITEM::containsKey);
    }

    static void apply(Map<ResourceLocation, JsonElement> tables,
            Predicate<ResourceLocation> disabled, Predicate<ResourceLocation> registered) {
        for (var file : tables.entrySet()) {
            var id = file.getKey();
            if (!isRule(id)) continue;
            try {
                var target = targetOf(id);
                var original = tables.get(target);
                if (original == null) {
                    file.setValue(emptyTable());
                    continue;
                }
                var rule = file.getValue().getAsJsonObject();
                if (array(rule, "pools").size() == 0) continue;
                var table = original.getAsJsonObject();
                if (alreadyLinked(table, id)) continue;
                if (!link(table, id, rule, disabled, registered)) file.setValue(emptyTable());
            } catch (IllegalArgumentException | ArithmeticException | IllegalStateException
                    | UnsupportedOperationException ex) {
                file.setValue(emptyTable());
                LogUtils.getLogger().warn("跳过单次抽取规则 {}，保留目标表：{}", id, ex.getMessage());
            }
        }
    }

    private static boolean isRule(ResourceLocation id) {
        return id.getNamespace().equals("the_long_travail") && id.getPath().startsWith(PREFIX);
    }

    private static ResourceLocation targetOf(ResourceLocation id) {
        String path = id.getPath().substring(PREFIX.length());
        int slash = path.indexOf('/');
        require(slash > 0 && slash < path.length() - 1, "缺少命名空间或表路径");
        var target = ResourceLocation.tryParse(path.substring(0, slash) + ":" + path.substring(slash + 1));
        require(target != null && !isRule(target), "无效目标或循环引用");
        return target;
    }

    private static JsonObject emptyTable() {
        var table = new JsonObject();
        table.add("pools", new JsonArray());
        return table;
    }

    private static boolean alreadyLinked(JsonObject table, ResourceLocation id) {
        for (var pool : array(table, "pools")) {
            for (var value : array(pool.getAsJsonObject(), "entries")) {
                var entry = value.getAsJsonObject();
                if ("minecraft:loot_table".equals(text(entry, "type"))
                        && id.toString().equals(text(entry, "value"))) return true;
            }
        }
        return false;
    }

    private static boolean link(JsonObject table, ResourceLocation id, JsonObject rule,
            Predicate<ResourceLocation> disabled, Predicate<ResourceLocation> registered) {
        JsonObject pool = singlePool(table);
        JsonObject child = singlePool(rule);
        require(array(pool, "conditions").isEmpty(), "目标池带条件");
        require(array(rule, "forge:conditions").isEmpty()
                && array(rule, "neoforge:conditions").isEmpty(), "子表含加载条件");
        int millionths = chanceMillionths(child);

        var entries = array(pool, "entries");
        int originalWeight = 0;
        for (var value : entries) {
            var entry = value.getAsJsonObject();
            String type = text(entry, "type");
            require(type.equals("minecraft:item") || type.equals("minecraft:empty"),
                    "目标含嵌套表或非固定候选");
            originalWeight = Math.addExact(originalWeight, weight(entry));
        }
        require(originalWeight > 0, "目标池为空");

        JsonArray active = new JsonArray();
        int total = 0, enabled = 0;
        for (var value : array(child, "entries")) {
            var entry = value.getAsJsonObject();
            int weight = weight(entry);
            total = Math.addExact(total, weight);
            require(array(entry, "functions").isEmpty(), "子表候选不能带函数");
            // 空项只计入分母，份额留给原表，不能在子表中抽出空结果。
            String type = text(entry, "type");
            if ("minecraft:empty".equals(type)) continue;
            require("minecraft:item".equals(type), "子表只接受直接物品和空项");
            var item = ResourceLocation.tryParse(text(entry, "name"));
            require(item != null && !item.toString().equals("minecraft:air"), "无效物品");
            if (disabled.test(item)) continue;
            require(registered.test(item), "物品未注册 " + item);
            active.add(entry);
            enabled += weight;
        }
        if (enabled == 0 || millionths == 0) return false;

        // 关闭的份额归还原池。令子表概率为 n/d，则引用权重与原候选放大倍数之比为 W*n : (d-n)。
        var n = BigInteger.valueOf((long) millionths * enabled);
        var d = BigInteger.valueOf((long) SCALE * total);
        var reference = n.multiply(BigInteger.valueOf(originalWeight));
        var remaining = d.subtract(n);
        var gcd = reference.gcd(remaining);
        int factor = remaining.divide(gcd).intValueExact();
        int added = reference.divide(gcd).intValueExact();
        Math.addExact(Math.multiplyExact(originalWeight, factor), added);

        var ref = new JsonObject();
        ref.addProperty("type", "minecraft:loot_table");
        ref.addProperty("value", id.toString());
        ref.addProperty("weight", added);
        child.remove("conditions"); // 总概率已计入父池权重，不再二次判定。
        child.add("entries", active);
        if (factor == 0) {
            // 子表占满全部份额时，不向原表写入零权重条目。
            entries = new JsonArray();
            pool.add("entries", entries);
        } else if (factor != 1) {
            for (var value : entries) {
                var entry = value.getAsJsonObject();
                entry.addProperty("weight", weight(entry) * factor);
            }
        }
        entries.add(ref);
        return true;
    }

    // 新表直接按权重分配，兼容已有数据包的整池概率条件。
    private static int chanceMillionths(JsonObject child) {
        var conditions = array(child, "conditions");
        if (conditions.isEmpty()) return SCALE;
        require(conditions.size() == 1, "子表需要一个 random_chance");
        var condition = conditions.get(0).getAsJsonObject();
        require("minecraft:random_chance".equals(text(condition, "condition")), "不支持的概率条件");
        var chance = number(condition, "chance", -1);
        require(chance.signum() >= 0 && chance.compareTo(BigDecimal.ONE) <= 0, "概率超出范围");
        return chance.movePointRight(6).intValueExact();
    }

    private static JsonObject singlePool(JsonObject table) {
        var pools = array(table, "pools");
        require(pools.size() == 1 && array(table, "functions").isEmpty(), "需要单池且无表级函数");
        var pool = pools.get(0).getAsJsonObject();
        require(number(pool, "rolls", -1).intValueExact() == 1
                && number(pool, "bonus_rolls", 0).signum() == 0
                && array(pool, "functions").isEmpty(), "需要固定单抽且无池级函数");
        return pool;
    }

    private static int weight(JsonObject entry) {
        int weight = number(entry, "weight", 1).intValueExact();
        require(weight > 0 && number(entry, "quality", 0).signum() == 0
                && array(entry, "conditions").isEmpty(), "候选权重必须固定且为正");
        return weight;
    }

    private static BigDecimal number(JsonObject object, String key, int fallback) {
        if (!object.has(key)) return BigDecimal.valueOf(fallback);
        var value = object.get(key);
        require(value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber(), "需要固定数值 " + key);
        return value.getAsBigDecimal();
    }

    private static JsonArray array(JsonObject object, String key) {
        if (!object.has(key)) return new JsonArray();
        return object.get(key).getAsJsonArray();
    }

    private static String text(JsonObject object, String key) {
        var value = object.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : "";
    }

    private static void require(boolean valid, String message) {
        if (!valid) throw new IllegalArgumentException(message);
    }

    private SingleRollLootInjector() {}
}
