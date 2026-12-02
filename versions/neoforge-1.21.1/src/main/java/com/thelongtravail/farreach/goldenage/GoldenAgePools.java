package com.thelongtravail.farreach.goldenage;

import net.minecraft.core.registries.BuiltInRegistries;
import com.thelongtravail.config.FarReachItemsConfig;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;

import java.util.*;

@net.neoforged.fml.common.EventBusSubscriber(modid = "the_long_travail")
public final class GoldenAgePools {
    private record Pool<T>(List<String> blocked, List<T> entries) {}

    private static final boolean DEFAULT_FOOD_LOOKUP = defaultFoodLookup();

    private static boolean defaultFoodLookup() {
        try {
            // 其他模组若重写基础查询，仍须使用包含完整物品堆叠的查询路径。
            return Item.class
                                    .getMethod(
                                            "getFoodProperties",
                                            ItemStack.class,
                                            LivingEntity.class)
                                    .getDeclaringClass()
                            == net.neoforged.neoforge.common.extensions.IItemExtension.class
                    && ItemStack.class
                                    .getMethod("getFoodProperties", LivingEntity.class)
                                    .getDeclaringClass()
                            == net.neoforged.neoforge.common.extensions.IItemStackExtension.class;
        } catch (ReflectiveOperationException | SecurityException ignored) {
            return false;
        }
    }

    private static volatile Pool<Item> foodCandidates;
    private static volatile Pool<Holder.Reference<Enchantment>> enchantmentCandidates;

    public static void clear() {
        foodCandidates = null;
        enchantmentCandidates = null;
    }

    @net.neoforged.bus.api.SubscribeEvent
    public static void tagsUpdated(net.neoforged.neoforge.event.TagsUpdatedEvent event) {
        clear();
    }

    @net.neoforged.bus.api.SubscribeEvent
    public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
        clear();
    }

    public static List<Holder.Reference<Enchantment>> enchantments(ServerPlayer player) {
        var configured = FarReachItemsConfig.ENCHANTMENT_BLACKLIST.get();
        var cached = enchantmentCandidates;
        if (cached != null && cached.blocked.equals(configured)) return cached.entries;
        List<String> snapshot = List.copyOf(configured);
        Set<String> blocked = new HashSet<>(snapshot);
        var entries =
                player.registryAccess().registryOrThrow(Registries.ENCHANTMENT).holders()
                        .filter(holder -> !blocked.contains(holder.key().location().toString()))
                        .toList();
        enchantmentCandidates = new Pool<>(snapshot, entries);
        return entries;
    }

    public static boolean nutritious(FoodProperties food) {
        if (food == null
                || !(food.nutrition() >= FarReachItemsConfig.get("golden_age.minNutrition"))
                || !(food.saturation()
                        >= FarReachItemsConfig.get("golden_age.minSaturation"))) return false;
        if (FarReachItemsConfig.ALLOW_HARMFUL.get()) return true;
        for (var effect : food.effects())
            if (effect.effect() != null
                    && effect.effect().getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
                return false;
        return true;
    }

    public static List<ItemStack> foods(ServerPlayer player) {
        long started = com.thelongtravail.diagnostics.RuntimeDiagnostics.start();
        try {
            return collectFoods(player);
        } finally {
            com.thelongtravail.diagnostics.RuntimeDiagnostics.end(
                    com.thelongtravail.diagnostics.RuntimeDiagnostics.Metric.FOOD_POOL_NS, started);
        }
    }

    private static List<ItemStack> collectFoods(ServerPlayer player) {
        List<ItemStack> result = new ArrayList<>();
        for (Item item : foodCandidates()) {
            try {
                // 自定义食物查询保留玩家上下文；异常只排除当前物品。
                if (DEFAULT_FOOD_LOOKUP
                        && (item.getClass() == Item.class || item.getClass() == BlockItem.class)
                        && !item.components().has(net.minecraft.core.component.DataComponents.FOOD)) continue;
                ItemStack stack = item.getDefaultInstance();
                if (!stack.isEmpty() && nutritious(stack.getFoodProperties(player))) {
                    stack.setCount(1);
                    result.add(stack);
                }
            } catch (RuntimeException failure) {
                com.thelongtravail.common.RuntimeFailures.report(
                        "golden age food " + BuiltInRegistries.ITEM.getKey(item), failure);
            }
        }
        return result;
    }

    private static List<Item> foodCandidates() {
        var configured = FarReachItemsConfig.FOOD_BLACKLIST.get();
        var cached = foodCandidates;
        if (cached != null && cached.blocked.equals(configured)) return cached.entries;
        List<String> snapshot = List.copyOf(configured);
        Set<String> blocked = new HashSet<>(snapshot);
        List<Item> entries = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM.stream().toList())
            if (!blocked.contains(
                    Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)).toString()))
                entries.add(item);
        cached = new Pool<>(snapshot, List.copyOf(entries));
        foodCandidates = cached;
        return cached.entries;
    }

    private GoldenAgePools() {}
}
