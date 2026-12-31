package com.thelongtravail.runtime.pools;

import net.minecraft.core.registries.BuiltInRegistries;
import com.thelongtravail.TheLongTravail;
import com.thelongtravail.common.weighted.WeightedTable;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.exploration.WayguideSearch;
import com.thelongtravail.journey.JourneyQueries;
import com.thelongtravail.journey.RequirementPools;
import com.thelongtravail.runtime.attributes.AltitudePenalty;
import com.thelongtravail.runtime.effects.AutomaticEffectBudget;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectCategory;


import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

public final class RuntimePools {
    public record Snapshot(
            WeightedTable<EffectEntry> valley,
            WeightedTable<RewardEntry> fish,
            Set<net.minecraft.world.entity.EntityType<?>> aquaticEntities,
            WeightedTable<RewardEntry> aquaticRewards,
            WeightedTable<RewardEntry> phantom,
            Map<ResourceLocation, Integer> maxLevels,
            Set<ResourceLocation> levelBonusBlacklist,
            Set<ResourceLocation> cleanseBlacklist) {}

    private static volatile Snapshot snapshot =
            new Snapshot(
                    new WeightedTable<>(List.of(), EffectEntry::weight),
                    new WeightedTable<>(List.of(), RewardEntry::weight),
                    Set.of(),
                    new WeightedTable<>(List.of(), RewardEntry::weight),
                    new WeightedTable<>(List.of(), RewardEntry::weight),
                    Map.of(),
                    Set.of(),
                    Set.of());

    public static Snapshot current() {
        return snapshot;
    }

    public static void reload() {
        AutomaticEffectBudget.diagnoseConfiguration();
        com.thelongtravail.abyss.holiday.HolidayEffects.reload();
        AltitudePenalty.configReloaded();
        RequirementPools.invalidate();
        var far = effects(TravailConfig.FAR_REACH_POSITIVE_EFFECTS.get());
        var valley = effects(TravailConfig.DEEP_VALLEY_POSITIVE_EFFECTS.get());
        Map<ResourceLocation, Integer> levels = new HashMap<>();
        far.forEach(e -> levels.merge(e.id(), e.maxLevel(), Math::max));
        valley.forEach(e -> levels.merge(e.id(), e.maxLevel(), Math::max));
        // 内置上限与随机获取池分离：只登记等级，不增加获取途径。
        for (String name : List.of("physical_purification", "magic_purification"))
            levels.putIfAbsent(
                    ResourceLocation.fromNamespaceAndPath(TheLongTravail.MODID, name),
                    com.thelongtravail.effect.PurificationEffect.DEFAULT_MAX_LEVEL);
        snapshot =
                new Snapshot(
                        new WeightedTable<>(valley, EffectEntry::weight),
                        new WeightedTable<>(
                                rewards(TravailConfig.FISH_SPECIAL_ITEMS.get()),
                                RewardEntry::weight),
                        aquaticEntities(),
                        new WeightedTable<>(
                                rewards(TravailConfig.AQUATIC_REWARDS.get()), RewardEntry::weight),
                        new WeightedTable<>(
                                rewards(TravailConfig.PHANTOM_DROPS.get()), RewardEntry::weight),
                        Map.copyOf(levels),
                        effectBlacklist(
                                TravailConfig.FAR_WITNESS_LEVEL_BLACKLIST.get(), "level bonus"),
                        effectBlacklist(
                                TravailConfig.FAR_WITNESS_CLEANSE_BLACKLIST.get(), "cleanse"));
        JourneyQueries.clear();
        WayguideSearch.clear();
    }

    private static Set<net.minecraft.world.entity.EntityType<?>> aquaticEntities() {
        Set<net.minecraft.world.entity.EntityType<?>> result = new java.util.LinkedHashSet<>();
        for (String value : TravailConfig.AQUATIC_ENTITIES.get()) {
            var id = ResourceLocation.tryParse(value);
            if (id != null
                    && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(id))
                result.add(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(id));
            else TheLongTravail.LOGGER.warn("Ignoring unavailable aquatic entity type: {}", value);
        }
        return java.util.Collections.unmodifiableSet(result);
    }

    private static Set<ResourceLocation> effectBlacklist(
            List<? extends String> entries, String purpose) {
        Set<ResourceLocation> result = new HashSet<>();
        for (String value : entries) {
            String text = value.trim();
            ResourceLocation id = text.contains(":") ? ResourceLocation.tryParse(text) : null;
            if (id == null) {
                TheLongTravail.LOGGER.warn(
                        "Ignoring invalid Far Reach {} blacklist ID: {}", purpose, value);
                continue;
            }
            result.add(id);
            if (!BuiltInRegistries.MOB_EFFECT.containsKey(id)) {
                TheLongTravail.LOGGER.warn(
                        "Far Reach {} blacklist effect is not installed: {}", purpose, id);
            }
        }
        return Set.copyOf(result);
    }

    private static List<EffectEntry> effects(List<? extends String> source) {
        return parse(
                source,
                text -> {
                    EffectEntry entry = EffectEntry.parse(text);
                    if (entry != null && Integer.parseInt(text.split("\\|")[1].trim()) > 256)
                        TheLongTravail.LOGGER.warn("Capping effect level at 256: {}", text);
                    return entry;
                },
                e ->
                        BuiltInRegistries.MOB_EFFECT.containsKey(e.id())
                                && BuiltInRegistries.MOB_EFFECT.get(e.id()).getCategory()
                                        == MobEffectCategory.BENEFICIAL,
                EffectEntry::id);
    }

    private static List<RewardEntry> rewards(List<? extends String> source) {
        return parse(
                source,
                RewardEntry::parse,
                e -> BuiltInRegistries.ITEM.containsKey(e.id()),
                RewardEntry::id);
    }

    private static <T> List<T> parse(
            List<? extends String> source,
            Function<String, T> parser,
            Predicate<T> valid,
            Function<T, ResourceLocation> id) {
        Map<ResourceLocation, T> entries = new LinkedHashMap<>();
        for (String text : source) {
            T entry = parser.apply(text);
            if (entry == null || !valid.test(entry)) {
                TheLongTravail.LOGGER.warn(
                        "Ignoring invalid/unavailable random pool entry: {}", text);
            } else if (entries.putIfAbsent(id.apply(entry), entry) != null) {
                TheLongTravail.LOGGER.warn("Ignoring duplicate random pool target: {}", text);
            }
        }
        return List.copyOf(entries.values());
    }

    private RuntimePools() {}
}
