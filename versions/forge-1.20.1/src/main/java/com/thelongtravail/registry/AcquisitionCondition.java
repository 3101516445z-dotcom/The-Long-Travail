package com.thelongtravail.registry;

import com.thelongtravail.config.ItemAcquisitionConfig;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;

public record AcquisitionCondition(String item) implements ICondition {
    private static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath("the_long_travail", "acquisition");

    public static void register() {
        CraftingHelper.register(new Serializer());
    }

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    private static final class Serializer implements IConditionSerializer<AcquisitionCondition> {
        @Override
        public ResourceLocation getID() {
            return ID;
        }

        @Override
        public AcquisitionCondition read(JsonObject json) {
            return new AcquisitionCondition(GsonHelper.getAsString(json, "item"));
        }

        @Override
        public void write(JsonObject json, AcquisitionCondition condition) {
            json.addProperty("item", condition.item());
        }
    }

    @Override
    public boolean test(IContext context) {
        return ItemAcquisitionConfig.enabled(item);
    }
}
