package com.thelongtravail.mixin.execution;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(net.minecraft.world.level.storage.loot.entries.NestedLootTable.class)
public interface ExecutionLootReferenceAccessor {
    @Accessor("contents")
    com.mojang.datafixers.util.Either<net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable>, net.minecraft.world.level.storage.loot.LootTable> travail$contents();
}
