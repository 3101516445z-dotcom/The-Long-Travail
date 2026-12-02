package com.thelongtravail.mixin.crafting;

import com.thelongtravail.abyss.copy.FluidCrafting;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.crafting.CraftingInput;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(TransientCraftingContainer.class)
public abstract class FluidCraftingContainerMixin implements CraftingContainer {
    @Override
    public CraftingInput.Positioned asPositionedCraftInput() {
        var positioned = CraftingContainer.super.asPositionedCraftInput();
        if (!positioned.input().isEmpty() && FluidCrafting.supported(this))
            FluidCrafting.markSupported(positioned.input());
        return positioned;
    }
}
