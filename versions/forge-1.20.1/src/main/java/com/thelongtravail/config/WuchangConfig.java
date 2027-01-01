package com.thelongtravail.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class WuchangConfig {
    public static ForgeConfigSpec.BooleanValue COLLECTION;
    public static ForgeConfigSpec.DoubleValue DAMAGE, CHANCE, PER_LEVEL, CAP, SECONDS;
    public static ForgeConfigSpec.IntValue NUGGET, EMERALD, INGOT, DIAMOND, LOOT;

    static void define(ForgeConfigSpec.Builder b) {
        COLLECTION = b.comment("默认开启勾魂，吸引掉落物和经验球 / Collect drops and experience orbs by default")
                .define("items.wuchang.soulCollectionDefault", true);
        DAMAGE = b.comment("每级抢夺的伤害加成 / Damage bonus per Looting level")
                .defineInRange("items.wuchang.lootingBonusPerLevel", .02, 0, 100);
        CHANCE = b.comment("获得财宝的基础概率 / Base treasure chance")
                .defineInRange("items.wuchang.treasureChance", .08, 0, 1);
        PER_LEVEL = b.comment("每级抢夺额外获得财宝的概率 / Additional treasure chance per Looting level")
                .defineInRange("items.wuchang.treasureChancePerLevel", .01, 0, 1);
        CAP = b.comment("获得财宝的概率上限 / Maximum treasure chance")
                .defineInRange("items.wuchang.treasureChanceCap", .20, 0, 1);
        SECONDS = b.comment("禁疗时间（秒） / Healing suppression in seconds")
                .defineInRange("items.wuchang.suppressionSeconds", 10.0, 0, 3600);
        NUGGET = weight(b, "goldNugget", 500, "金粒（1～5） / Gold nuggets (1–5)");
        EMERALD = weight(b, "emerald", 250, "绿宝石（1～2） / Emeralds (1–2)");
        INGOT = weight(b, "goldIngot", 150, "金锭（1～2） / Gold ingots (1–2)");
        DIAMOND = weight(b, "diamond", 99, "钻石（1） / Diamond (1)");
        LOOT = weight(b, "entityLoot", 1, "目标战利品表 / One entity loot roll");
    }

    private static ForgeConfigSpec.IntValue weight(ForgeConfigSpec.Builder b, String key, int value, String label) {
        return b.comment(label + " — 权重，0 禁用 / Weight, 0 disables")
                .defineInRange("items.wuchang.treasure." + key + "Weight", value, 0, 1_000_000);
    }

    private WuchangConfig() {}
}
