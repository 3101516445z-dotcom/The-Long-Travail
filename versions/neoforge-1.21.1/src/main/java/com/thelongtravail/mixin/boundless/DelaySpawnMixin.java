package com.thelongtravail.mixin.boundless;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.thelongtravail.boundless.delay.TimeAcceleration;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerChunkCache.class)
abstract class DelaySpawnMixin {
    @WrapOperation(method = "tickChunks", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/NaturalSpawner;spawnForChunk("
                    + "Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/LevelChunk;"
                    + "Lnet/minecraft/world/level/NaturalSpawner$SpawnState;ZZZ)V"))
    private void travail$spawn(ServerLevel level, LevelChunk chunk, NaturalSpawner.SpawnState state,
            boolean friendly, boolean hostile, boolean passive, Operation<Void> original) {
        original.call(level, chunk, state, friendly, hostile, passive);
        var acceleration = TimeAcceleration.in(level);
        if (acceleration != null) acceleration.spawn(chunk, state, friendly, hostile);
    }
}
