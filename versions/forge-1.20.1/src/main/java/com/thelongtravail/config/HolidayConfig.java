package com.thelongtravail.config;

import net.minecraftforge.common.ForgeConfigSpec;

import net.minecraft.resources.ResourceLocation;
import java.util.List;

public final class HolidayConfig {
    public static final double DEFAULT_SLOWNESS = 0.15;
    public static ForgeConfigSpec.DoubleValue DAMAGE, SPEED, RADIUS, SLOWNESS;
    public static ForgeConfigSpec.IntValue HARMFUL, BENEFICIAL;
    public static ForgeConfigSpec.DoubleValue PULSE, EROSION, DEBUFF, COOLDOWN, CARNIVAL, BUFF, EXTRA;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> EROSION_ALLOW, EROSION_DENY,
            CARNIVAL_ALLOW, CARNIVAL_DENY;

    static void defineErosion(ForgeConfigSpec.Builder b) {
        SLOWNESS = b.comment("侵蚀每级减速比例 / Slowdown per erosion level")
                .defineInRange("sea_salt_erosion.slowdownPerLevel", DEFAULT_SLOWNESS, 0, 1);
    }

    static void define(ForgeConfigSpec.Builder b) {
        b.push("items.sea_salt_holiday");
        DAMAGE = b.comment("每种效果的伤害加成比例 / Damage bonus fraction per distinct effect")
                .defineInRange("damagePerEffect", 0.01, 0, 100);
        SPEED = b.comment("每种效果的移动速度加成比例 / Movement speed bonus fraction per distinct effect")
                .defineInRange("speedPerEffect", 0.005, 0, 100);
        HARMFUL = b.comment("海盐侵蚀所需减益种类 / Required harmful effects")
                .defineInRange("erosionThreshold", 8, 0, 1000000);
        BENEFICIAL = b.comment("假日狂欢所需增益种类 / Required beneficial effects")
                .defineInRange("carnivalThreshold", 10, 0, 1000000);
        RADIUS = b.comment("侵蚀半径（格） / Erosion radius in blocks")
                .defineInRange("erosionRadius", 8.0, 0, 64);
        PULSE = seconds(b, "erosionIntervalSeconds", 6,
                "海盐侵蚀施加间隔（秒） / Interval between erosion pulses (seconds)");
        EROSION = seconds(b, "erosionDurationSeconds", 5,
                "海盐侵蚀持续时间（秒） / Sea Salt Erosion duration (seconds)");
        DEBUFF = seconds(b, "debuffDurationSeconds", 5,
                "随机减益持续时间（秒） / Random debuff duration (seconds)");
        COOLDOWN = seconds(b, "carnivalCooldownSeconds", 25,
                "假日狂欢冷却时间（秒） / Holiday Carnival cooldown (seconds)");
        CARNIVAL = seconds(b, "carnivalDurationSeconds", 6,
                "假日狂欢持续时间（秒） / Holiday Carnival duration (seconds)");
        BUFF = seconds(b, "buffDurationSeconds", 8,
                "随机增益基础持续时间（秒） / Base duration of the random buff (seconds)");
        EXTRA = b.comment("狂欢每升一级延长增益秒数 / Extra buff seconds per level above I")
                .defineInRange("extraBuffSecondsPerLevel", 5.0, 0, 3600);
        EROSION_ALLOW = effects(b, "erosionEffectWhitelist", true);
        EROSION_DENY = effects(b, "erosionEffectBlacklist", false);
        CARNIVAL_ALLOW = effects(b, "carnivalEffectWhitelist", true);
        CARNIVAL_DENY = effects(b, "carnivalEffectBlacklist", false,
                "the_long_travail:among_all_things", "the_long_travail:mara_transformation");
        b.pop(2);
    }

    private static ForgeConfigSpec.DoubleValue seconds(
            ForgeConfigSpec.Builder b, String key, double value, String description) {
        return b.comment(description).defineInRange(key, value, 0.05, 3600);
    }

    private static ForgeConfigSpec.ConfigValue<List<? extends String>> effects(
            ForgeConfigSpec.Builder b, String key, boolean whitelist, String... defaults) {
        return b.comment("名单同时影响门槛计数和随机抽取。白名单为空时不限，黑名单优先。\n"
                        + "Filters apply to thresholds and rolls. An empty whitelist allows all. "
                        + "The blacklist takes priority.")
                .defineListAllowEmpty(key, List.of(defaults), v -> v instanceof String id
                        && (whitelist
                                || id.contains(":") && ResourceLocation.tryParse(id) != null));
    }

    private HolidayConfig() {}
}
