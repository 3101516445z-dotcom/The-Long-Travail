package com.thelongtravail.compat.jei;

import com.thelongtravail.config.ItemAcquisitionConfig;
import com.thelongtravail.compat.jei.FloralRecipeDisplays.*;
import com.thelongtravail.config.FlourishingItemsConfig;
import com.thelongtravail.flourishing.*;
import com.thelongtravail.network.TooltipConfigSync;
import com.thelongtravail.registry.ModRegistry;

import mezz.jei.api.*;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.*;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.*;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import mezz.jei.api.registration.*;
import mezz.jei.api.runtime.IJeiRuntime;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.*;

@JeiPlugin
public final class FloralJeiPlugin implements IModPlugin {
    public static final RecipeType<ChangeDisplay> TYPE =
            RecipeType.create("the_long_travail", "flower_arrangement", ChangeDisplay.class);
    private final Map<Integer, Snapshot> snapshots = new HashMap<>();
    private IJeiRuntime runtime;
    private Snapshot active;
    private long revision = Long.MIN_VALUE;
    private boolean listening;

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("the_long_travail", path);
    }

    @Override
    public ResourceLocation getPluginUid() {
        return id("floral");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration r) {
        if (!ModRegistry.SPRING_CORNER.isBound()) return;
        r.addRecipeCategories(new Category(r.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration r) {
        r.getCraftingCategory().addExtension(CrownDisplay.class, new CrownExtension());
    }

    @Override
    public void registerRecipes(IRecipeRegistration r) {
        if (ModRegistry.IMMORTAL_BUD.isBound())
            r.addItemStackInfo(
                    new ItemStack(ModRegistry.IMMORTAL_BUD.get()),
                    Component.translatable("jei.the_long_travail.immortal_bud.details.0"),
                    Component.translatable("jei.the_long_travail.immortal_bud.details.1"),
                    Component.translatable("jei.the_long_travail.immortal_bud.details.2"),
                    Component.translatable("jei.the_long_travail.immortal_bud.details.3"),
                    Component.translatable("jei.the_long_travail.immortal_bud.details.4"),
                    Component.translatable("jei.the_long_travail.immortal_bud.details.5"));
        snapshots.clear();
        active = null;
        if (ModRegistry.SPRING_CORNER.isBound())
            r.addItemStackInfo(
                    new ItemStack(ModRegistry.SPRING_CORNER.get()),
                    Component.translatable("jei.the_long_travail.flowers"));
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        if (!ModRegistry.SPRING_CORNER.isBound()) return;
        this.runtime = runtime;
        revision = Long.MIN_VALUE;
        if (!listening) {
            NeoForge.EVENT_BUS.addListener(this::tick);
            NeoForge.EVENT_BUS.addListener(this::tagsUpdated);
            NeoForge.EVENT_BUS.addListener(this::recipesUpdated);
            listening = true;
        }
        refresh();
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
        active = null;
        snapshots.clear();
        revision = Long.MIN_VALUE;
    }

    private void tagsUpdated(net.neoforged.neoforge.event.TagsUpdatedEvent e) {
        revision = Long.MIN_VALUE;
    }

    private void recipesUpdated(net.neoforged.neoforge.client.event.RecipesUpdatedEvent e) {
        revision = Long.MIN_VALUE;
    }

    private void tick(ClientTickEvent.Post e) {
        refresh();
    }

    private void refresh() {
        if (runtime == null
                || Minecraft.getInstance().level == null
                || revision == TooltipConfigSync.revision()) return;
        revision = TooltipConfigSync.revision();
        var manager = runtime.getRecipeManager();
        boolean showCrown =
                TooltipConfigSync.decimal(
                                "acquisition.spring_corner",
                                ItemAcquisitionConfig.enabled("spring_corner") ? 1 : 0)
                        != 0;
        var originals =
                manager.createRecipeLookup(RecipeTypes.CRAFTING)
                        .includeHidden()
                        .get()
                        .filter(r -> r.value() instanceof SpringRecipes.Crown)
                        .toList();
        if (showCrown) manager.hideRecipes(RecipeTypes.CRAFTING, originals);
        int mask = 0;
        for (Flower f : Flower.values())
            if (f.craftable() && FlourishingItemsConfig.shownEnabled(f)) mask |= 1 << f.ordinal();
        if (active != null) {
            if (active.crown() != null)
                manager.hideRecipes(RecipeTypes.CRAFTING, List.of(active.crown()));
            manager.hideRecipes(TYPE, active.changes());
        }
        int key = showCrown ? mask : ~mask;
        Snapshot next = snapshots.get(key);
        if (next == null) {
            next = FloralRecipeDisplays.build(mask);
            if (!showCrown) next = new Snapshot(null, next.changes());
            snapshots.put(key, next);
            if (next.crown() != null)
                manager.addRecipes(RecipeTypes.CRAFTING, List.of(next.crown()));
            manager.addRecipes(TYPE, next.changes());
        }
        if (next.crown() != null)
            manager.unhideRecipes(RecipeTypes.CRAFTING, List.of(next.crown()));
        manager.unhideRecipes(TYPE, next.changes());
        active = next;
    }

    private class CrownExtension implements ICraftingCategoryExtension<CrownDisplay> {
        @Override
        public void setRecipe(
                net.minecraft.world.item.crafting.RecipeHolder<CrownDisplay> holder,
                IRecipeLayoutBuilder b,
                ICraftingGridHelper grid,
                IFocusGroup focus) {
            CrownDisplay recipe = holder.value();
            var inputs =
                    new ArrayList<>(
                            recipe.getIngredients().stream()
                                    .map(i -> Arrays.asList(i.getItems()))
                                    .toList());
            inputs.set(4, recipe.flowers.stream().map(f -> new ItemStack(f.item())).toList());
            var slots = grid.createAndSetInputs(b, inputs, 3, 3);
            var output =
                    grid.createAndSetOutputs(
                            b, recipe.flowers.stream().map(SpringRecipes::crown).toList());
            b.createFocusLink(slots.get(4), output);
        }

        @Override
        public java.util.Optional<ResourceLocation> getRegistryName(
                net.minecraft.world.item.crafting.RecipeHolder<CrownDisplay> holder) {
            return java.util.Optional.of(holder.id());
        }

        @Override
        public int getWidth() {
            return 3;
        }

        @Override
        public int getHeight() {
            return 3;
        }
    }

    private static final class Category implements IRecipeCategory<ChangeDisplay> {
        private final IGuiHelper gui;

        Category(IGuiHelper gui) {
            this.gui = gui;
        }

        @Override
        public RecipeType<ChangeDisplay> getRecipeType() {
            return TYPE;
        }

        @Override
        public Component getTitle() {
            return FloralText.gold(Component.translatable("jei.the_long_travail.arrangement"));
        }

        @Override
        public IDrawable getIcon() {
            return gui.createDrawableItemStack(new ItemStack(ModRegistry.SPRING_CORNER.get()));
        }

        @Override
        public int getWidth() {
            return 150;
        }

        @Override
        public int getHeight() {
            return 52;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder b, ChangeDisplay d, IFocusGroup focus) {
            var input = b.addInputSlot(1, 1).addItemStacks(d.inputs()).setStandardSlotBackground();
            var material =
                    b.addInputSlot(36, 1).addItemStacks(d.materials()).setStandardSlotBackground();
            var output =
                    b.addOutputSlot(96, 1).addItemStacks(d.outputs()).setOutputSlotBackground();
            b.createFocusLink(input, material, output);
            if (d.operation().equals("wash"))
                b.addOutputSlot(126, 1)
                        .addItemStack(new ItemStack(Items.BUCKET))
                        .setStandardSlotBackground();
            b.setShapeless();
        }

        @Override
        public void draw(
                ChangeDisplay d, IRecipeSlotsView slots, GuiGraphics g, double x, double y) {
            gui.getRecipePlusSign().draw(g, 22, 4);
            gui.getRecipeArrow().draw(g, 62, 1);
        }

        @Override
        public void createRecipeExtras(
                mezz.jei.api.gui.widgets.IRecipeExtrasBuilder builder,
                ChangeDisplay d,
                IFocusGroup focus) {
            builder.addText(
                            Component.translatable("jei.the_long_travail." + d.operation()),
                            150,
                            10)
                    .setPosition(0, 29);
            if (d.operation().equals("add"))
                builder.addText(Component.translatable("jei.the_long_travail.limits"), 150, 10)
                        .setPosition(0, 41);
        }

        @Override
        public ResourceLocation getRegistryName(ChangeDisplay d) {
            return null;
        }
    }
}
