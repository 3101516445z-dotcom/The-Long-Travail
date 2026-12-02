package com.thelongtravail.farreach.goldenage;

import com.thelongtravail.farreach.FarReachEquipment;
import com.thelongtravail.TheLongTravail;
import com.thelongtravail.api.TravailStateApi;
import com.thelongtravail.boundless.timestop.TimeStopManager;
import com.thelongtravail.config.FarReachItemsConfig;
import com.thelongtravail.equipment.TravailCurios;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.*;

@EventBusSubscriber(modid = TheLongTravail.MODID)
public final class GoldenAgeActions {
    private static final String OWNER = "LongTravailGoldThrower", WET = "LongTravailGoldWetTicks";
    private static final ThreadLocal<UUID> MANUAL = new ThreadLocal<>();
    private static final Map<Player, Long> DIG_COOLDOWNS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Batch> BATCHES = new WeakHashMap<>();
    private static final Set<UUID> PROCESSING = new HashSet<>();
    private static long nextPoolWarning;

    private static final class Batch {
        final long tick;
        int used;
        List<net.minecraft.core.Holder.Reference<Enchantment>> enchantments;
        List<ItemStack> foods;
        boolean poolFailed;

        Batch(long tick) {
            this.tick = tick;
        }
    }

    public static final class ManualScope implements AutoCloseable {
        private final UUID previous;

        private ManualScope(Player player) {
            previous = MANUAL.get();
            MANUAL.set(player.getUUID());
        }

        @Override
        public void close() {
            if (previous == null) MANUAL.remove();
            else MANUAL.set(previous);
        }
    }

    public static ManualScope manual(Player p) {
        return new ManualScope(p);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void toss(ItemTossEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player
                && player.getUUID().equals(MANUAL.get())
                && FarReachEquipment.equipped(player, true)
                && !TimeStopManager.frozen(player)) register(event.getEntity(), player);
    }

    public static void register(ItemEntity item, ServerPlayer player) {
        if (item.getItem().is(Items.GOLD_BLOCK)) {
            item.getPersistentData().putUUID(OWNER, player.getUUID());
            item.getPersistentData().putInt(WET, 0);
        }
    }

    public static boolean pending(ItemEntity item) {
        return item.getItem().is(Items.GOLD_BLOCK) && item.getPersistentData().hasUUID(OWNER);
    }

    public static void dig(PlayerInteractEvent.RightClickBlock event) {
        Player p = event.getEntity();
        if (event.isCanceled()
                || event.getHand() != InteractionHand.MAIN_HAND
                || !p.getMainHandItem().isEmpty()
                || !FarReachEquipment.equipped(p, true)
                || TimeStopManager.frozen(p)
                || event.getUseBlock() == net.neoforged.neoforge.common.util.TriState.FALSE
                || event.getUseItem() == net.neoforged.neoforge.common.util.TriState.FALSE
                || !p.mayBuild()
                || !p.level().mayInteract(p, event.getPos())) return;
        var block = p.level().getBlockState(event.getPos());
        if (!block.is(Blocks.SAND) && !block.is(Blocks.RED_SAND) && !block.is(Blocks.GRAVEL))
            return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(p.level().isClientSide));
        if (!(p instanceof ServerPlayer player)) return;
        long now = p.level().getGameTime();
        if (now < DIG_COOLDOWNS.getOrDefault(p, Long.MIN_VALUE)) return;
        DIG_COOLDOWNS.put(p, now + FarReachItemsConfig.ticks("golden_age.digCooldown"));
        TravailCurios.returnToInventoryOrDrop(
                player,
                new ItemStack(
                        player.getRandom().nextDouble()
                                        < FarReachItemsConfig.get("golden_age.digGoldChance")
                                ? Items.GOLD_NUGGET
                                : Items.FLINT));
    }

    public static void tick(ItemEntity item) {
        if (item.level().isClientSide
                || !item.isAlive()
                || !pending(item)
                || TimeStopManager.frozen(item)) return;
        UUID owner = item.getPersistentData().getUUID(OWNER);
        if (!PROCESSING.add(owner)) return;
        try {
            tickRegistered(item);
        } finally {
            PROCESSING.remove(owner);
        }
    }

    private static void tickRegistered(ItemEntity item) {
        CompoundTag data = item.getPersistentData();
        if (!item.isInWater()) {
            data.putInt(WET, 0);
            return;
        }
        int required = FarReachItemsConfig.ticks("golden_age.waterTime");
        // 持久化计时可能损坏；先限制到有效区间，再用 long 递增，避免整数溢出。
        int wet = (int) Math.min(required, Math.max(0L, (long) data.getInt(WET)) + 1L);
        data.putInt(WET, wet);
        if (wet < required) return;
        Player owner = item.level().getPlayerByUUID(data.getUUID(OWNER));
        if (!(owner instanceof ServerPlayer player)
                || !FarReachEquipment.equipped(player, true)
                || TimeStopManager.frozen(player)
                || item.distanceToSqr(player)
                        > Math.pow(FarReachItemsConfig.get("golden_age.range"), 2)) return;
        boolean witness = TravailStateApi.hasFarReachWitness(player);
        if (!witness && !TravailStateApi.hasFarReachMalice(player)) return;
        long now = item.level().getGameTime();
        Batch batch = BATCHES.get(player);
        if (batch == null || batch.tick != now) {
            batch = new Batch(now);
            BATCHES.put(player, batch);
        }
        int available = (int) FarReachItemsConfig.get("golden_age.batchSize") - batch.used;
        if (available <= 0) return;
        if (batch.poolFailed) return;
        try {
            if (witness && batch.foods == null) batch.foods = GoldenAgePools.foods(player);
            if (!witness && batch.enchantments == null)
                batch.enchantments = GoldenAgePools.enchantments(player);
        } catch (RuntimeException failure) {
            // 池整体构建失败时不得抽取；保留金块，单个食物异常由 Pools 隔离。
            batch.poolFailed = true;
            long time = System.nanoTime();
            if (nextPoolWarning == 0 || time - nextPoolWarning >= 0) {
                nextPoolWarning = time + 60_000_000_000L;
                TheLongTravail.LOGGER.warn(
                        "Golden Age candidate query failed; gold retained for player {}",
                        player.getUUID(),
                        failure);
            }
            return;
        }
        if (witness ? batch.foods.isEmpty() : batch.enchantments.isEmpty()) return;
        List<ItemStack> foods = batch.foods;
        List<net.minecraft.core.Holder.Reference<Enchantment>> enchantments = batch.enchantments;
        int count = Math.min(available, item.getItem().getCount());
        for (int i = 0;
                i < count && batch.used < (int) FarReachItemsConfig.get("golden_age.batchSize");
                i++) {
            ItemStack output;
            if (player.getRandom().nextDouble()
                    < FarReachItemsConfig.get(
                            witness ? "golden_age.foodChance" : "golden_age.enchantmentChance"))
                output =
                        witness
                                ? foods.get(player.getRandom().nextInt(foods.size())).copy()
                                : EnchantedBookItem.createForEnchantment(
                                        new EnchantmentInstance(
                                                enchantments.get(
                                                        player.getRandom()
                                                                .nextInt(enchantments.size())),
                                                1));
            else output = new ItemStack(witness ? Items.HONEY_BLOCK : Items.LAPIS_BLOCK);
            ItemEntity result =
                    new ItemEntity(item.level(), item.getX(), item.getY(), item.getZ(), output);
            result.setDeltaMovement(item.getDeltaMovement());
            result.setDefaultPickUpDelay();
            batch.used++;
            if (!item.level().addFreshEntity(result)) break;
            ItemStack remainder = item.getItem().copy();
            remainder.shrink(1);
            item.setItem(remainder);
            if (remainder.isEmpty()) {
                item.discard();
                break;
            }
        }
    }

    public static void reload() {
        GoldenAgePools.clear();
        for (Batch batch : BATCHES.values()) {
            batch.foods = null;
            batch.enchantments = null;
        }
    }

    private GoldenAgeActions() {}
}
