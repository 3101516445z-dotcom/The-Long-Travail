package com.thelongtravail.item;

import com.thelongtravail.config.Ability;
import com.thelongtravail.TravailAspect;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.equipment.DiaryEquipmentRules;
import com.thelongtravail.equipment.TravailCurios;
import com.thelongtravail.journey.LongTravailData;
import com.thelongtravail.network.JourneySync;
import com.thelongtravail.network.TooltipConfigSync;
import com.thelongtravail.runtime.attributes.FlourishingBonus;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;
import java.util.Locale;

public class LongTravailItem extends Item implements ICurioItem {
    public LongTravailItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return DiaryEquipmentRules.canEquip(slotContext.identifier());
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return false;
    }

    @Override
    public boolean canRightClickEquip(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canUnequip(SlotContext slotContext, ItemStack stack) {
        return DiaryEquipmentRules.canUnequip(slotContext.entity(), stack);
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        if (slotContext.entity() instanceof Player player)
            com.thelongtravail.runtime.attributes.AltitudePenalty.forget(player);
        if (slotContext.entity() instanceof ServerPlayer player) {
            if (!LongTravailData.tryInitialize(stack, player))
                player.displayClientMessage(
                        com.thelongtravail.text.ActionMessages.text(
                                "message.the_long_travail.journey.invalid_pool"),
                        true);
            com.thelongtravail.runtime.player.TravailPlayerMaintenance.updateExtraSlots(
                    player, stack);
        }
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        if (slotContext.entity() instanceof Player player)
            com.thelongtravail.runtime.attributes.AltitudePenalty.forget(player);
        // Curios 在 NBT 变化时也会调用此方法，包括攻击冷却时间戳更新。
        // 替换日记由 onEquip 校正，只有真正卸下时才清理槽位。
        if (slotContext.entity() instanceof ServerPlayer player && !newStack.is(this)) {
            com.thelongtravail.farreach.WitnessAbsorption.reclaim(player);
            TravailCurios.syncExtraSlots(player, 0);
        }
    }

    @Override
    public ICurio.DropRule getDropRule(
            SlotContext slotContext,
            DamageSource source,
            int lootingLevel,
            boolean recentlyHit,
            ItemStack stack) {
        return ICurio.DropRule.ALWAYS_KEEP;
    }

    @Override
    public int getFortuneLevel(
            SlotContext slotContext,
            net.minecraft.world.level.storage.loot.LootContext lootContext,
            ItemStack stack) {
        return LongTravailData.hasWitness(stack, TravailAspect.UNDERWORLD)
                        && Ability.fortune.enabled()
                ? TravailConfig.UNDERWORLD_FORTUNE_BONUS.get()
                : 0;
    }

    @Override
    public int getLootingLevel(
            SlotContext slotContext,
            DamageSource source,
            net.minecraft.world.entity.LivingEntity target,
            int baseLooting,
            ItemStack stack) {
        return LongTravailData.hasWitness(stack, TravailAspect.UNDERWORLD)
                        && Ability.looting.enabled()
                ? TravailConfig.UNDERWORLD_LOOTING_BONUS.get()
                : 0;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return com.thelongtravail.compat.quark.DiaryRunes.foil(stack);
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withStyle(NameColoring::travailStyle);
    }

    @Override
    public List<Component> getSlotsTooltip(List<Component> tooltip, ItemStack stack) {
        return List.of();
    }

    @Override
    public List<Component> getAttributesTooltip(List<Component> tooltip, ItemStack stack) {
        return List.of();
    }

    @Override
    public List<Component> getTagsTooltip(List<Component> tooltip, ItemStack stack) {
        return List.of();
    }

    @Override
    public void appendHoverText(
            ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(
                Component.translatable("curios.tooltip.slot")
                        .append(" ")
                        .withStyle(ChatFormatting.GOLD)
                        .append(
                                Component.translatable("gui.the_long_travail.diary.title")
                                        .withStyle(ChatFormatting.YELLOW)));
        tooltip.add(Component.empty());
        for (int index = 0; index < 10; index++)
            tooltip.add(
                    Component.translatable(
                                    "tooltip.the_long_travail.dialogue." + index,
                                    Component.translatable("text.the_long_travail.traveler"))
                            .withStyle(style -> style.withColor(0xBC995E)));
        tooltip.add(Component.empty());
        tooltip.add(
                Component.translatable(
                                "tooltip.the_long_travail.open_diary",
                                Component.keybind("key.the_long_travail.open_diary")
                                        .withStyle(
                                                style ->
                                                        style.withColor(
                                                                com.thelongtravail.text.TooltipStyle
                                                                        .ACCENT_COLOR)))
                        .withStyle(
                                style ->
                                        style.withColor(
                                                com.thelongtravail.text.TooltipStyle.BODY_COLOR)));
        boolean witnessed = DiaryEquipmentRules.hasAllWitnesses(stack);
        int bodyColor = witnessed ? 0x809FB5 : 0xB87568;
        String state = witnessed ? "complete" : "bound";
        for (int index = 0; index < 2; index++) {
            String key = "tooltip.the_long_travail.binding." + state + "." + index;
            tooltip.add(
                    Component.translatable(key, Component.translatable(key + ".accent"))
                            .withStyle(style -> style.withColor(bodyColor)));
        }
    }

    private static int healthBiomeStep() {
        return i("flourishing.biomesPerHealthStep", TravailConfig.BIOMES_PER_HEALTH_STEP.get());
    }

    public static Component flourishingProgress() {
        int count = JourneySync.biomeCount();
        if (count < 0)
            return Component.translatable("tooltip.the_long_travail.flourishing.progress_pending");
        double bonus =
                FlourishingBonus.healing(
                        count,
                        i(
                                "flourishing.biomesPerHealingStep",
                                TravailConfig.BIOMES_PER_HEALING_STEP.get()),
                        d(
                                "flourishing.healingBonusPerStep",
                                TravailConfig.HEALING_BONUS_PER_STEP.get()),
                        i("flourishing.maxHealingBonus", TravailConfig.MAX_HEALING_BONUS.get()));
        return Component.translatable(
                Ability.healthGrowth.enabled(true)
                        ? (Ability.healGrowth.enabled(true)
                                ? "tooltip.the_long_travail.flourishing.progress"
                                : "tooltip.the_long_travail.flourishing.progress.health")
                        : "tooltip.the_long_travail.flourishing.progress.healing",
                count,
                percent(bonus),
                FlourishingBonus.extraHealth(count, healthBiomeStep()));
    }

    public static Component aspectEffect(TravailAspect aspect, boolean completed) {
        return switch (aspect) {
            case FLOURISHING ->
                    completed
                            ? AbilityText.render(
                                    AbilityText.agelessSpring,
                                    AbilityText.lingeringTaste,
                                    "tooltip.the_long_travail.flourishing.witness.effect",
                                    percent(
                                            d(
                                                    "flourishing.healingBonusPerStep",
                                                    TravailConfig.HEALING_BONUS_PER_STEP.get())),
                                    i(
                                            "flourishing.biomesPerHealingStep",
                                            TravailConfig.BIOMES_PER_HEALING_STEP.get()),
                                    healthBiomeStep())
                            : AbilityText.render(
                                    AbilityText.autumn,
                                    AbilityText.hunger,
                                    "tooltip.the_long_travail.flourishing.malice.effect",
                                    percent(
                                            d(
                                                    "flourishing.healingReduction",
                                                    TravailConfig.FLOURISHING_HEALING_REDUCTION
                                                            .get())),
                                    percent(
                                            d(
                                                    "flourishing.healthThreshold",
                                                    TravailConfig.FLOURISHING_HEALTH_THRESHOLD
                                                            .get())),
                                    number(
                                            d(
                                                    "flourishing.damageMultiplier",
                                                    TravailConfig.FLOURISHING_DAMAGE_MULTIPLIER
                                                            .get())),
                                    percent(
                                            d(
                                                    "flourishing.exhaustionIncrease",
                                                    TravailConfig.FLOURISHING_EXHAUSTION_INCREASE
                                                            .get())),
                                    percent(
                                            d(
                                                    "flourishing.foodRecoveryReduction",
                                                    TravailConfig
                                                            .FLOURISHING_FOOD_RECOVERY_REDUCTION
                                                            .get())));
            case ABYSS ->
                    completed
                            ? AbilityText.render(
                                    AbilityText.raiseWaters,
                                    AbilityText.dragonTemple,
                                    "tooltip.the_long_travail.abyss.witness.effect",
                                    percent(
                                            d(
                                                    "abyss.cancelChance",
                                                    TravailConfig.ABYSS_CANCEL_CHANCE.get())),
                                    percent(
                                            d(
                                                    "abyss.fishingItemChance",
                                                    TravailConfig.FISH_SPECIAL_CHANCE.get())),
                                    percent(
                                            d(
                                                    "abyss.aquaticKillChance",
                                                    TravailConfig.AQUATIC_KILL_CHANCE.get())))
                            : AbilityText.render(
                                    AbilityText.styx,
                                    AbilityText.weakWater,
                                    "tooltip.the_long_travail.abyss.malice.effect",
                                    number(
                                            d(
                                                    "abyss.fluidDamage",
                                                    TravailConfig.ABYSS_FLUID_DAMAGE.get())),
                                    number(
                                            d(
                                                    "abyss.fluidInterval",
                                                    TravailConfig.ABYSS_FLUID_INTERVAL_SECONDS
                                                            .get())),
                                    percent(
                                            d(
                                                    "abyss.miningReduction",
                                                    TravailConfig.ABYSS_MINING_REDUCTION.get())),
                                    number(
                                            d(
                                                    "abyss.environmentMultiplier",
                                                    TravailConfig.ABYSS_ENVIRONMENT_MULTIPLIER
                                                            .get())),
                                    percent(
                                            d(
                                                    "abyss.attackChargeReduction",
                                                    TravailConfig.ABYSS_CHARGE_REDUCTION.get())));
            case FAR_REACH ->
                    completed
                            ? AbilityText.render(
                                    AbilityText.seamless,
                                    AbilityText.defiance,
                                    "tooltip.the_long_travail.far_reach.witness.effect",
                                    i(
                                            "farReach.levelBonus",
                                            TravailConfig.FAR_WITNESS_LEVEL_BONUS.get()),
                                    number(
                                            d(
                                                    "farReach.interval",
                                                    TravailConfig.FAR_WITNESS_INTERVAL_SECONDS
                                                            .get())),
                                    i(
                                            "farReach.actionCount",
                                            TravailConfig.FAR_WITNESS_ACTION_COUNT.get()),
                                    percent(
                                            d(
                                                    "farReach.absorptionRatio",
                                                    TravailConfig.FAR_WITNESS_ABSORPTION_RATIO
                                                            .get())),
                                    percent(
                                            d(
                                                    "farReach.armorHealthThreshold",
                                                    TravailConfig.FAR_ARMOR_HEALTH_THRESHOLD
                                                            .get())),
                                    number(
                                            d(
                                                    "farReach.armorFloor",
                                                    TravailConfig.FAR_ARMOR_FLOOR.get())),
                                    number(
                                            d(
                                                    "farReach.toughnessFloor",
                                                    TravailConfig.FAR_TOUGHNESS_FLOOR.get())))
                            : AbilityText.render(
                                    AbilityText.trueForm,
                                    AbilityText.retaliation,
                                    "tooltip.the_long_travail.far_reach.malice.effect"
                                            + (com.thelongtravail.network.TooltipConfigSync
                                                            .receivedMaliceRequiresHealthLoss()
                                                    ? ".health_loss"
                                                    : ""),
                                    percent(
                                            d(
                                                    "farReach.clearAllChance",
                                                    TravailConfig.FAR_ALL_CLEAR_CHANCE.get())),
                                    percent(
                                            d(
                                                    "farReach.attackClearChance",
                                                    TravailConfig.FAR_ATTACK_CLEAR_CHANCE.get())),
                                    number(
                                            d(
                                                    "farReach.attackCooldown",
                                                    TravailConfig.FAR_ATTACK_COOLDOWN_SECONDS
                                                            .get())),
                                    percent(
                                            d(
                                                    "farReach.hurtCooldownClearChanceOnHit",
                                                    TravailConfig.FAR_HIT_HURT_COOLDOWN_CLEAR_CHANCE
                                                            .get())),
                                    percent(
                                            d(
                                                    "farReach.hurtCooldownClearChanceOnAttack",
                                                    TravailConfig
                                                            .FAR_ATTACK_HURT_COOLDOWN_CLEAR_CHANCE
                                                            .get())));
            case DEEP_VALLEY ->
                    completed
                            ? AbilityText.render(
                                    AbilityText.unclouded,
                                    AbilityText.uprootEvil,
                                    "tooltip.the_long_travail.deep_valley.witness.effect",
                                    effectLevel(
                                            i(
                                                    "deepValley.swiftnessLevel",
                                                    TravailConfig.VALLEY_SWIFTNESS_LEVEL.get())),
                                    number(
                                            d(
                                                    "deepValley.swiftnessDuration",
                                                    TravailConfig.VALLEY_SWIFTNESS_DURATION_SECONDS
                                                            .get())),
                                    i(
                                            "deepValley.randomEffectCount",
                                            TravailConfig.VALLEY_RANDOM_EFFECT_COUNT.get()),
                                    number(
                                            d(
                                                    "deepValley.randomEffectDuration",
                                                    TravailConfig
                                                            .VALLEY_RANDOM_EFFECT_DURATION_SECONDS
                                                            .get())),
                                    number(
                                            d(
                                                    "deepValley.swiftnessCooldown",
                                                    TravailConfig.VALLEY_SWIFTNESS_COOLDOWN_SECONDS
                                                            .get())),
                                    number(
                                            d(
                                                    "deepValley.randomEffectCooldown",
                                                    TravailConfig
                                                            .VALLEY_RANDOM_EFFECT_COOLDOWN_SECONDS
                                                            .get())),
                                    number(
                                            d(
                                                    "deepValley.undergroundHeightThreshold",
                                                    TravailConfig.VALLEY_HEIGHT.get())),
                                    percent(
                                            d(
                                                    "deepValley.undergroundSpeedBonus",
                                                    TravailConfig.VALLEY_SPEED.get())))
                            : AbilityText.render(
                                    AbilityText.avertedEyes,
                                    AbilityText.lifeAndDeath,
                                    "tooltip.the_long_travail.deep_valley.malice.effect"
                                            + (com.thelongtravail.network.TooltipConfigSync
                                                            .receivedMaliceRequiresHealthLoss()
                                                    ? ".health_loss"
                                                    : ""),
                                    percent(
                                            d(
                                                    "deepValley.visualDeprivationChance",
                                                    TravailConfig.VALLEY_VISUAL_DEPRIVATION_CHANCE
                                                            .get())),
                                    number(
                                            d(
                                                    "deepValley.visualDeprivationDuration",
                                                    TravailConfig
                                                            .VALLEY_VISUAL_DEPRIVATION_DURATION_SECONDS
                                                            .get())),
                                    percent(
                                            d(
                                                    "deepValley.stiffChance",
                                                    TravailConfig.VALLEY_STIFF_CHANCE.get())),
                                    number(
                                            d(
                                                    "deepValley.stiffDuration",
                                                    TravailConfig.VALLEY_STIFF_DURATION_SECONDS
                                                            .get())),
                                    number(
                                            d(
                                                    "deepValley.invisibilitySeconds",
                                                    TravailConfig.VALLEY_INVISIBILITY_SECONDS
                                                            .get())),
                                    percent(
                                            d(
                                                    "deepValley.damageAbsorptionRatio",
                                                    TravailConfig.VALLEY_DAMAGE_ABSORPTION_RATIO
                                                            .get())));
            case UNDERWORLD ->
                    completed
                            ? AbilityText.render(
                                    AbilityText.fortuneAndTreasure,
                                    AbilityText.earthOfficial,
                                    "tooltip.the_long_travail.underworld.witness.effect",
                                    i(
                                            "underworld.anvilCap",
                                            TravailConfig.UNDERWORLD_ANVIL_LEVEL_CAP.get()),
                                    i(
                                            "underworld.fortuneBonus",
                                            TravailConfig.UNDERWORLD_FORTUNE_BONUS.get()),
                                    i(
                                            "underworld.lootingBonus",
                                            TravailConfig.UNDERWORLD_LOOTING_BONUS.get()),
                                    i(
                                            "underworld.extraSlots",
                                            TravailConfig.UNDERWORLD_EXTRA_CURIO_SLOTS.get()))
                            : AbilityText.render(
                                    AbilityText.deceit,
                                    AbilityText.ragingFlame,
                                    "tooltip.the_long_travail.underworld.malice.effect",
                                    percent(
                                            d(
                                                    "underworld.damageReduction",
                                                    TravailConfig.UNDERWORLD_DAMAGE_REDUCTION
                                                            .get())),
                                    i(
                                            "underworld.experienceCap",
                                            TravailConfig.UNDERWORLD_EXPERIENCE_LEVEL_CAP.get()),
                                    number(
                                            d(
                                                    "underworld.environmentClearInterval",
                                                    TravailConfig
                                                            .UNDERWORLD_ENVIRONMENT_CLEAR_INTERVAL_SECONDS
                                                            .get())));
            case BOUNDLESS ->
                    completed
                            ? AbilityText.render(
                                    AbilityText.noSelf,
                                    AbilityText.slayAll,
                                    "tooltip.the_long_travail.boundless.witness.effect",
                                    i("boundless.phantomRange", TravailConfig.PHANTOM_RANGE.get()),
                                    number(
                                            d(
                                                    "boundless.phantomInterval",
                                                    TravailConfig.PHANTOM_CHECK_INTERVAL_SECONDS
                                                            .get())),
                                    percent(
                                            d(
                                                    "boundless.hurtCooldownBonus",
                                                    TravailConfig.BOUNDLESS_COOLDOWN.get())),
                                    percent(
                                            d(
                                                    "boundless.endDamageBonus",
                                                    TravailConfig.BOUNDLESS_END.get())))
                            : AbilityText.render(
                                    AbilityText.mercy,
                                    AbilityText.slowPace,
                                    "tooltip.the_long_travail.boundless.malice.effect",
                                    number(
                                            d(
                                                    "boundless.heightThreshold",
                                                    TravailConfig.BOUNDLESS_HEIGHT_THRESHOLD
                                                            .get())),
                                    percent(
                                            d(
                                                    "boundless.speedReduction",
                                                    TravailConfig.BOUNDLESS_SPEED_REDUCTION.get())),
                                    percent(
                                            d(
                                                    "boundless.damageCapRatio",
                                                    TravailConfig.BOUNDLESS_CAP.get())),
                                    percent(
                                            d(
                                                    "boundless.armorReduction",
                                                    TravailConfig.BOUNDLESS_ARMOR.get())));
        };
    }

    private static double d(String key, double fallback) {
        return TooltipConfigSync.decimal(key, fallback);
    }

    private static int i(String key, int fallback) {
        return TooltipConfigSync.integer(key, fallback);
    }

    private static String effectLevel(int level) {
        String[] roman = {"", "Ⅰ", "Ⅱ", "Ⅲ", "Ⅳ", "Ⅴ", "Ⅵ", "Ⅶ", "Ⅷ", "Ⅸ", "Ⅹ"};
        return level > 0 && level < roman.length ? roman[level] : Integer.toString(level);
    }

    private static String percent(double fraction) {
        return number(fraction * 100.0D) + "%";
    }

    public static String witnessAbsorptionCap() {
        return number(d("farReach.absorptionCap", TravailConfig.FAR_WITNESS_ABSORPTION_CAP.get()));
    }

    private static String number(double value) {
        if (value >= 0x1.0p63) return String.format(Locale.ROOT, "%.4g", value);
        if (value == Math.rint(value)) return Long.toString((long) value);
        String formatted = String.format(Locale.ROOT, "%.4f", value);
        return formatted.replaceAll("0+$", "").replaceAll("\\.$", "");
    }
}
