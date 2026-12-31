package com.thelongtravail.runtime.scheduling;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mth;

// 按批计时，原版更新不占预算。一次调用无法中断，超支后停止追加，不向下一刻借用时间。
public final class TickBudget {
    private long limit, spent;

    // 35–45 ms 线性降载，恢复时每刻最多增加 5%。
    public static double adjustLoad(MinecraftServer server, double load) {
        double ms = server.getCurrentSmoothedTickTime() * server.tickRateManager().tickrate() / 20.0;
        return Math.min(load + .05, Mth.clamp((45 - ms) / 10, 0, 1));
    }

    public void reset(long nanos) {
        limit = nanos;
        spent = 0;
    }

    public final class Share {
        private final double weight;
        private long remaining;
        private int requests, accepted;
        private double chance = 1;

        public Share(double weight) {
            this.weight = weight;
        }

        public void reset() {
            // 区块、实体和机器各留份额。超载时按上一刻容量分散抽取，避免列表末尾一直轮不到。
            if (remaining <= 0 && requests > 0) chance = Math.max(1, accepted * .9) / requests;
            else chance = Math.min(1, chance + .05);
            remaining = (long) (limit * weight);
            requests = accepted = 0;
        }

        public boolean acquire() {
            requests++;
            if (remaining <= 0 || spent >= limit
                    || chance < 1 && ThreadLocalRandom.current().nextDouble() >= chance) return false;
            accepted++;
            return true;
        }

        public boolean exhausted(long start) {
            return System.nanoTime() - start >= Math.min(remaining, limit - spent);
        }

        public void finish(long start) {
            long used = System.nanoTime() - start;
            spent += used;
            remaining = Math.min(remaining - used, limit - spent);
        }
    }
}
