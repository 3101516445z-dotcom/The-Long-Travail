package com.thelongtravail.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public enum Ability {
    healPenalty("flourishing.malice.healPenalty", "枝叶秋深时", "降低受到的治疗量", "Reduce healing received."),
    incomingDamage(
            "flourishing.malice.incomingDamage",
            "枝叶秋深时",
            "生命值高于门槛时提高受到的伤害",
            "Increase damage taken above the health threshold."),
    exhaustion(
            "flourishing.malice.exhaustion",
            "饥肠辘辘",
            "加快饥饿值和饱和度消耗",
            "Increase hunger and saturation consumption."),
    food("flourishing.malice.food", "饥肠辘辘", "降低补充的饥饿值和饱和度", "Reduce food and saturation restored."),
    healthGrowth(
            "flourishing.witness.healthGrowth",
            "不老春",
            "随探索群系数量增加最大生命值",
            "Gain maximum health as more biomes are discovered."),
    healGrowth(
            "flourishing.witness.healGrowth",
            "不老春",
            "随探索群系数量提高受到的治疗量",
            "Increase healing received as more biomes are discovered."),
    sprint("flourishing.witness.sprint", "回味无穷", "低饥饿值时仍可疾跑", "Allow sprinting at low hunger."),
    starvation(
            "flourishing.witness.starvation",
            "回味无穷",
            "免疫饥饿伤害",
            "Grant immunity to starvation damage."),
    erosion(
            "abyss.malice.erosion",
            "冥河招来",
            "身处流体时周期性受到真实伤害",
            "Periodically take true damage while in fluid."),
    environmentDamage(
            "abyss.malice.environmentDamage",
            "冥河招来",
            "提高受到的窒息、挤压、溺水和冻结伤害",
            "Increase damage taken from suffocation, cramming, drowning and freezing."),
    mining("abyss.malice.mining", "弱水三千", "降低挖掘速度", "Reduce mining speed."),
    charge("abyss.malice.charge", "弱水三千", "降低攻击蓄力速度", "Slow attack charging."),
    fluidImmunity(
            "abyss.witness.fluidImmunity",
            "借水扬波",
            "身处流体内受击时有概率免除伤害",
            "Taking a hit while in fluid has a chance to negate the damage."),
    environmentImmunity(
            "abyss.witness.environmentImmunity",
            "借水扬波",
            "免疫窒息、挤压、溺水和冻结伤害",
            "Grant immunity to suffocation, cramming, drowning and freezing."),
    fishing("abyss.witness.fishing", "龙王庙", "钓鱼时有概率获得额外战利品", "Fishing can grant extra loot."),
    aquatic(
            "abyss.witness.aquatic",
            "龙王庙",
            "击杀水生生物时有概率获得额外战利品",
            "Killing aquatic creatures can grant extra loot."),
    hitFrames(
            "far_reach.malice.hitFrames",
            "原形毕露",
            "受击时有概率清除自身原版无敌帧",
            "Taking a hit can clear your vanilla hurt cooldown."),
    hitBuff(
            "far_reach.malice.hitBuff",
            "原形毕露",
            "受击时随机清除自身一个增益",
            "Taking a hit can remove one random beneficial effect from you."),
    hitAll(
            "far_reach.malice.hitAll",
            "原形毕露",
            "受击时有概率清除自身全部增益",
            "Taking a hit can remove all your beneficial effects."),
    targetHatredFire(
            "far_reach.malice.targetHatredFire",
            "睚眦必报",
            "造成伤害时使目标获得恨火",
            "Grant Hatred Fire to damaged targets."),
    attackBuff(
            "far_reach.malice.attackBuff",
            "睚眦必报",
            "造成伤害时有概率清除自身一个增益",
            "Dealing damage can remove one of your beneficial effects."),
    boostBuff(
            "far_reach.witness.boostBuff",
            "天衣无缝",
            "提高新获得的增益等级",
            "Raise the level of newly gained beneficial effects."),
    cleanse(
            "far_reach.witness.cleanse",
            "天衣无缝",
            "定期清除自身减益",
            "Periodically remove a harmful effect from yourself."),
    armorFloor(
            "far_reach.witness.armorFloor",
            "向死而生",
            "低生命值时为护甲和护甲韧性提供保底",
            "Set minimum armor and armor toughness at low health."),
    stance(
            "far_reach.witness.stance",
            "向死而生",
            "按实际损失的生命值获得死斗架势",
            "Gain Last Stand based on health lost."),
    helmetWear(
            "deep_valley.malice.helmetWear",
            "非礼勿视",
            "提高头部装备的基础耐久消耗",
            "Increase the durability cost of equipped headgear."),
    visual(
            "deep_valley.malice.visual",
            "非礼勿视",
            "受击时有概率获得视觉剥夺",
            "Taking a hit can cause Visual Deprivation."),
    stiff("deep_valley.malice.stiff", "生杀予夺", "造成伤害时自身有概率僵硬", "Dealing damage can make you Stiff."),
    attackFrames(
            "deep_valley.malice.attackFrames",
            "生杀予夺",
            "造成伤害时有概率清除自身原版无敌帧",
            "Dealing damage can clear your vanilla hurt cooldown."),
    vision(
            "deep_valley.witness.vision",
            "识无垢",
            "免疫黑暗与失明",
            "Grant immunity to Darkness and Blindness."),
    underground(
            "deep_valley.witness.underground",
            "识无垢",
            "在指定高度以下加速并可自由穿过蜘蛛网",
            "Move faster and pass through cobwebs below the configured height."),
    swiftness(
            "deep_valley.witness.swiftness",
            "除恶务尽",
            "造成伤害时获得迅捷",
            "Gain Speed when dealing damage."),
    randomBuff(
            "deep_valley.witness.randomBuff",
            "除恶务尽",
            "造成伤害时获得随机增益",
            "Gain a random beneficial effect when dealing damage."),
    outgoingDamage("underworld.malice.outgoingDamage", "诳默", "降低造成的伤害", "Reduce damage dealt."),
    experience("underworld.malice.experience", "诳默", "限制经验等级上限", "Cap experience levels."),
    heatHealing(
            "underworld.malice.heatHealing",
            "狂烈之阵",
            "受阳炎侵蚀、燃烧、接触火焰或岩浆块、身处岩浆时阻止正常治疗",
            "Prevent normal healing while affected by Solar Flame Erosion, burning or in contact with fire, magma blocks or lava."),
    heatBuff(
            "underworld.malice.heatBuff",
            "狂烈之阵",
            "受阳炎侵蚀、燃烧、接触火焰或岩浆块、身处岩浆时定期清除一个自身增益",
            "Periodically remove a beneficial effect while affected by Solar Flame Erosion, burning or in contact with fire, magma blocks or lava."),
    fortune("underworld.witness.fortune", "招财进宝", "提高时运等级", "Raise Fortune levels."),
    looting("underworld.witness.looting", "招财进宝", "提高抢夺等级", "Raise Looting levels."),
    anvil("underworld.witness.anvil", "地官赐福", "限制铁砧消耗的经验等级", "Cap anvil level costs."),
    slots("underworld.witness.slots", "地官赐福", "增加通用饰品槽位", "Add universal accessory slots."),
    flightDamage(
            "boundless.malice.flightDamage",
            "慈悲为怀",
            "飞行或鞘翅飞行时禁止造成伤害",
            "Prevent dealing damage while flying or gliding."),
    hitCap(
            "boundless.malice.hitCap",
            "慈悲为怀",
            "限制非处决伤害的单次伤害上限",
            "Cap damage per hit, except executions."),
    altitude(
            "boundless.malice.altitude",
            "且慢行",
            "高空移动减速，包括飞行与鞘翅飞行",
            "Slow movement at high altitude, including flight and gliding."),
    movingArmor(
            "boundless.malice.movingArmor",
            "且慢行",
            "疾跑、飞行或鞘翅飞行时降低护甲减伤效果",
            "Reduce protection from armor while sprinting, flying or gliding."),
    ward(
            "boundless.witness.ward",
            "无我",
            "摧毁三格内非自身或友方的弹射物，已插入方块的箭矢和三叉戟除外",
            "Destroy nearby projectiles within three blocks except your own, allied projectiles, and arrows or tridents embedded in blocks."),
    frames(
            "boundless.witness.frames",
            "无我",
            "延长原版无敌帧的有效时长",
            "Extend the effective duration of the vanilla hurt cooldown."),
    phantoms(
            "boundless.witness.phantoms",
            "皆杀",
            "定期击杀附近幻翼并获得额外战利品",
            "Periodically kill nearby phantoms and grant extra loot."),
    endBonus("boundless.witness.endBonus", "皆杀", "身处末地时提高伤害", "Increase damage dealt in the End.");

    private final String path;
    private final String group;
    private final String description;
    private final String englishDescription;
    private ForgeConfigSpec.BooleanValue toggle;

    Ability(String path, String group, String description, String englishDescription) {
        this.path = path;
        this.group = group;
        this.description = description;
        this.englishDescription = englishDescription;
    }

    static void define(ForgeConfigSpec.Builder builder) {
        Ability[] abilities = values();
        for (int index = 0; index < abilities.length; index++) {
            Ability ability = abilities[index];
            String number = String.format(Locale.ROOT, "%02d", index + 1);
            ability.toggle =
                    builder.comment(
                                    number + " · " + ability.group + " · " + ability.description,
                                    number + " · " + ability.englishDescription)
                            .define(ability.path, true);
        }
    }

    public static List<String> configOrder(List<String> section) {
        String prefix = section.isEmpty() ? "" : String.join(".", section) + ".";
        return Arrays.stream(values())
                .map(ability -> ability.path)
                .filter(path -> path.startsWith(prefix))
                .map(path -> path.substring(prefix.length()))
                .map(path -> path.split("\\.", 2)[0])
                .distinct()
                .toList();
    }

    public static void appendSettings(java.util.Map<String, Double> settings) {
        for (Ability ability : values()) settings.put(ability.path, ability.enabled() ? 1.0 : 0.0);
    }

    public boolean enabled(boolean clientSide) {
        return clientSide
                ? com.thelongtravail.network.TooltipConfigSync.decimal(path, enabled() ? 1 : 0) != 0
                : enabled();
    }

    public boolean enabled() {
        return toggle.get();
    }
}
