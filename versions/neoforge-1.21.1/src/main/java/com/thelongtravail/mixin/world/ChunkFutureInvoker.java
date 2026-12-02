package com.thelongtravail.mixin.world;

import net.minecraft.server.level.ChunkResult;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import java.util.concurrent.CompletableFuture;

// 主线程只提交区块请求，由调用方在后续 tick 检查结果。
@Mixin(ServerChunkCache.class)
public interface ChunkFutureInvoker {
    @Invoker("getChunkFutureMainThread")
    CompletableFuture<ChunkResult<ChunkAccess>> travail$requestChunk(
            int x, int z, ChunkStatus status, boolean create);
}
