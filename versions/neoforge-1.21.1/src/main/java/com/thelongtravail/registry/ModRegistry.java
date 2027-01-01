package com.thelongtravail.registry;

import com.thelongtravail.effect.EffectAttributes;
import com.thelongtravail.TheLongTravail;
import com.thelongtravail.TravailAspect;
import com.thelongtravail.abyss.abundance.LiquefiedAbundanceRecipe;
import com.thelongtravail.effect.StiffEffect;
import com.thelongtravail.effect.VisualDeprivationEffect;
import com.thelongtravail.entity.WayguideEntity;
import com.thelongtravail.flourishing.newworld.NewWorldProjectile;
import com.thelongtravail.item.ColoringItem;
import com.thelongtravail.item.HolyFoolItem;
import com.thelongtravail.item.HomecomingItem;
import com.thelongtravail.item.HorizonTheoryItem;
import com.thelongtravail.item.LastAffairsItem;
import com.thelongtravail.item.LongTravailItem;
import com.thelongtravail.item.RenewalItem;
import com.thelongtravail.item.RevelationStoneItem;
import com.thelongtravail.item.SeaBottleItem;
import com.thelongtravail.item.ThemedFoodItem;
import com.thelongtravail.item.WayguideItem;
import com.thelongtravail.menu.ColoringMenu;
import com.thelongtravail.valley.canopy.CanopyBlock;
import com.thelongtravail.valley.canopy.CanopyBlockEntity;
import com.thelongtravail.valley.canopy.CanopyItem;
import net.minecraft.world.level.block.entity.BlockEntityType;
import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRegistry {
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, TheLongTravail.MODID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, TheLongTravail.MODID);
    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, TheLongTravail.MODID);
    private static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, TheLongTravail.MODID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TheLongTravail.MODID);

    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, TheLongTravail.MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<ColoringMenu>> COLORING_MENU =
            MENUS.register(
                    "coloring",
                    () -> new MenuType<>(ColoringMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<Item, Item> MOON_TOAD_PASTRY =
            themeItem("moon_toad_pastry", () -> new ThemedFoodItem(false));
    public static final DeferredHolder<Item, Item> SEA_IN_A_BOTTLE =
            themeItem("sea_in_a_bottle", () -> new SeaBottleItem());
    public static final DeferredHolder<Item, Item> SEA_SALT_HOLIDAY =
            themeItem("sea_salt_holiday", com.thelongtravail.item.SeaSaltHolidayItem::new);
    public static final DeferredHolder<Item, Item> HORIZON_THEORY =
            themeItem("horizon_theory", () -> new HorizonTheoryItem());
    public static final DeferredHolder<Item, Item> LAST_AFFAIRS =
            themeItem("last_affairs", () -> new LastAffairsItem());
    public static final DeferredHolder<Item, Item> LIVING_FLESH =
            themeItem("living_flesh", () -> new ThemedFoodItem(true));
    public static final DeferredHolder<Item, Item> HOLY_FOOL =
            themeItem("holy_fool", () -> new HolyFoolItem());

    public static final DeferredHolder<Item, Item> LORDS_DELAY =
            themeItem("lords_delay", com.thelongtravail.boundless.delay.LordsDelayItem::create);
    public static final DeferredHolder<Item, Item> ANCIENT_STRANGE_TALES =
            themeItem(
                    "ancient_strange_tales", com.thelongtravail.item.AncientStrangeTalesItem::new);

    public static final DeferredHolder<Item, Item> COLORING =
            ITEMS.register("coloring", ColoringItem::new);

    public static final DeferredHolder<Item, Item> LONG_TRAVAIL =
            ITEMS.register("the_long_travail", LongTravailItem::new);
    public static final DeferredHolder<Item, Item> RENEWAL = ITEMS.register("renewal", RenewalItem::new);
    public static final DeferredHolder<Item, Item> HOMECOMING =
            ITEMS.register("homecoming", HomecomingItem::new);
    public static final DeferredHolder<Item, Item> WAYGUIDE =
            ITEMS.register("wayguide", WayguideItem::new);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TheLongTravail.MODID);
    public static final Supplier<CanopyBlock> CANOPY;
    public static final Supplier<BlockEntityType<CanopyBlockEntity>> CANOPY_ENTITY;

    static {
        if (com.thelongtravail.config.ItemRegistrationConfig.enabled(CanopyBlock.ID)) {
            CANOPY = BLOCKS.register(CanopyBlock.ID, CanopyBlock::new);
            CANOPY_ENTITY = BLOCK_ENTITIES.register(CanopyBlock.ID, () ->
                    BlockEntityType.Builder.of(CanopyBlockEntity::new, CANOPY.get()).build(null));
        } else {
            CANOPY = null;
            CANOPY_ENTITY = null;
        }
    }

    public static final DeferredHolder<Item, Item> SPRING_CORNER =
            themeItem(
                    "spring_corner",
                    () -> new com.thelongtravail.item.FlourishingAccessoryItem(true));
    public static final DeferredHolder<Item, Item> MISTLETOE =
            themeItem("mistletoe", com.thelongtravail.item.MistletoeItem::new);
    public static final DeferredHolder<Item, Item> EVERLASTING_FLOWER =
            themeItem("everlasting_flower", com.thelongtravail.item.EverlastingFlowerItem::new);
    public static final DeferredHolder<Item, Item> IMMORTAL_BUD =
            themeItem("immortal_bud", com.thelongtravail.item.ImmortalBudItem::new);
    public static final DeferredHolder<Item, Item> FROM_THE_NEW_WORLD =
            themeItem("from_the_new_world", com.thelongtravail.flourishing.newworld.NewWorldItem::new);
    public static final DeferredHolder<MobEffect, MobEffect> SEA_SALT_EROSION =
            EFFECTS.register("sea_salt_erosion", com.thelongtravail.abyss.holiday.HolidayEffects::erosion);
    public static final DeferredHolder<MobEffect, MobEffect> HOLIDAY_CARNIVAL =
            EFFECTS.register(
                    "holiday_carnival",
                    () -> new com.thelongtravail.effect.FixedCombatEffect(
                            net.minecraft.world.effect.MobEffectCategory.BENEFICIAL, 0x55D6B0));
    public static final DeferredHolder<MobEffect, MobEffect> SOLAR_FLAME =
            EFFECTS.register(
                    "solar_flame",
                    () ->
                            new com.thelongtravail.effect.FixedCombatEffect(
                                            net.minecraft.world.effect.MobEffectCategory.HARMFUL,
                                            0xFFAA32)
                                    .addAttributeModifier(
                                            ModAttributes.FIRE_WEAKNESS,
                                            net.minecraft.resources.ResourceLocation
                                                    .fromNamespaceAndPath(
                                                            TheLongTravail.MODID, "solar_flame"),
                                            net.minecraft.world.entity.ai.attributes
                                                    .AttributeModifier.Operation
                                                    .ADD_MULTIPLIED_TOTAL,
                                            EffectAttributes::solar));
    public static final DeferredHolder<MobEffect, MobEffect> HATRED_FIRE =
            EFFECTS.register(
                    "hatred_fire",
                    () ->
                            new com.thelongtravail.effect.FixedCombatEffect(
                                    net.minecraft.world.effect.MobEffectCategory.BENEFICIAL,
                                    0xAF3828));
    public static final DeferredHolder<MobEffect, MobEffect> MARA_TRANSFORMATION =
            EFFECTS.register(
                    "mara_transformation",
                    () ->
                            new com.thelongtravail.effect.FixedCombatEffect(
                                    net.minecraft.world.effect.MobEffectCategory.NEUTRAL,
                                    0x8D3557));
    public static final DeferredHolder<MobEffect, MobEffect> AMONG_ALL_THINGS =
            EFFECTS.register(
                    "among_all_things",
                    () ->
                            new com.thelongtravail.effect.FixedCombatEffect(
                                    net.minecraft.world.effect.MobEffectCategory.NEUTRAL,
                                    0xA8C6B9));
    public static final DeferredHolder<MobEffect, MobEffect> REVIVAL =
            EFFECTS.register(
                    "revival",
                    () ->
                            new com.thelongtravail.effect.FixedCombatEffect(
                                    net.minecraft.world.effect.MobEffectCategory.HARMFUL,
                                    0x766596));
    public static final DeferredHolder<MobEffect, MobEffect> MISTLETOE_EFFECT =
            EFFECTS.register("mistletoe", com.thelongtravail.effect.MistletoeEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> PHYSICAL_PURIFICATION =
            EFFECTS.register(
                    "physical_purification",
                    () -> new com.thelongtravail.effect.PurificationEffect(0xB8B8C8));
    public static final DeferredHolder<MobEffect, MobEffect> MAGIC_PURIFICATION =
            EFFECTS.register(
                    "magic_purification",
                    () -> new com.thelongtravail.effect.PurificationEffect(0x9774D6));
    public static final DeferredHolder<Item, Item> AFFECTION =
            themeItem(
                    "affection", () -> new com.thelongtravail.item.FlourishingAccessoryItem(false));
    private static final DeferredRegister<RecipeSerializer<?>> RECIPES =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, TheLongTravail.MODID);
    public static final DeferredHolder<RecipeSerializer<?>,RecipeSerializer<LiquefiedAbundanceRecipe>>
            LIQUEFIED_ABUNDANCE_RECIPE =
                    RECIPES.register(
                            "liquefied_abundance", LiquefiedAbundanceRecipe.Serializer::new);
    public static final DeferredHolder<RecipeSerializer<?>,
                    RecipeSerializer<com.thelongtravail.flourishing.SpringRecipes.Crown>>
            SPRING_CROWN_RECIPE =
                    RECIPES.register(
                            "spring_crown",
                            com.thelongtravail.flourishing.SpringRecipes.CrownSerializer::new);
    public static final DeferredHolder<RecipeSerializer<?>,
                    net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<
                            com.thelongtravail.flourishing.SpringRecipes.Change>>
            SPRING_CHANGE_RECIPE =
                    RECIPES.register(
                            "spring_change",
                            () ->
                                    new net.minecraft.world.item.crafting
                                            .SimpleCraftingRecipeSerializer<>(
                                            com.thelongtravail.flourishing.SpringRecipes.Change
                                                    ::new));
    public static final DeferredHolder<RecipeSerializer<?>,
                    net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<
                            com.thelongtravail.flourishing.ImmortalBudRecipe>>
            IMMORTAL_BUD_APPLY =
                    RECIPES.register(
                            "immortal_bud_apply",
                            () ->
                                    new net.minecraft.world.item.crafting
                                            .SimpleCraftingRecipeSerializer<>(
                                            com.thelongtravail.flourishing.ImmortalBudRecipe::new));
    public static final DeferredHolder<RecipeSerializer<?>,
                    net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<
                            com.thelongtravail.abyss.holiday.HolidayRecipe>>
            SEA_SALT_INFUSION =
                    RECIPES.register(
                            "sea_salt_infusion",
                            () ->
                                    new net.minecraft.world.item.crafting
                                            .SimpleCraftingRecipeSerializer<>(
                                            com.thelongtravail.abyss.holiday.HolidayRecipe::new));
    public static final DeferredHolder<RecipeSerializer<?>,
                    net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<
                            com.thelongtravail.flourishing.newworld.NewWorldRecipe>>
            NEW_WORLD_IMPRINT =
                    RECIPES.register(
                            "new_world_imprint",
                            () ->
                                    new net.minecraft.world.item.crafting
                                            .SimpleCraftingRecipeSerializer<>(
                                            com.thelongtravail.flourishing.newworld.NewWorldRecipe::new));
    public static final DeferredHolder<Item, Item> LIQUEFIED_ABUNDANCE =
            themeItem("liquefied_abundance", com.thelongtravail.item.LiquefiedAbundanceItem::new);
    public static final DeferredHolder<Item, Item> PERFECT_FLUID =
            themeItem("perfect_fluid", () -> new com.thelongtravail.item.AbyssItem(false));
    public static final DeferredHolder<Item, Item> MIDNIGHT_LAFITE =
            themeItem("midnight_lafite", com.thelongtravail.item.AbyssItem.Lafite::new);
    public static final DeferredHolder<RecipeSerializer<?>,
                    net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<
                            com.thelongtravail.abyss.copy.PerfectFluidRecipe>>
            PERFECT_FLUID_COPY =
                    RECIPES.register(
                            "perfect_fluid_copy",
                            () ->
                                    new net.minecraft.world.item.crafting
                                            .SimpleCraftingRecipeSerializer<>(
                                            com.thelongtravail.abyss.copy.PerfectFluidRecipe::new));
    public static final DeferredHolder<Item, Item> EKI =
            themeItem("eki", com.thelongtravail.item.EkiItem::new);
    public static final DeferredHolder<Item, Item> TOKAIDO =
            themeItem("tokaido", com.thelongtravail.item.TokaidoItem::new);
    public static final DeferredHolder<Item, Item> FREE_AND_EASY_WANDERING =
            themeItem(
                    "free_and_easy_wandering",
                    () -> new com.thelongtravail.item.BoundlessAccessoryItem(true));
    public static final DeferredHolder<Item, Item> LITTLE_PRINCE =
            themeItem("little_prince", com.thelongtravail.item.BoundlessRelicItem.Prince::new);
    public static final DeferredHolder<RecipeSerializer<?>,
                    RecipeSerializer<
                            com.thelongtravail.boundless.transfer.EnchantmentTransferRecipe>>
            ENCHANTMENT_TRANSFER =
                    RECIPES.register(
                            "enchantment_transfer",
                            () ->
                                    new net.minecraft.world.item.crafting
                                            .SimpleCraftingRecipeSerializer<>(
                                            com.thelongtravail.boundless.transfer
                                                            .EnchantmentTransferRecipe
                                                    ::new));

    public static final DeferredHolder<Item, Item> LORENTZ_FANTASY =
            themeItem("lorentz_fantasy", com.thelongtravail.item.BoundlessRelicItem.Lorentz::new);
    public static final DeferredHolder<Item, Item> STAR_VOICE =
            themeItem(
                    "star_voice", () -> new com.thelongtravail.item.BoundlessAccessoryItem(false));
    public static final DeferredHolder<Item, Item> SWORD_AND_LANTERN =
            themeItem("sword_and_lantern", com.thelongtravail.item.SwordLanternItem::new);
    public static final DeferredHolder<Item, Item> THOUSAND_YEARS =
            themeItem(
                    "a_thousand_years_later",
                    () -> new com.thelongtravail.item.UnderworldAccessoryItem(true));
    public static final DeferredHolder<Item, Item> BOOK_OF_DEAD =
            themeItem(
                    "book_of_the_dead",
                    () -> new com.thelongtravail.item.UnderworldAccessoryItem(false));
    public static final DeferredHolder<Item, Item> DEMON_KING =
            themeItem(
                    "demon_king_of_the_sixth_heaven",
                    () -> new com.thelongtravail.item.UnderworldRelicItem(false));
    public static final DeferredHolder<Item, Item> SOUL_BANNER =
            themeItem(
                    "myriad_souls_banner",
                    () -> new com.thelongtravail.item.UnderworldRelicItem(true));
    public static final DeferredHolder<Item, Item> PHOSPHOPHYLLITE =
            themeItem("phosphophyllite", com.thelongtravail.item.PhosphophylliteItem::new);
    public static final DeferredHolder<Item, Item> UNDERGROUND_VELVET =
            themeItem("underground_velvet", com.thelongtravail.item.UndergroundVelvetItem::new);
    public static final DeferredHolder<Item, Item> TREASURE_BENEATH_THE_CANOPY =
            themeItem(CanopyBlock.ID, () -> new CanopyItem(CANOPY.get()));
    public static final DeferredHolder<Item, Item> HIGH_FREQUENCY_TREMOR =
            themeItem(
                    "high_frequency_tremor", com.thelongtravail.item.HighFrequencyTremorItem::new);
    public static final DeferredHolder<RecipeSerializer<?>,
                    RecipeSerializer<com.thelongtravail.valley.NbtInheritingShapedRecipe>>
            TREMOR_RECIPE =
                    RECIPES.register(
                            "nbt_inheriting_shaped",
                            com.thelongtravail.valley.NbtInheritingShapedRecipe.Serializer::new);
    public static final DeferredHolder<Item, Item> AZRAEL =
            themeItem("azrael", com.thelongtravail.item.AzraelItem::new);
    public static final DeferredHolder<Item, Item> DON_QUIXOTE =
            themeItem("don_quixote", com.thelongtravail.item.DonQuixoteItem::new);
    public static final DeferredHolder<Item, Item> TOWER_OF_BABEL =
            themeItem("tower_of_babel", com.thelongtravail.item.BabelItem::new);
    public static final DeferredHolder<Item, Item> GOLDEN_AGE =
            themeItem("golden_age", () -> new com.thelongtravail.item.FarReachAccessoryItem(true));
    public static final DeferredHolder<Item, Item> SUN_CHASER =
            themeItem("sun_chaser", com.thelongtravail.item.SunChaserItem::new);
    public static final DeferredHolder<Item, Item> PRIME_MOVER =
            themeItem("prime_mover", com.thelongtravail.farreach.PrimeMoverItem::new);
    public static final DeferredHolder<Item, Item> KAGOTSURUBE =
            themeItem("kagotsurube", com.thelongtravail.item.KagotsurubeItem::new);
    public static final DeferredHolder<Item, Item> WUCHANG =
            themeItem("wuchang", com.thelongtravail.item.WuchangItem::new);
    public static final DeferredHolder<Item, Item> ICARUS =
            themeItem("icarus", () -> new com.thelongtravail.item.FarReachAccessoryItem(false));
    public static final DeferredHolder<EntityType<?>, EntityType<WayguideEntity>> WAYGUIDE_ENTITY =
            ENTITIES.register(
                    "wayguide",
                    () ->
                            EntityType.Builder.<WayguideEntity>of(
                                            WayguideEntity::new, MobCategory.MISC)
                                    .sized(0.25F, 0.25F)
                                    .clientTrackingRange(8)
                                    .updateInterval(5)
                                    .build(TheLongTravail.MODID + ":wayguide"));
    public static final DeferredHolder<EntityType<?>, EntityType<NewWorldProjectile>> NEW_WORLD_PROJECTILE =
            ENTITIES.register(
                    "new_world_projectile",
                    () ->
                            EntityType.Builder.<NewWorldProjectile>of(
                                            NewWorldProjectile::new, MobCategory.MISC)
                                    .sized(0.25F, 0.25F)
                                    .clientTrackingRange(8)
                                    .updateInterval(10)
                                    .build(TheLongTravail.MODID + ":new_world_projectile"));
    public static final java.util.List<DeferredHolder<Item, Item>> REVELATION_STONES =
            java.util.Arrays.stream(TravailAspect.values())
                    .map(
                            aspect ->
                                    ITEMS.<Item>register(
                                            aspect.id() + "_stone",
                                            () -> new RevelationStoneItem(aspect)))
                    .toList();
    public static final java.util.List<DeferredHolder<Item, Item>> ESSENCES =
            java.util.Arrays.stream(TravailAspect.values())
                    .map(
                            aspect ->
                                    ITEMS.<Item>register(
                                            aspect.id() + "_essence",
                                            () ->
                                                    new com.thelongtravail.item.AspectEssenceItem(
                                                            aspect)))
                    .toList();
    public static final DeferredHolder<MobEffect, MobEffect> STIFF =
            EFFECTS.register("stiff", StiffEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> VISUAL_DEPRIVATION =
            EFFECTS.register("visual_deprivation", VisualDeprivationEffect::new);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB =
            TABS.register(
                    "main",
                    () ->
                            CreativeModeTab.builder()
                                    .title(Component.translatable("itemGroup.the_long_travail"))
                                    .icon(() -> new ItemStack(LONG_TRAVAIL.get()))
                                    .displayItems(
                                            (parameters, output) -> {
                                                output.accept(LONG_TRAVAIL.get());
                                                output.accept(RENEWAL.get());
                                                output.accept(HOMECOMING.get());
                                                output.accept(WAYGUIDE.get());
                                                output.accept(COLORING.get());
                                                for (TravailAspect aspect :
                                                        TravailAspect.values()) {
                                                    output.accept(
                                                            REVELATION_STONES
                                                                    .get(aspect.ordinal())
                                                                    .get());
                                                    output.accept(
                                                            ESSENCES.get(aspect.ordinal()).get());
                                                    var items =
                                                            switch (aspect) {
                                                                case FLOURISHING ->
                                                                        java.util.List.of(
                                                                                SPRING_CORNER,
                                                                                AFFECTION,
                                                                                MISTLETOE,
                                                                                EVERLASTING_FLOWER,
                                                                                IMMORTAL_BUD,
                                                                                FROM_THE_NEW_WORLD,
                                                                                MOON_TOAD_PASTRY);
                                                                case ABYSS ->
                                                                        java.util.List.of(
                                                                                EKI,
                                                                                TOKAIDO,
                                                                                PERFECT_FLUID,
                                                                                MIDNIGHT_LAFITE,
                                                                                LIQUEFIED_ABUNDANCE,
                                                                                SEA_IN_A_BOTTLE,
                                                                                SEA_SALT_HOLIDAY);
                                                                case FAR_REACH ->
                                                                        java.util.List.of(
                                                                                GOLDEN_AGE,
                                                                                ICARUS,
                                                                                DON_QUIXOTE,
                                                                                TOWER_OF_BABEL,
                                                                                SUN_CHASER,
                                                                                PRIME_MOVER,
                                                                                HORIZON_THEORY);
                                                                case DEEP_VALLEY ->
                                                                        java.util.List.of(
                                                                                AZRAEL,
                                                                                SWORD_AND_LANTERN,
                                                                                PHOSPHOPHYLLITE,
                                                                                UNDERGROUND_VELVET,
                                                                                TREASURE_BENEATH_THE_CANOPY,
                                                                                HIGH_FREQUENCY_TREMOR,
                                                                                LAST_AFFAIRS);
                                                                case UNDERWORLD ->
                                                                        java.util.List.of(
                                                                                THOUSAND_YEARS,
                                                                                BOOK_OF_DEAD,
                                                                                DEMON_KING,
                                                                                SOUL_BANNER,
                                                                                KAGOTSURUBE,
                                                                                WUCHANG,
                                                                                LIVING_FLESH);
                                                                case BOUNDLESS ->
                                                                        java.util.List.of(
                                                                                FREE_AND_EASY_WANDERING,
                                                                                STAR_VOICE,
                                                                                LITTLE_PRINCE,
                                                                                LORENTZ_FANTASY,
                                                                                LORDS_DELAY,
                                                                                ANCIENT_STRANGE_TALES,
                                                                                HOLY_FOOL);
                                                            };
                                                    items.forEach(
                                                            item -> {
                                                                if (item.isBound())
                                                                    output.accept(item.get());
                                                            });
                                                }
                                            })
                                    .build());

    private static DeferredHolder<Item, Item> themeItem(
            String id, java.util.function.Supplier<Item> factory) {
        return com.thelongtravail.config.ItemRegistrationConfig.enabled(id)
                ? ITEMS.register(id, factory)
                : DeferredHolder.create(Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TheLongTravail.MODID, id));
    }

    public static void register(IEventBus bus) {
        ModAttributes.register(bus);
        com.thelongtravail.valley.lantern.LanternLight.register(bus);
        BLOCKS.register(bus);
        BLOCK_ENTITIES.register(bus);
        ITEMS.register(bus);
        MENUS.register(bus);
        RECIPES.register(bus);
        ENTITIES.register(bus);
        EFFECTS.register(bus);
        TABS.register(bus);
    }

    private ModRegistry() {}
}
