package com.thelongtravail.network;

import com.thelongtravail.config.EffectConfig;
import com.thelongtravail.config.BoundlessItemsConfig;
import com.thelongtravail.config.ItemAcquisitionConfig;
import com.thelongtravail.TravailAspect;
import com.thelongtravail.common.weighted.WeightedEntry;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.config.HolidayConfig;
import com.thelongtravail.config.WuchangConfig;

import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TooltipConfigSync {
    private static volatile Map<String, Double> clientValues = Map.of();
    private static volatile Map<String, List<String>> clientPools = Map.of();
    private static final Map<String, Map<ResourceLocation, String>> displayNames =
            new java.util.HashMap<>();
    private static long revision;

    public static long revision() {
        return revision;
    }

    public static void reset() {
        clientValues = Map.of();
        clientPools = Map.of();
        displayNames.clear();
        revision++;
    }

    public static double decimal(String key, double fallback) {
        return clientValues.getOrDefault(key, fallback);
    }

    public static List<? extends String> pool(String key, List<? extends String> fallback) {
        return clientPools.containsKey(key) ? clientPools.get(key) : fallback;
    }

    public static boolean acquisitionEnabled(String id) {
        return decimal("acquisition." + id, ItemAcquisitionConfig.enabled(id) ? 1 : 0) != 0;
    }

    public static int essenceUseLimit() {
        return integer("requirements.essenceUseLimit", TravailConfig.ESSENCE_USE_LIMIT.get());
    }

    public static int integer(String key, int fallback) {
        return clientValues.containsKey(key) ? clientValues.get(key).intValue() : fallback;
    }

    static void accept(Map<String, Double> values, Map<String, List<String>> pools) {
        clientValues = Map.copyOf(values);
        clientPools = Map.copyOf(pools);
        displayNames.clear();
        revision++;
    }

    public static String requirementDisplayName(
            TravailAspect aspect, boolean structures, ResourceLocation id) {
        String key = aspect.id() + "." + (structures ? "structures" : "biomes");
        String configuredName =
                displayNames
                        .computeIfAbsent(
                                key,
                                unused -> {
                                    List<? extends String> configured =
                                            clientPools.containsKey(key)
                                                    ? clientPools.get(key)
                                                    : (structures
                                                                    ? TravailConfig.STRUCTURE_POOLS
                                                                    : TravailConfig.BIOME_POOLS)
                                                            .get(aspect)
                                                            .get();
                                    Map<ResourceLocation, String> names = new LinkedHashMap<>();
                                    for (String value : configured) {
                                        WeightedEntry entry = WeightedEntry.parse(value);
                                        if (entry != null && !entry.displayName().isBlank())
                                            names.putIfAbsent(entry.id(), entry.displayName());
                                    }
                                    return Map.copyOf(names);
                                })
                        .getOrDefault(id, id.toString());
        // 缓存原始配置名，翻译在读取时进行，避免切换语言后残留旧文本。
        return com.thelongtravail.journey.RequirementNames.resolve(structures, id, configuredName);
    }

    public static boolean delayEnabled() {
        return integer("boundlessItem.delay.enabled", BoundlessItemsConfig.TIME_ACCELERATION.get() ? 1 : 0) != 0;
    }

    public static boolean receivedMaliceRequiresHealthLoss() {
        return decimal(
                        "receivedMalice.requiresHealthLoss",
                        TravailConfig.RECEIVED_TRIGGER.get()
                                        == TravailConfig.ReceivedTrigger.HEALTH_LOSS
                                ? 1
                                : 0)
                != 0;
    }

    static Map<String, Double> serverValues() {
        Map<String, Double> values = new LinkedHashMap<>();
        com.thelongtravail.config.Ability.appendSettings(values);
        EffectConfig.appendSettings(values);
        values.put(
                "receivedMalice.requiresHealthLoss",
                TravailConfig.RECEIVED_TRIGGER.get() == TravailConfig.ReceivedTrigger.HEALTH_LOSS
                        ? 1.0
                        : 0.0);
        values.put(
                "deepValleyItem.phosphophyllite.healRequiresHealthLoss",
                com.thelongtravail.config.DeepValleyItemsConfig.PHOSPHOPHYLLITE_HEAL_TRIGGER.get()
                                == TravailConfig.ReceivedTrigger.HEALTH_LOSS
                        ? 1.0
                        : 0.0);
        com.thelongtravail.config.ThemeItemConfig.VALUES.forEach(
                (k, v) -> values.put("themeItem." + k, v.get().doubleValue()));
        com.thelongtravail.config.SunBladeConfig.VALUES.forEach(
                (k, v) -> values.put("sunBlade." + k, v.get()));
        values.put(
                "underworldRelic.banner.capacity",
                (double) com.thelongtravail.config.UnderworldItemsConfig.SOUL_CAPACITY.get());
        values.put("wuchang.collection", WuchangConfig.COLLECTION.get() ? 1D : 0D);
        put(values, "wuchang.damage", WuchangConfig.DAMAGE.get());
        put(values, "wuchang.chance", WuchangConfig.CHANCE.get());
        put(values, "wuchang.perLevel", WuchangConfig.PER_LEVEL.get());
        put(values, "wuchang.cap", WuchangConfig.CAP.get());
        put(values, "wuchang.seconds", WuchangConfig.SECONDS.get());
        put(values, "wuchang.nugget", WuchangConfig.NUGGET.get());
        put(values, "wuchang.emerald", WuchangConfig.EMERALD.get());
        put(values, "wuchang.ingot", WuchangConfig.INGOT.get());
        put(values, "wuchang.diamond", WuchangConfig.DIAMOND.get());
        put(values, "wuchang.loot", WuchangConfig.LOOT.get());
        com.thelongtravail.config.UnderworldItemsConfig.RELICS.forEach(
                (k, v) -> values.put("underworldRelic." + k, v.get()));
        com.thelongtravail.config.DeepValleyItemsConfig.VALUES.forEach(
                (k, v) -> values.put("deepValleyItem." + k, v.get()));
        for (var rule : com.thelongtravail.config.ModeEffectRules.values())
            values.put("mode." + rule.name(), rule.config.get() ? 1.0 : 0.0);
        values.put(
                "underworldItem.wither",
                com.thelongtravail.config.UnderworldItemsConfig.WITHER_BONUS.get());
        values.put(
                "underworldItem.kill",
                com.thelongtravail.config.UnderworldItemsConfig.KILL_THRESHOLD.get());
        values.put(
                "underworldItem.protection",
                (double) com.thelongtravail.config.UnderworldItemsConfig.PROTECTION.get());
        values.put("requirements.essenceUseLimit", (double) TravailConfig.ESSENCE_USE_LIMIT.get());
        values.put(
                "wayguide.radius",
                (double) com.thelongtravail.config.TravailConfig.WAYGUIDE_RADIUS.get());
        values.put(
                "swordLantern.radius", com.thelongtravail.config.SwordLanternConfig.RADIUS.get());
        values.put(
                "swordLantern.crowdMinimum",
                (double) com.thelongtravail.config.SwordLanternConfig.CROWD_MINIMUM.get());
        values.put(
                "swordLantern.memory", com.thelongtravail.config.SwordLanternConfig.MEMORY.get());
        values.put(
                "swordLantern.timeout", com.thelongtravail.config.SwordLanternConfig.TIMEOUT.get());
        values.put(
                "swordLantern.duration",
                com.thelongtravail.config.SwordLanternConfig.DURATION.get());
        values.put(
                "swordLantern.crowdBonus",
                com.thelongtravail.config.SwordLanternConfig.CROWD_BONUS.get());
        values.put(
                "swordLantern.undeadBonus",
                com.thelongtravail.config.SwordLanternConfig.UNDEAD_BONUS.get());
        values.put(
                "swordLantern.aloneBonus",
                com.thelongtravail.config.SwordLanternConfig.ALONE_BONUS.get());
        values.put(
                "swordLantern.prolongedBonus",
                com.thelongtravail.config.SwordLanternConfig.PROLONGED_BONUS.get());
        values.put(
                "swordLantern.lowHealthBonus",
                com.thelongtravail.config.SwordLanternConfig.LOW_HEALTH_BONUS.get());
        values.put(
                "swordLantern.health", com.thelongtravail.config.SwordLanternConfig.HEALTH.get());
        values.put(
                "farItem.icarus.erosionSeconds",
                (double) com.thelongtravail.config.FarReachItemsConfig.EROSION_SECONDS.get());
        com.thelongtravail.config.FarReachItemsConfig.NUMBERS.forEach(
                (k, v) -> values.put("farItem." + k, v.get()));
        for (String id : List.of("spring_corner", "mistletoe"))
            values.put("acquisition." + id, ItemAcquisitionConfig.enabled(id) ? 1D : 0D);
        values.put(
                "boundlessItem.prince.breakAcquisitionEnabled",
                ItemAcquisitionConfig.enabled("little_prince")
                                && BoundlessItemsConfig.PRINCE_BREAK_ACQUISITION.get()
                        ? 1.0
                        : 0.0);
        put(
                values,
                "boundlessItem.dream.preventBelowWorld",
                BoundlessItemsConfig.PREVENT_BELOW_WORLD.get() ? 1 : 0);
        put(
                values,
                "boundlessItem.dream.preventSuffocation",
                BoundlessItemsConfig.PREVENT_SUFFOCATION.get() ? 1 : 0);
        put(
                values,
                "boundlessItem.dream.preventLava",
                BoundlessItemsConfig.PREVENT_LAVA.get() ? 1 : 0);
        put(values, "boundlessItem.delay.enabled", BoundlessItemsConfig.TIME_ACCELERATION.get() ? 1 : 0);
        BoundlessItemsConfig.NUMBERS.forEach(
                (k, v) -> values.put("boundlessItem." + k, v.get()));
        put(
                values,
                "general.muteBeneficialEffectGainSounds",
                TravailConfig.MUTE_BENEFICIAL_EFFECT_GAIN_SOUNDS.get() ? 1 : 0);
        put(
                values,
                "flourishing.healingReduction",
                TravailConfig.FLOURISHING_HEALING_REDUCTION.get());
        put(
                values,
                "flourishing.healthThreshold",
                TravailConfig.FLOURISHING_HEALTH_THRESHOLD.get());
        put(
                values,
                "flourishing.damageMultiplier",
                TravailConfig.FLOURISHING_DAMAGE_MULTIPLIER.get());
        put(
                values,
                "farReach.armorHealthThreshold",
                TravailConfig.FAR_ARMOR_HEALTH_THRESHOLD.get());
        put(values, "farReach.armorFloor", TravailConfig.FAR_ARMOR_FLOOR.get());
        put(values, "farReach.toughnessFloor", TravailConfig.FAR_TOUGHNESS_FLOOR.get());
        put(values, "flourishing.biomesPerHealthStep", TravailConfig.BIOMES_PER_HEALTH_STEP.get());
        put(
                values,
                "flourishing.biomesPerHealingStep",
                TravailConfig.BIOMES_PER_HEALING_STEP.get());
        put(values, "flourishing.healingBonusPerStep", TravailConfig.HEALING_BONUS_PER_STEP.get());
        put(
                values,
                "flourishing.exhaustionIncrease",
                TravailConfig.FLOURISHING_EXHAUSTION_INCREASE.get());
        put(
                values,
                "flourishing.foodRecoveryReduction",
                TravailConfig.FLOURISHING_FOOD_RECOVERY_REDUCTION.get());
        put(values, "flourishing.maxHealingBonus", TravailConfig.MAX_HEALING_BONUS.get());
        put(values, "abyss.fluidDamage", TravailConfig.ABYSS_FLUID_DAMAGE.get());
        put(values, "abyss.fluidInterval", TravailConfig.ABYSS_FLUID_INTERVAL_SECONDS.get());
        put(values, "abyss.miningReduction", TravailConfig.ABYSS_MINING_REDUCTION.get());
        put(
                values,
                "abyss.environmentMultiplier",
                TravailConfig.ABYSS_ENVIRONMENT_MULTIPLIER.get());
        put(values, "abyss.cancelChance", TravailConfig.ABYSS_CANCEL_CHANCE.get());
        put(values, "farReach.clearAllChance", TravailConfig.FAR_ALL_CLEAR_CHANCE.get());
        put(
                values,
                "farReach.hurtCooldownClearChanceOnHit",
                TravailConfig.FAR_HIT_HURT_COOLDOWN_CLEAR_CHANCE.get());
        put(values, "farReach.hatredFireSeconds", TravailConfig.FAR_HATRED_FIRE_SECONDS.get());
        put(
                values,
                "underworld.environmentClearInterval",
                TravailConfig.UNDERWORLD_ENVIRONMENT_CLEAR_INTERVAL_SECONDS.get());
        put(values, "farReach.attackClearChance", TravailConfig.FAR_ATTACK_CLEAR_CHANCE.get());
        put(values, "farReach.attackCooldown", TravailConfig.FAR_ATTACK_COOLDOWN_SECONDS.get());
        put(values, "farReach.levelBonus", TravailConfig.FAR_WITNESS_LEVEL_BONUS.get());
        put(values, "farReach.interval", TravailConfig.FAR_WITNESS_INTERVAL_SECONDS.get());
        put(values, "farReach.actionCount", TravailConfig.FAR_WITNESS_ACTION_COUNT.get());
        put(values, "farReach.absorptionRatio", TravailConfig.FAR_WITNESS_ABSORPTION_RATIO.get());
        put(values, "farReach.absorptionCap", TravailConfig.FAR_WITNESS_ABSORPTION_CAP.get());
        put(
                values,
                "deepValley.visualDeprivationChance",
                TravailConfig.VALLEY_VISUAL_DEPRIVATION_CHANCE.get());
        put(
                values,
                "deepValley.visualDeprivationDuration",
                TravailConfig.VALLEY_VISUAL_DEPRIVATION_DURATION_SECONDS.get());
        put(
                values,
                "deepValley.visualDeprivationFadeInTicks",
                TravailConfig.VALLEY_VISUAL_DEPRIVATION_FADE_IN_TICKS.get());
        put(
                values,
                "deepValley.visualDeprivationFadeOutTicks",
                TravailConfig.VALLEY_VISUAL_DEPRIVATION_FADE_OUT_TICKS.get());
        put(values, "visual.worldDarkening", TravailConfig.VISUAL_DARKENING.get());
        put(values, "visual.peripheralOpacity", TravailConfig.VISUAL_OPACITY.get());
        put(values, "visual.clearRadius", TravailConfig.VISUAL_RADIUS.get());
        put(values, "visual.edgeSoftness", TravailConfig.VISUAL_SOFTNESS.get());
        put(values, "visual.distanceVeilStart", TravailConfig.VISUAL_DISTANCE_START.get());
        put(values, "visual.distanceVeilEnd", TravailConfig.VISUAL_DISTANCE_END.get());
        put(values, "visual.pulsePeriodSeconds", TravailConfig.VISUAL_PULSE_PERIOD.get());
        put(values, "visual.pulseDepth", TravailConfig.VISUAL_PULSE_DEPTH.get());
        put(
                values,
                "visual.distanceVeilEnabled",
                TravailConfig.VISUAL_DISTANCE_ENABLED.get() ? 1 : 0);
        put(values, "visual.pulseAffectsRadius", TravailConfig.VISUAL_PULSE_RADIUS.get() ? 1 : 0);
        put(values, "visual.refreshBlendTicks", TravailConfig.VISUAL_REFRESH_TICKS.get());
        put(values, "visual.clearFadeOutTicks", TravailConfig.VISUAL_CLEAR_TICKS.get());
        put(
                values,
                "deepValley.helmetWearMultiplier",
                TravailConfig.VALLEY_HELMET_WEAR_MULTIPLIER.get());
        put(
                values,
                "deepValley.hurtCooldownClearChanceOnAttack",
                TravailConfig.VALLEY_ATTACK_HURT_COOLDOWN_CLEAR_CHANCE.get());
        put(values, "deepValley.stiffChance", TravailConfig.VALLEY_STIFF_CHANCE.get());
        put(values, "deepValley.stiffDuration", TravailConfig.VALLEY_STIFF_DURATION_SECONDS.get());
        put(
                values,
                "deepValley.swiftnessDuration",
                TravailConfig.VALLEY_SWIFTNESS_DURATION_SECONDS.get());
        put(values, "deepValley.swiftnessLevel", TravailConfig.VALLEY_SWIFTNESS_LEVEL.get());
        put(values, "deepValley.randomEffectCount", TravailConfig.VALLEY_RANDOM_EFFECT_COUNT.get());
        put(
                values,
                "deepValley.randomEffectDuration",
                TravailConfig.VALLEY_RANDOM_EFFECT_DURATION_SECONDS.get());
        put(
                values,
                "deepValley.swiftnessCooldown",
                TravailConfig.VALLEY_SWIFTNESS_COOLDOWN_SECONDS.get());
        put(
                values,
                "deepValley.randomEffectCooldown",
                TravailConfig.VALLEY_RANDOM_EFFECT_COOLDOWN_SECONDS.get());
        put(values, "underworld.damageReduction", TravailConfig.UNDERWORLD_DAMAGE_REDUCTION.get());
        put(
                values,
                "underworld.experienceCap",
                TravailConfig.UNDERWORLD_EXPERIENCE_LEVEL_CAP.get());
        put(values, "underworld.anvilCap", TravailConfig.UNDERWORLD_ANVIL_LEVEL_CAP.get());
        put(values, "underworld.fortuneBonus", TravailConfig.UNDERWORLD_FORTUNE_BONUS.get());
        put(values, "underworld.lootingBonus", TravailConfig.UNDERWORLD_LOOTING_BONUS.get());
        put(values, "abyss.aquaticKillChance", TravailConfig.AQUATIC_KILL_CHANCE.get());
        put(values, "abyss.attackChargeReduction", TravailConfig.ABYSS_CHARGE_REDUCTION.get());
        put(values, "deepValley.undergroundHeightThreshold", TravailConfig.VALLEY_HEIGHT.get());
        put(values, "deepValley.undergroundSpeedBonus", TravailConfig.VALLEY_SPEED.get());
        put(values, "boundless.damageCapRatio", TravailConfig.BOUNDLESS_CAP.get());
        put(values, "boundless.armorReduction", TravailConfig.BOUNDLESS_ARMOR.get());
        put(values, "boundless.hurtCooldownBonus", TravailConfig.BOUNDLESS_COOLDOWN.get());
        put(values, "boundless.endDamageBonus", TravailConfig.BOUNDLESS_END.get());
        put(values, "abyss.fishingItemChance", TravailConfig.FISH_SPECIAL_CHANCE.get());
        put(values, "boundless.heightThreshold", TravailConfig.BOUNDLESS_HEIGHT_THRESHOLD.get());
        put(values, "boundless.speedReduction", TravailConfig.BOUNDLESS_SPEED_REDUCTION.get());
        put(values, "underworld.extraSlots", TravailConfig.UNDERWORLD_EXTRA_CURIO_SLOTS.get());
        put(values, "boundless.phantomRange", TravailConfig.PHANTOM_RANGE.get());
        put(
                values,
                "boundless.phantomInterval",
                TravailConfig.PHANTOM_CHECK_INTERVAL_SECONDS.get());
        values.put(
                "floral.mistletoe.maxLevel",
                com.thelongtravail.config.FlourishingGrowthConfig.MAX_LEVEL.get().doubleValue());
        values.put(
                "floral.growth.enabled",
                com.thelongtravail.config.FlourishingGrowthConfig.GROWTH.get() ? 1D : 0D);
        values.put(
                "floral.growth.radius",
                com.thelongtravail.config.FlourishingGrowthConfig.RADIUS.get().doubleValue());
        values.put(
                "floral.growth.height",
                com.thelongtravail.config.FlourishingGrowthConfig.HEIGHT.get().doubleValue());
        values.put(
                "floral.growth.interval",
                com.thelongtravail.config.FlourishingGrowthConfig.INTERVAL.get().doubleValue());
        values.put(
                "floral.resistanceLevel",
                com.thelongtravail.config.FlourishingGrowthConfig.RESISTANCE_LEVEL
                        .get()
                        .doubleValue());
        values.put(
                "floral.growthDefault",
                com.thelongtravail.config.FlourishingGrowthConfig.DEFAULT_GROWTH.get() ? 1D : 0D);
        com.thelongtravail.config.FlourishingItemsConfig.NUMBERS.forEach(
                (k, v) -> values.put("floral." + k, v.get().doubleValue()));
        com.thelongtravail.config.FlourishingItemsConfig.ENABLED.forEach(
                (k, v) -> values.put("floral.enabled." + k.id, v.get() ? 1D : 0D));
        values.put("azrael.malice", com.thelongtravail.config.AzraelConfig.MALICE.get());
        values.put("azrael.target", com.thelongtravail.config.AzraelConfig.targetChance());
        values.put("azrael.self", com.thelongtravail.config.AzraelConfig.selfChance());
        com.thelongtravail.config.AbyssItemsConfig.NUMBERS.forEach(
                (k, v) -> put(values, "abyssItem." + k, v.get()));
        put(
                values,
                "abyssItem.regenerationLevelBonus",
                com.thelongtravail.config.AbyssItemsConfig.REGENERATION.get());
        put(
                values,
                "abyssItem.saturationLevelBonus",
                com.thelongtravail.config.AbyssItemsConfig.SATURATION.get());
        put(
                values,
                "abundance.hold",
                com.thelongtravail.config.AbyssItemsConfig.ABUNDANCE_HOLD.get());
        put(
                values,
                "abundance.fallback",
                com.thelongtravail.config.AbyssItemsConfig.ABUNDANCE_DURATION.get());
        put(values, "holiday.damage", HolidayConfig.DAMAGE.get());
        put(values, "holiday.speed", HolidayConfig.SPEED.get());
        put(values, "holiday.harmful", HolidayConfig.HARMFUL.get());
        put(values, "holiday.beneficial", HolidayConfig.BENEFICIAL.get());
        put(values, "holiday.pulse", HolidayConfig.PULSE.get());
        put(values, "holiday.radius", HolidayConfig.RADIUS.get());
        put(values, "holiday.erosion", HolidayConfig.EROSION.get());
        put(values, "holiday.slow", HolidayConfig.SLOWNESS.get());
        put(values, "holiday.debuff", HolidayConfig.DEBUFF.get());
        put(values, "holiday.carnival", HolidayConfig.CARNIVAL.get());
        put(values, "holiday.cooldown", HolidayConfig.COOLDOWN.get());
        put(values, "holiday.buff", HolidayConfig.BUFF.get());
        put(values, "holiday.extra", HolidayConfig.EXTRA.get());
        put(values, "catalogRain.damage", com.thelongtravail.config.RainConfig.DAMAGE.get());
        put(values, "catalogRain.speed", com.thelongtravail.config.RainConfig.SPEED.get());
        put(values, "catalogRain.immunity", com.thelongtravail.config.RainConfig.IMMUNITY.get());
        put(values, "catalogRain.heal", com.thelongtravail.config.RainConfig.HEAL.get());
        put(
                values,
                "catalogRain.healSeconds",
                com.thelongtravail.config.RainConfig.HEAL_SECONDS.get());
        put(values, "catalogRain.food", com.thelongtravail.config.RainConfig.FOOD.get());
        put(
                values,
                "catalogRain.foodSeconds",
                com.thelongtravail.config.RainConfig.FOOD_SECONDS.get());
        put(
                values,
                "catalogRain.saturation",
                com.thelongtravail.config.RainConfig.SATURATION.get());
        put(values, "catalogRain.duration", com.thelongtravail.config.RainConfig.DURATION.get());
        put(values, "catalogRain.cooldown", com.thelongtravail.config.RainConfig.COOLDOWN.get());
        put(
                values,
                "catalogRain.ekiLocal",
                com.thelongtravail.config.RainConfig.EKI_LOCAL.get() ? 1 : 0);
        put(
                values,
                "catalogRain.ekiSky",
                com.thelongtravail.config.RainConfig.EKI_SKY.get() ? 1 : 0);
        put(
                values,
                "catalogRain.tokaidoLocal",
                com.thelongtravail.config.RainConfig.TOKAIDO_LOCAL.get() ? 1 : 0);
        put(
                values,
                "catalogRain.tokaidoSky",
                com.thelongtravail.config.RainConfig.TOKAIDO_SKY.get() ? 1 : 0);
        put(
                values,
                "catalogRain.immuneSkip",
                com.thelongtravail.config.RainConfig.IMMUNE_SKIP.get() ? 1 : 0);
        put(values, "catalogRain.fire", com.thelongtravail.config.RainConfig.FIRE.get() ? 1 : 0);
        put(
                values,
                "farItem.golden_age.allowHarmfulFood",
                com.thelongtravail.config.FarReachItemsConfig.ALLOW_HARMFUL.get() ? 1 : 0);
        return values;
    }

    static Map<String, List<String>> serverPools() {
        Map<String, List<String>> pools = new LinkedHashMap<>();
        var aquatic = com.thelongtravail.runtime.pools.RuntimePools.current().aquaticEntities();
        pools.put(
                "abyss.aquaticEntities",
                aquatic.stream()
                        .map(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE::getKey)
                        .map(ResourceLocation::toString)
                        .toList());
        for (TravailAspect aspect : TravailAspect.values()) {
            pools.put(
                    aspect.id() + ".biomes",
                    List.copyOf(TravailConfig.BIOME_POOLS.get(aspect).get()));
            pools.put(
                    aspect.id() + ".structures",
                    List.copyOf(TravailConfig.STRUCTURE_POOLS.get(aspect).get()));
        }
        pools.put(
                "abyss.fluidBlacklist",
                List.copyOf(com.thelongtravail.config.AbyssItemsConfig.BLACKLIST.get()));
        pools.put(
                "bud.blacklist",
                List.copyOf(com.thelongtravail.config.FlourishingItemsConfig.BUD_BLACKLIST.get()));
        pools.put(
                "abundance.whitelist",
                List.copyOf(com.thelongtravail.config.AbyssItemsConfig.ABUNDANCE_WHITELIST.get()));
        pools.put(
                "abundance.effects", com.thelongtravail.abyss.abundance.AbundanceEffectPool.ids());
        pools.put(
                "abundance.blacklist",
                List.copyOf(com.thelongtravail.config.AbyssItemsConfig.ABUNDANCE_BLACKLIST.get()));
        pools.put(
                "deepValley.tremorBlacklist",
                List.copyOf(
                        com.thelongtravail.config.DeepValleyItemsConfig.TREMOR_BLACKLIST.get()));
        pools.put("holiday.erosionAllow", List.copyOf(HolidayConfig.EROSION_ALLOW.get()));
        pools.put("holiday.erosionDeny", List.copyOf(HolidayConfig.EROSION_DENY.get()));
        pools.put("holiday.carnivalAllow", List.copyOf(HolidayConfig.CARNIVAL_ALLOW.get()));
        pools.put("holiday.carnivalDeny", List.copyOf(HolidayConfig.CARNIVAL_DENY.get()));
        return pools;
    }

    private static void put(Map<String, Double> values, String key, Number value) {
        values.put(key, value.doubleValue());
    }

    private TooltipConfigSync() {}
}
