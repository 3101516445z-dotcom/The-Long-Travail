package com.thelongtravail.boundless.delay;

import com.thelongtravail.common.EntityOwners;
import com.thelongtravail.boundless.timestop.TimeStopManager;
import com.thelongtravail.config.BoundlessItemsConfig;
import com.thelongtravail.integration.MaidIntegration;
import com.thelongtravail.runtime.scheduling.TickBudget;
import com.thelongtravail.runtime.spawning.SpawnAcceleration;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

// 每次使用独立计数。只在原版实际更新的区块和对象上追加工作，不修改 gameTime。
public final class TimeAcceleration {
    private static final ResourceLocation EXCLUDE =
            ResourceLocation.fromNamespaceAndPath("the_long_travail", "time_acceleration_exclude");
    public static final TagKey<Block> BLOCKS = TagKey.create(Registries.BLOCK, EXCLUDE);
    public static final TagKey<EntityType<?>> ENTITIES = TagKey.create(Registries.ENTITY_TYPE, EXCLUDE);
    private static TimeAcceleration active;

    private final ServerLevel level;
    private final TickBudget budget = new TickBudget();
    // 原版依次处理区块、实体、方块实体。最后一组可用完前面各组剩下的总预算。
    private final TickBudget.Share spawning = budget.new Share(.15), random = budget.new Share(.25),
            entities = budget.new Share(.30), machines = budget.new Share(1);
    private final SpawnAcceleration spawns = new SpawnAcceleration();
    private final Counter mob = new Counter(), block = new Counter(), spawn = new Counter();
    private Vec3 center;
    private double radius, spawnRadius, randomRate, load = 1;
    private boolean updating;

    TimeAcceleration(ServerLevel level) {
        this.level = level;
    }

    private static class Counter {
        private double fraction;
        int extra;

        void advance(double rate) {
            fraction += rate;
            extra = (int) fraction;
            fraction -= extra;
        }
    }

    static void clear() {
        active = null;
    }

    void prepare(ServerPlayer player, double speed, double progress) {
        var server = level.getServer();
        if (!server.tickRateManager().runsNormally()) return;
        load = TickBudget.adjustLoad(server, load);
        long nanos = (long) (BoundlessItemsConfig.get("delay.tickBudgetMillis") * 1_000_000);
        double scale = progress * load;
        budget.reset(nanos);
        center = player.position();
        radius = BoundlessItemsConfig.get("delay.radius");
        spawnRadius = BoundlessItemsConfig.get("delay.spawnRadius");
        spawning.reset();
        random.reset();
        entities.reset();
        machines.reset();
        if (nanos <= 0 || scale <= 0 || speed <= 1) return;
        randomRate = (speed - 1) * scale;
        mob.advance(extra("delay.entityMultiplier", speed, scale));
        block.advance(extra("delay.blockEntityMultiplier", speed, scale));
        spawn.advance(extra("delay.spawnMultiplier", speed, scale));
        spawns.advance(spawn.extra);
        active = this;
    }

    private static double extra(String key, double speed, double scale) {
        return (Math.min(speed, BoundlessItemsConfig.get(key)) - 1) * scale;
    }

    public static boolean extraEntityTick(Level level) {
        var current = in(level);
        return current != null && current.updating;
    }

    public static TimeAcceleration in(Level level) {
        var current = active;
        return current != null && current.level == level ? current : null;
    }

    public void spawn(LevelChunk chunk, NaturalSpawner.SpawnState state, boolean friendly, boolean hostile) {
        if (spawnRadius <= 0 || spawn.extra == 0) return;
        double x = chunk.getPos().getMiddleBlockX() - center.x;
        double z = chunk.getPos().getMiddleBlockZ() - center.z;
        if (x * x + z * z <= spawnRadius * spawnRadius)
            spawns.apply(level, chunk, state, friendly, hostile, spawning);
    }

    private boolean contains(BlockPos pos) {
        return radius > 0 && pos.distToCenterSqr(center) <= radius * radius;
    }

    public void blockEntity(TickingBlockEntity ticker) {
        if (block.extra == 0 || ticker.isRemoved() || !contains(ticker.getPos()) || !machines.acquire()) return;
        long start = System.nanoTime();
        BlockPos pos = ticker.getPos();
        if (!level.getBlockState(pos).is(BLOCKS)) {
            for (int i = 0; i < block.extra; i++) {
                if (ticker.isRemoved() || TimeStopManager.frozen(level, pos)) break;
                ticker.tick();
                if (machines.exhausted(start)) break;
            }
        }
        machines.finish(start);
    }

    public void entity(Entity e) {
        if (updating || mob.extra == 0 || radius <= 0 || !(e instanceof Mob || e instanceof Projectile)
                || !eligible(e) || e.getType().is(ENTITIES) || !entities.acquire()) return;
        long start = System.nanoTime();
        // 弹射物不继承射手的豁免。骑乘链不补刻，以免原版连带更新乘客。
        if (e instanceof Projectile || !MaidIntegration.isMaid(e)
                && EntityOwners.owner(e) == null) {
            updating = true;
            try {
                for (int i = 0; i < mob.extra; i++) {
                    if (TimeStopManager.frozen(e)) break;
                    level.tickNonPassenger(e);
                    if (entities.exhausted(start) || !eligible(e)) break;
                }
            } finally {
                updating = false;
            }
        }
        entities.finish(start);
    }

    private boolean eligible(Entity e) {
        return e.isAlive() && e.level() == level && !e.isPassenger() && !e.isVehicle()
                && center.distanceToSqr(e.position()) <= radius * radius;
    }

    // 保留原版每个 16³ 区块段的随机刻密度。只抽取相交段，球外样本直接丢弃。
    public void randomTicks(LevelChunk chunk, int speed) {
        if (radius <= 0 || speed <= 0) return;
        int x = chunk.getPos().getMinBlockX(), z = chunk.getPos().getMinBlockZ();
        double dx = center.x - Mth.clamp(center.x, x, x + 16);
        double dz = center.z - Mth.clamp(center.z, z, z + 16);
        double vertical = radius * radius - dx * dx - dz * dz;
        if (vertical <= 0 || !random.acquire()) return;
        long start = System.nanoTime();
        var sections = chunk.getSections();
        double samples = speed * randomRate;
        sections: for (int i = 0; i < sections.length; i++) {
            var section = sections[i];
            if (!section.isRandomlyTicking()) continue;
            int y = chunk.getSectionYFromSectionIndex(i) << 4;
            double dy = center.y - Mth.clamp(center.y, y, y + 16);
            if (dy * dy > vertical) continue;
            int count = (int) (samples + level.random.nextDouble());
            for (int n = 0; n < count; n++) {
                if ((n & 15) == 0 && random.exhausted(start)) break sections;
                BlockPos pos = level.getBlockRandomPos(x, y, z, 15);
                if (!contains(pos)) continue;
                var state = chunk.getBlockState(pos);
                if (state.isRandomlyTicking() && !state.is(BLOCKS) && !TimeStopManager.frozen(level, pos)) {
                    state.randomTick(level, pos, level.random);
                    if (random.exhausted(start)) break sections;
                }
            }
        }
        random.finish(start);
    }
}
