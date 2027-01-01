package com.thelongtravail.config.storage;

import net.minecraftforge.common.ForgeConfigSpec;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class ConfigFilesDescription {
    public static final String GUIDE = guide("zh_cn");
    public static final String GUIDE_EN = guide("en_us");

    public static String itemLabel(String id) {
        return switch (id) {
            case "spring_corner" -> "春日一隅\nA Corner of Spring";
            case "affection" -> "喜欢的心情\nAffection";
            case "mistletoe" -> "槲寄生\nMistletoe";
            case "everlasting_flower" -> "无穷花\nEverlasting Flower";
            case "from_the_new_world" -> "自新世界\nFrom the New World";
            case "immortal_bud" -> "永生芽\nImmortal Bud";
            case "moon_toad_pastry" -> "月蟾酥\nMoon Toad Pastry";
            case "eki" -> "駅\nEki";
            case "tokaido" -> "东海道五十三次\nThe Fifty-three Stations of the Tokaido";
            case "perfect_fluid" -> "完美流体\nPerfect Fluid";
            case "midnight_lafite" -> "午夜拉菲\nMidnight Lafite";
            case "liquefied_abundance" -> "液化丰饶\nLiquefied Abundance";
            case "sea_in_a_bottle" -> "瓶中海\nSea in a Bottle";
            case "sea_salt_holiday" -> "海盐假日\nSea Salt Holiday";
            case "golden_age" -> "黄金时代\nGolden Age";
            case "icarus" -> "伊卡洛斯\nIcarus";
            case "don_quixote" -> "堂吉诃德\nDon Quixote";
            case "tower_of_babel" -> "巴别塔\nTower of Babel";
            case "prime_mover" -> "第一推动力\nThe Prime Mover";
            case "sun_chaser" -> "逐日\nSun Chaser";
            case "horizon_theory" -> "地平论\nHorizon Theory";
            case "azrael" -> "死告天使\nAzrael";
            case "sword_and_lantern" -> "剑与灯\nSword and Lantern";
            case "phosphophyllite" -> "磷叶石\nPhosphophyllite";
            case "treasure_beneath_the_canopy" -> "帐下秘宝\nTreasure Beneath the Canopy";
            case "underground_velvet" -> "地下丝绒\nUnderground Velvet";
            case "high_frequency_tremor" -> "高频战栗\nHigh Frequency Tremor";
            case "last_affairs" -> "身后事\nLast Affairs";
            case "a_thousand_years_later" -> "一千年后\nA Thousand Years Later";
            case "book_of_the_dead" -> "死者之书\nBook of the Dead";
            case "demon_king_of_the_sixth_heaven" -> "第六天魔王\nDemon King of the Sixth Heaven";
            case "myriad_souls_banner" -> "万魂幡\nMyriad Souls Banner";
            case "wuchang" -> "无常\nImpermanence";
            case "kagotsurube" -> "籠釣瓶\nKagotsurube";
            case "living_flesh" -> "活血肉\nLiving Flesh";
            case "free_and_easy_wandering" -> "逍遥游\nFree and Easy Wandering";
            case "star_voice" -> "星之声\nVoice of the Stars";
            case "little_prince" -> "小王子\nThe Little Prince";
            case "lorentz_fantasy" -> "洛伦兹幻想\nLorentz Fantasy";
            case "lords_delay" -> "主之耽延\nThe Lord's Delay";
            case "ancient_strange_tales" -> "古今语怪\nAncient Strange Tales";
            case "holy_fool" -> "圣愚\nHoly Fool";
            default -> throw new IllegalArgumentException("Unknown theme item: " + id);
        };
    }

    public static String presetMarker(String modName, String category, String categoryEnglish) {
        return modName + " " + category + "预设\n" + modName + " " + categoryEnglish + " presets";
    }

    public static void describe(ForgeConfigSpec.Builder builder, String file) {
        switch (file) {
            case "client.toml" -> {
                section(
                        builder,
                        "nameEffects",
                        "The Long Travail / 苦旅 — client.toml\n"
                                + "客户端显示偏好\n"
                                + "Client display preferences\n"
                                + "仅影响本客户端，保存后自动重新加载。\n"
                                + "Client-only; reloads after saving.\n"
                                + "名称光晕档位：HIGH 高、MEDIUM 中、LOW 低、OFF 关闭。\n"
                                + "Name halo levels: HIGH, MEDIUM, LOW, OFF.");
                section(
                        builder,
                        "visualDeprivation",
                        "本客户端的视觉剥夺显示设置。\n" + "Local Visual Deprivation display settings.");
                section(builder, "messages", "本地技能提示显示。\nLocal skill-message display settings.");
                section(builder, "timeStop", "时停边界显示。\n" + "Time-stop boundary display.");
            }
            case "travail_abilities.toml" -> {
                section(
                        builder,
                        "far_reach",
                        "苦旅本体能力开关。true 启用，false 关闭。主题数值见 aspects/，药水效果本身见 effects.toml"
                                + "，奖励池见 pools/rewards.toml，效果池见 pools/effects.toml。\n"
                                + "Set an ability to true to enable it or false to disable it."
                                + " See aspects/ for theme values, effects.toml for status effect rules,"
                                + " pools/rewards.toml for rewards"
                                + " and pools/effects.toml for effect pools.\n"
                                + "穷遐 / Far Reach");
                section(builder, "deep_valley", "幽谷 / Deep Valley");
                section(builder, "boundless", "无垠 / Boundless");
                section(builder, "abyss", "归墟 / Abyss");
                section(builder, "flourishing", "繁茂 / Flourishing");
                section(builder, "underworld", "冥府 / Underworld");
            }
            case "effects.toml" -> {
                section(builder, "solar_flame",
                        "The Long Travail / 苦旅 — effects.toml\n"
                                + "药水效果本身的规则，适用于所有来源。施加参数见 aspects/，随机效果池见 pools/effects.toml。\n"
                                + "Status effect rules for all sources."
                                + " See aspects/ for application settings and pools/effects.toml for pools.\n"
                                + "阳炎侵蚀 / Solar Flame Erosion");
                section(builder, "sea_salt_erosion", "海盐侵蚀 / Sea Salt Erosion");
                section(builder, "mistletoe", "槲寄生 / Mistletoe");
                section(builder, "physical_purification", "物理肃正 / Physical Purification");
                section(builder, "magic_purification", "魔法肃正 / Magic Purification");
                section(builder, "mara_transformation", "波旬变生 / Mara Transformation");
                section(builder, "hatred_fire", "恨火 / Hatred Fire");
                section(builder, "revival", "还魂 / Revival");
                section(builder, "among_all_things", "我于万物之中 / Among All Things");
                section(builder, "visual_deprivation", "视觉剥夺 / Visual Deprivation");
            }
            case "general.toml" -> {
                section(
                        builder,
                        "starter",
                        "The Long Travail / 苦旅 — general.toml\n" + "通用规则\n" + "Shared rules");
                section(
                        builder,
                        "requirements",
                        "六类主题共用探索抽取数量和精粹使用上限。抽取数量仅影响新生成的旅程；精粹上限也适用于已有旅程。\n"
                                + "各主题候选池见 pools/exploration.toml。\n"
                                + "All themes share draw counts and the Essence use limit. Draw counts only affect new journeys; "
                                + "the limit also applies to existing journeys. See pools/exploration.toml.");
                section(builder, "malice", "恶意生效的通用条件。\nShared conditions for Malice effects.");
                section(
                        builder,
                        "receivedMalice",
                        "苦旅自身的受击恶意触发规则。\nOn-hit trigger rules for The Long Travail's own Malice effects.");
                section(
                        builder,
                        "carrying",
                        "统一携带检测的位置开关；駅和巴别塔还须启用各自的对应开关。\n"
                                + "Shared carrying locations; Eki"
                                + " and Babel also require their corresponding per-item switches.");
                section(builder, "journeyDetection", "探索进度检测。\nExploration progress detection.");
                section(
                        builder,
                        "effectLimits",
                        "跨主题的自动效果尝试次数限制。\n"
                                + "Cross-theme limits on automatic effect attempts.\n"
                                + "详细规则见同目录“配置说明.txt”[M02]。\n"
                                + "Details: Configuration Guide.txt [M02].");
                section(
                        builder,
                        "rewardDelivery",
                        "全服额外奖励的发放上限。见证奖励池见 pools/rewards.toml。\n"
                                + "Server-wide extra-reward delivery limits. Witness rewards are in"
                                + " pools/rewards.toml.\n"
                                + "详细规则见同目录“配置说明.txt”[M02]。\n"
                                + "Details: Configuration Guide.txt [M02].");
                section(builder, "compatibility", "其他功能开关\n" + "Other feature switches");
            }
            case "utility_items.toml" -> {
                section(
                        builder,
                        "items",
                        "The Long Travail / 苦旅 — utility_items.toml\n"
                                + "通用功能物品\n"
                                + "General-purpose utility items");
                section(builder, "items.wayguide", "路引\n" + "Wayguide");
                section(builder, "items.wayguide.search", "搜索范围与等待时间。\nSearch range and timeout.");
                section(
                        builder,
                        "items.wayguide.sampling",
                        "高级设置：搜索的精细程度，通常无需修改。\n"
                                + "Advanced: sampling precision; usually no change is needed.");
                section(
                        builder,
                        "items.wayguide.budget",
                        "高级设置：限制搜索的处理次数和耗时，通常无需修改。\n"
                                + "Server-wide per-game-tick and per-search limits on operations and"
                                + " elapsed time.");
                section(
                        builder,
                        "items.wayguide.cache",
                        "高级设置：搜索结果保留多久，通常无需修改。\n"
                                + "Advanced: search-result cache; usually no change is needed.");
            }
            case "pools/exploration.toml" -> {
                section(
                        builder,
                        "flourishing",
                        "探索候选池，仅影响新旅程。抽取数量见 general.toml。\n"
                                + "Exploration pools for new journeys. See general.toml for draw counts.");
            }
            case "pools/rewards.toml" -> {
                section(
                        builder,
                        "abyss",
                        "归墟见证奖励。触发概率见 aspects/abyss.toml。\n"
                                + "Abyss Witness rewards. See aspects/abyss.toml for chances.");
                section(
                        builder,
                        "boundless",
                        "无垠见证奖励。幻翼参数见 aspects/boundless.toml。\n"
                                + "Boundless Witness rewards. See aspects/boundless.toml for phantom settings.");
            }
            case "pools/effects.toml" -> {
                section(
                        builder,
                        "far_reach",
                        "穷遐见证增益效果。参数见 aspects/far_reach.toml。\n"
                                + "Far Reach Witness effects. See aspects/far_reach.toml for settings.");
                section(
                        builder,
                        "deep_valley",
                        "幽谷见证增益效果。参数见 aspects/deep_valley.toml。\n"
                                + "Deep Valley Witness effects. See aspects/deep_valley.toml for settings.");
            }
            case "aspects/abyss.toml" -> {
                section(
                        builder,
                        "travail",
                        "The Long Travail / 苦旅 — aspects/abyss.toml\n" + "归墟主题\n" + "Abyss theme");
                section(builder, "travail.malice", "苦旅恶意\n" + "The Long Travail: Malice");
                section(
                        builder,
                        "travail.witness.fishing",
                        "归墟见证钓鱼奖励。\nAbyss Witness fishing rewards.");
                section(
                        builder,
                        "travail.witness",
                        "苦旅见证。钓鱼和水生击杀的奖励名单及水生生物名单见 pools/rewards.toml。\n"
                                + "Witness. See pools/rewards.toml for fishing rewards,"
                                + " aquatic kill rewards and eligible creatures.");
                section(builder, "items", "归墟主题物品\n" + "Abyss items");
                section(builder, "items.eki", itemLabel("eki"));
                section(
                        builder,
                        "items.eki.carrying",
                        "携带位置开关；须同时启用 general.toml 中 carrying 下对应位置的开关。\n"
                                + "Carrying locations; the matching switch under carrying in"
                                + " general.toml must also be enabled.");
                section(builder, "items.tokaido", itemLabel("tokaido"));
                section(
                        builder,
                        "items.tokaido.skill",
                        "主动唤雨；时长与冷却修改只影响之后释放的技能。\n"
                                + "Active Call Rain skill. Duration and cooldown changes affect only"
                                + " future casts.");
                section(builder, "items.perfect_fluid", itemLabel("perfect_fluid"));
                section(builder, "items.liquefied_abundance", itemLabel("liquefied_abundance"));
                section(builder, "items.midnight_lafite", itemLabel("midnight_lafite"));
            }
            case "aspects/boundless.toml" -> {
                section(
                        builder,
                        "travail",
                        "The Long Travail / 苦旅 — aspects/boundless.toml\n"
                                + "无垠主题\n"
                                + "Boundless theme");
                section(builder, "travail.malice", "苦旅恶意\n" + "The Long Travail: Malice");
                section(builder, "travail.witness", "苦旅见证\n" + "The Long Travail: Witness");
                section(
                        builder,
                        "travail.witness.phantom",
                        "无垠见证：幻翼检测与处死限制，奖励池见 pools/rewards.toml；全服发放上限见 general.toml。\n"
                                + "Boundless Witness: phantom detection and kill limits."
                                + " See pools/rewards.toml for rewards."
                                + " Server-wide delivery limits are in general.toml.");
            }
            case "aspects/deep_valley.toml" -> {
                section(
                        builder,
                        "travail",
                        "The Long Travail / 苦旅 — aspects/deep_valley.toml\n"
                                + "幽谷主题\n"
                                + "Deep Valley theme");
                section(builder, "travail.malice", "苦旅恶意\n" + "The Long Travail: Malice");
                section(
                        builder,
                        "travail.witness",
                        "苦旅见证。增益效果候选池见 pools/effects.toml。\n"
                                + "Witness. See pools/effects.toml for beneficial effects.");
                section(
                        builder,
                        "travail.visualDeprivation",
                        "幽谷施加视觉剥夺的持续时间。触发概率见 travail.malice，画面设置见 ../effects.toml。\n"
                                + "Duration applied by Deep Valley. See travail.malice for chance"
                                + " and ../effects.toml for visuals.");
                section(builder, "items", "幽谷主题物品\n" + "Deep Valley items");
                section(builder, "items.high_frequency_tremor", itemLabel("high_frequency_tremor"));
                section(builder, "items.azrael", itemLabel("azrael"));
                section(builder, "items.phosphophyllite", itemLabel("phosphophyllite"));
                section(builder, "items.canopy", itemLabel("treasure_beneath_the_canopy"));
                section(builder, "items.underground_velvet", itemLabel("underground_velvet"));
            }
            case "aspects/far_reach.toml" -> {
                section(
                        builder,
                        "travail",
                        "The Long Travail / 苦旅 — aspects/far_reach.toml\n"
                                + "穷遐主题\n"
                                + "Far Reach theme");
                section(builder, "travail.malice", "苦旅恶意\n" + "The Long Travail: Malice");
                section(
                        builder,
                        "travail.witness",
                        "苦旅见证。增益效果候选池见 pools/effects.toml。\n"
                                + "Witness. See pools/effects.toml for beneficial effects.");
                section(builder, "items", "穷遐主题物品\n" + "Far Reach items");
                section(
                        builder,
                        "items.babel.carrying",
                        "携带位置开关；须同时启用 general.toml 中 carrying 下对应位置的开关。\n"
                                + "Carrying locations; the matching switch under carrying in"
                                + " general.toml must also be enabled.");
                section(builder, "items.golden_age", itemLabel("golden_age"));
                section(builder, "items.icarus", itemLabel("icarus"));
            }
            case "aspects/flourishing.toml" -> {
                section(builder, "items.immortal_bud", itemLabel("immortal_bud"));
                section(
                        builder,
                        "travail",
                        "The Long Travail / 苦旅 — aspects/flourishing.toml\n"
                                + "繁茂主题\n"
                                + "Flourishing theme");
                section(builder, "travail.malice", "苦旅恶意\n" + "The Long Travail: Malice");
                section(builder, "travail.witness", "苦旅见证\n" + "The Long Travail: Witness");
                section(builder, "items", "繁茂主题物品\n" + "Flourishing items");
                section(builder, "items.spring_corner", itemLabel("spring_corner"));
                section(builder, "items.spring_corner.flowers", "花朵效果\n" + "Flower effects");
                section(builder, "items.affection", itemLabel("affection"));
            }
            case "aspects/underworld.toml" -> {
                section(
                        builder,
                        "travail",
                        "The Long Travail / 苦旅 — aspects/underworld.toml\n"
                                + "冥府主题\n"
                                + "Underworld theme");
                section(builder, "travail.malice", "苦旅恶意\n" + "The Long Travail: Malice");
                section(builder, "travail.witness", "苦旅见证\n" + "The Long Travail: Witness");
                section(builder, "items.relics.king", itemLabel("demon_king_of_the_sixth_heaven"));
                section(builder, "items.relics.banner", itemLabel("myriad_souls_banner"));
            }
            default -> throw new IllegalArgumentException("Unknown config file: " + file);
        }
        itemHeadings(builder, file);
    }

    private static void itemHeadings(ForgeConfigSpec.Builder builder, String file) {
        switch (file) {
            case "aspects/flourishing.toml" -> {
                section(builder, "items.mistletoe", itemLabel("mistletoe"));
                section(builder, "items.everlasting_flower", itemLabel("everlasting_flower"));
                section(builder, "items.moon_toad_pastry", itemLabel("moon_toad_pastry"));
            }
            case "aspects/abyss.toml" -> {
                section(builder, "items.sea_in_a_bottle", itemLabel("sea_in_a_bottle"));
                section(builder, "items.sea_salt_holiday", itemLabel("sea_salt_holiday"));
            }
            case "aspects/far_reach.toml" -> {
                section(builder, "items.don_quixote", itemLabel("don_quixote"));
                section(builder, "items.babel", itemLabel("tower_of_babel"));
                section(builder, "items.sun_chaser", itemLabel("sun_chaser"));
                section(builder, "items.prime_mover", itemLabel("prime_mover"));
                section(builder, "items.horizon_theory", itemLabel("horizon_theory"));
            }
            case "aspects/deep_valley.toml" -> {
                section(builder, "items.swordAndLantern", itemLabel("sword_and_lantern"));
                section(builder, "items.last_affairs", itemLabel("last_affairs"));
            }
            case "aspects/underworld.toml" -> {
                section(builder, "items.thousandYears", itemLabel("a_thousand_years_later"));
                section(builder, "items.book", itemLabel("book_of_the_dead"));
                section(builder, "items.kagotsurube", itemLabel("kagotsurube"));
                section(builder, "items.wuchang", itemLabel("wuchang"));
                section(builder, "items.living_flesh", itemLabel("living_flesh"));
            }
            case "aspects/boundless.toml" -> {
                section(builder, "items.boundless.dream", itemLabel("free_and_easy_wandering"));
                section(builder, "items.boundless.star", itemLabel("star_voice"));
                section(builder, "items.boundless.prince", itemLabel("little_prince"));
                section(builder, "items.boundless.lorentz", itemLabel("lorentz_fantasy"));
                section(builder, "items.boundless.delay", itemLabel("lords_delay"));
                section(builder, "items.holy_fool", itemLabel("holy_fool"));
            }
            default -> {}
        }
    }

    private static void section(ForgeConfigSpec.Builder builder, String path, String comment) {
        if (comment.startsWith("The Long Travail /")) {
            String directory = path.equals("travail") ? "上一级" : "同目录";
            String relative = path.equals("travail") ? "../" : "";
            comment +=
                    "\n填写说明："
                            + directory
                            + "“配置说明.txt”。\nEditing help: "
                            + relative
                            + "Configuration Guide.txt.";
        }
        builder.comment(comment).push(path).pop(path.split("\\.").length);
    }

    public static String carrying(String area) {
        return switch (area) {
            case "inventory" -> "启用主背包与快捷栏检测。\nEnable main inventory and hotbar checks.";
            case "offhand" -> "启用副手检测。\nEnable offhand checks.";
            case "armor" ->
                    "启用四个原版盔甲槽检测；不会赋予物品装备权限。\n"
                            + "Enable checks in the four vanilla armor slots; does not grant equipment"
                            + " permission.";
            case "enderChest" -> "启用末影箱检测。\nEnable ender chest checks.";
            case "curios" ->
                    "启用 Curios 装备槽检测，不包括外观槽。\n"
                            + "Enable equipped Curios slot checks, excluding cosmetic slots.";
            case "externalInventoryTick" ->
                    "启用外部容器的携带检测，须容器提供携带接口或模拟物品栏更新。\n"
                            + "Enable carrying detection through external providers or simulated inventory"
                            + " updates.";
            default -> throw new IllegalArgumentException(area);
        };
    }

    private static String guide(String language) {
        String resource =
                "/assets/the_long_travail/config/configuration-guide." + language + ".txt";
        try (var input = ConfigFilesDescription.class.getResourceAsStream(resource)) {
            if (input == null)
                throw new IllegalStateException("Missing configuration guide: " + resource);
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException failure) {
            throw new java.io.UncheckedIOException("Cannot read " + resource, failure);
        }
    }

    private ConfigFilesDescription() {}
}
