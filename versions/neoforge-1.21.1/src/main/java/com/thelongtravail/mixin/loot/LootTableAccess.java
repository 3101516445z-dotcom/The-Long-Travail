package com.thelongtravail.mixin.loot;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.*;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.function.*;

@Mixin(LootTable.class)
public interface LootTableAccess {
    @Accessor("compositeFunction")
    BiFunction<ItemStack, LootContext, ItemStack> travail$function();
    @Accessor("functions")
    java.util.List<net.minecraft.world.level.storage.loot.functions.LootItemFunction> travail$functions();
}
