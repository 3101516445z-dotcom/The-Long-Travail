package com.thelongtravail.valley.canopy;

import com.thelongtravail.config.DeepValleyItemsConfig;
import com.thelongtravail.registry.ModRegistry;
import com.thelongtravail.text.ActionMessages;
import net.minecraft.network.chat.Component;
import com.thelongtravail.runtime.scheduling.TickBudget;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.WeakHashMap;

public final class CanopyBlockEntity extends BlockEntity {
    public static final int COUNT_MARGIN = 4;
    private static final WeakHashMap<MinecraftServer, Budget> BUDGETS = new WeakHashMap<>();
    private final IntArrayList pending = new IntArrayList();
    private int phase;
    private int nearby, attempts;
    private boolean throttled;
    int signal;

    // 各维度共用同一个服务端刻的预算。仅在有秘宝到期时更新。
    private static final class Budget {
        final TickBudget timer = new TickBudget();
        final TickBudget.Share share = timer.new Share(1);
        int tick = -1;
        double load = 1;

        boolean acquire(ServerLevel level) {
            var server = level.getServer();
            if (tick != server.getTickCount()) {
                tick = server.getTickCount();
                load = TickBudget.adjustLoad(server, load);
                timer.reset((long) (DeepValleyItemsConfig.get("canopy.tickBudgetMillis") * 1_000_000));
                share.reset();
            }
            return load > 0 && (load >= 1 || level.random.nextDouble() < load) && share.acquire();
        }
    }

    public CanopyBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.CANOPY_ENTITY.get(), pos, state);
        phase = Math.floorMod(pos.hashCode(), 10);
    }

    private static int setting(String key) {
        return (int) DeepValleyItemsConfig.get("canopy." + key);
    }

    private boolean dark(Level level) {
        int threshold = setting("darknessThreshold");
        for (Direction side : Direction.values()) {
            BlockPos pos = worldPosition.relative(side);
            if (!level.hasChunkAt(pos) || level.getMaxLocalRawBrightness(pos) > threshold) return false;
        }
        return true;
    }

    private boolean active(Level level) {
        return level.hasNearbyAlivePlayer(worldPosition.getX() + .5, worldPosition.getY() + .5,
                worldPosition.getZ() + .5, setting("activationRange"));
    }

    private int attempts(boolean dark) {
        return setting(dark ? "darkAttempts" : "attempts");
    }

    Component status(Level level, CanopyBlock.Mode mode) {
        var below = worldPosition.below();
        boolean cage = level.getBlockState(below).is(Blocks.SPAWNER);
        var type = cage ? CanopySpawning.target(level, below) : null;
        int limit = setting("maxNearbyMobs");
        boolean dark = dark(level);
        String state;
        if (DeepValleyItemsConfig.get("canopy.tickBudgetMillis") <= 0 || attempts(dark) == 0) state = "disabled";
        else if (level.hasNeighborSignal(worldPosition)) state = "paused";
        else if (cage && type == null) state = "invalid";
        else if (!active(level)) state = "inactive";
        else if (nearby >= limit) state = "full";
        else if (throttled) state = "throttled";
        else state = dark ? "dark" : "normal";
        return ActionMessages.canopy(mode.available().label(), cage, type == null ? null : type.getDescription(),
                nearby, limit, state);
    }

    void tick(ServerLevel level, BlockState state) {
        // 每半秒一轮，按位置错峰。第 0–8 刻分配尝试，最后一刻只寻路。
        int step = phase++;
        if (step < 0) return;
        if (step == 9) phase = 0;
        if (step == 0) attempts = 0;
        else if (step == 9 ? pending.isEmpty() : step >= attempts) return;
        Budget budget = BUDGETS.computeIfAbsent(level.getServer(), server -> new Budget());
        boolean acquired = budget.acquire(level);
        if (step == 0) throttled = !acquired || budget.load < 1;
        if (!acquired) {
            if (step == 9) pending.clear();
            return;
        }
        long start = System.nanoTime();
        try {
            if (step == 9) {
                if (!level.hasNeighborSignal(worldPosition)) attract(level, budget.share, start);
                pending.clear();
            } else run(level, state, budget.share, start, step);
        } finally {
            budget.share.finish(start);
        }
    }

    private void attract(ServerLevel level, TickBudget.Share share, long start) {
        int range = setting("radius") + setting("verticalRadius") + 4;
        for (int id : pending) {
            if (share.exhausted(start)) break;
            if (level.getEntity(id) instanceof Mob mob && worldPosition.closerToCenterThan(mob.position(), range))
                CanopySpawning.attract(mob, worldPosition, range);
        }
    }

    private void run(ServerLevel level, BlockState state, TickBudget.Share share, long start, int step) {
        var pos = worldPosition;
        boolean paused = level.hasNeighborSignal(pos);
        boolean active = !paused && active(level);
        if (!active) {
            this.phase = -19;
            attempts = 0;
            pending.clear();
        }
        int radius = setting("radius"), height = setting("verticalRadius"), limit = setting("maxNearbyMobs");
        var area = new AABB(pos).inflate(radius + COUNT_MARGIN, height + COUNT_MARGIN, radius + COUNT_MARGIN);
        var mobs = new ArrayList<Mob>();
        level.getEntities(EntityTypeTest.forClass(Mob.class), area, CanopySpawning::counted, mobs, limit);
        nearby = mobs.size();
        boolean exhausted = share.exhausted(start);
        if (active && nearby < limit && exhausted) throttled = true;
        if (active && nearby < limit && !exhausted)
            generate(level, state, share, start, radius, height, limit, step);
        else attempts = 0;

        int output = Mth.ceil(15F * nearby / limit);
        if (signal != output) {
            signal = output;
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
    }

    private void generate(ServerLevel level, BlockState state, TickBudget.Share share, long start,
            int radius, int height, int limit, int step) {
        var below = worldPosition.below();
        boolean cage = level.getBlockState(below).is(Blocks.SPAWNER);
        var type = cage ? CanopySpawning.target(level, below) : null;
        if (cage && type == null) return;
        if (step == 0) {
            boolean dark = dark(level);
            attempts = attempts(dark);
            if (attempts > 0 && (dark || level.random.nextBoolean())) sparkle(level);
        }
        var mode = state.getValue(CanopyBlock.MODE).available();
        for (int i = step; i < attempts && nearby < limit && !isRemoved() && !share.exhausted(start); i += 9) {
            Mob mob = CanopySpawning.attempt(level, worldPosition, radius, height, mode, type);
            if (mob != null) {
                nearby++;
                pending.add(mob.getId());
            }
        }
    }

    private void sparkle(ServerLevel level) {
        var side = Direction.Plane.HORIZONTAL.getRandomDirection(level.random);
        double offset = (level.random.nextDouble() - .5) * .65;
        double x = worldPosition.getX() + .5 + side.getStepX() * .53 + side.getStepZ() * offset;
        double z = worldPosition.getZ() + .5 + side.getStepZ() * .53 + side.getStepX() * offset;
        double y = worldPosition.getY() + .25 + level.random.nextDouble() * .375;
        level.sendParticles(ParticleTypes.WAX_ON, x, y, z, 0, side.getStepX(), 1, side.getStepZ(), 1);
    }
}
