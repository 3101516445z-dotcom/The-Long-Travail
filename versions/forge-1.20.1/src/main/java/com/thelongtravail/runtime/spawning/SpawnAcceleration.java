package com.thelongtravail.runtime.spawning;

import com.thelongtravail.runtime.scheduling.TickBudget;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;

// 同一来源每刻推进一次，区块共享原版当刻的生成上限和密度统计。
public final class SpawnAcceleration {
    private int extra, passiveClock;

    public void advance(int attempts) {
        extra = attempts;
        passiveClock = (passiveClock + attempts) % 400;
    }

    public void apply(ServerLevel level, LevelChunk chunk, NaturalSpawner.SpawnState state,
            boolean friendly, boolean hostile, TickBudget.Share budget) {
        if (extra == 0 || !budget.acquire()) return;
        long start = System.nanoTime();
        for (int i = 0; i < extra; i++) {
            // 额外生成也遵循原版每400刻一次的常驻类别判定。
            NaturalSpawner.spawnForChunk(level, chunk, state, friendly, hostile, passiveClock == i);
            if (budget.exhausted(start)) break;
        }
        budget.finish(start);
    }
}
