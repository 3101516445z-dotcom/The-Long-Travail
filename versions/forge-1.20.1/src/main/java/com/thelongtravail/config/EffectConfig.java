package com.thelongtravail.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.Map;

// 效果自身的数值按注册路径分组。物品、恶意和见证各自决定何时施加、施加几级及持续多久。
public final class EffectConfig {
    public static final double DEFAULT_FIRE_WEAKNESS = 2.5;
    public static ForgeConfigSpec.DoubleValue FIRE_WEAKNESS;
    public static ForgeConfigSpec.DoubleValue PHYSICAL_PER_LEVEL, PHYSICAL_CAP, MAGIC_PER_LEVEL, MAGIC_CAP;
    public static ForgeConfigSpec.DoubleValue MARA_DAMAGE, MARA_LOSS, REVIVAL_DAMAGE, REVIVAL_SPEED;
    public static ForgeConfigSpec.IntValue MARA_WITHER_SECONDS, MARA_WITHER_LEVEL, HATRED_SECONDS;

    static ForgeConfigSpec.BooleanValue define(ForgeConfigSpec.Builder builder) {
        FIRE_WEAKNESS = builder.comment(
                        "阳炎侵蚀Ⅰ的弱火倍率。1 表示不放大，2.5 表示变为原来的 2.5 倍。Ⅱ级及以上仍为 10 × 等级。",
                        "At level I, 1 leaves Fire Weakness unchanged and 2.5 multiplies it by 2.5."
                                + " From level II onward the multiplier is 10 times the level.")
                .defineInRange("solar_flame.fireWeaknessMultiplier", DEFAULT_FIRE_WEAKNESS, 0, 1_000_000);
        HolidayConfig.defineErosion(builder);
        FlourishingGrowthConfig.defineMistletoe(builder);
        PHYSICAL_PER_LEVEL = perLevel(builder, "physical_purification");
        PHYSICAL_CAP = cap(builder, "physical_purification");
        MAGIC_PER_LEVEL = perLevel(builder, "magic_purification");
        MAGIC_CAP = cap(builder, "magic_purification");
        MARA_DAMAGE = builder.comment("造成伤害的加成比例。", "Fractional damage bonus.")
                .defineInRange("mara_transformation.damageBonus", .15, 0, 1000);
        MARA_LOSS = builder.comment("每秒损失的最大生命比例，最低保留 1 点生命。",
                        "Fraction of maximum health lost each second. Leaves at least 1 health.")
                .defineInRange("mara_transformation.healthLossPerSecond", .05, 0, 1);
        MARA_WITHER_LEVEL = builder.comment("命中时施加的凋零等级。", "Wither level on hit.")
                .defineInRange("mara_transformation.witherLevel", 2, 1, 256);
        MARA_WITHER_SECONDS = builder.comment("命中时施加的凋零时长（秒）。", "Wither duration on hit in seconds.")
                .defineInRange("mara_transformation.witherSeconds", 5, 1, 1_000_000);
        HATRED_SECONDS = builder.comment("命中时点燃、凋零Ⅰ和虚弱Ⅰ的共同持续时间（秒）。",
                        "Duration in seconds of burning, Wither I and Weakness I inflicted on hit.")
                .defineInRange("hatred_fire.onHitSeconds", 4, 1, 1_000_000);
        REVIVAL_DAMAGE = builder.comment("造成伤害的削减比例。", "Fractional reduction in damage dealt.")
                .defineInRange("revival.outgoingDamageReduction", .99, 0, 1);
        REVIVAL_SPEED = builder.comment("移动速度的削减比例，也影响飞行与鞘翅。",
                        "Movement speed reduction, including flight and elytra.")
                .defineInRange("revival.speedReduction", .50, 0, 1);
        return builder.comment(
                        "“我于万物之中”是否免疫标准 kill 伤害。\n"
                                + "Whether Among All Things blocks standard kill damage.")
                .define("among_all_things.immuneToKill", true);
    }

    private static ForgeConfigSpec.DoubleValue perLevel(ForgeConfigSpec.Builder builder, String id) {
        return builder.comment("每级对相应伤害的减免比例。", "Damage reduction per level for this damage class.")
                .defineInRange(id + ".reductionPerLevel", .10, 0, 1);
    }

    private static ForgeConfigSpec.DoubleValue cap(ForgeConfigSpec.Builder builder, String id) {
        return builder.comment("此效果的总减免上限。", "Maximum damage reduction from this effect.")
                .defineInRange(id + ".maxReduction", .99, 0, 1);
    }

    public static void appendSettings(Map<String, Double> values) {
        values.put("effects.solar_flame.fireWeaknessMultiplier", FIRE_WEAKNESS.get());
        values.put("effects.mara_transformation.damageBonus", MARA_DAMAGE.get());
        values.put("effects.mara_transformation.healthLossPerSecond", MARA_LOSS.get());
        values.put("effects.mara_transformation.witherLevel", MARA_WITHER_LEVEL.get().doubleValue());
        values.put("effects.mara_transformation.witherSeconds", MARA_WITHER_SECONDS.get().doubleValue());
        values.put("effects.hatred_fire.onHitSeconds", HATRED_SECONDS.get().doubleValue());
        values.put("effects.revival.outgoingDamageReduction", REVIVAL_DAMAGE.get());
        values.put("effects.revival.speedReduction", REVIVAL_SPEED.get());
        values.put("effects.physical_purification.reductionPerLevel", PHYSICAL_PER_LEVEL.get());
        values.put("effects.physical_purification.maxReduction", PHYSICAL_CAP.get());
        values.put("effects.magic_purification.reductionPerLevel", MAGIC_PER_LEVEL.get());
        values.put("effects.magic_purification.maxReduction", MAGIC_CAP.get());
        values.put("effects.among_all_things.immuneToKill",
                TravailConfig.AMONG_ALL_THINGS_IMMUNE_TO_KILL.get() ? 1D : 0D);
    }

    private EffectConfig() {}
}
