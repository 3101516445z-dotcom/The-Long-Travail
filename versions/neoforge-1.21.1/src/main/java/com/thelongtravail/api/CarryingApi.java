package com.thelongtravail.api;

import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.world.item.Item;
import com.thelongtravail.equipment.CurioLookup;

import com.thelongtravail.config.*;
import com.thelongtravail.registry.ModRegistry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;

import top.theillusivec4.curios.api.CuriosApi;

import java.util.*;

// 只能在服务端游戏线程调用；提供方只报告实际携带情况，不判断日记或效果资格。
public final class CarryingApi {
    public static boolean allowed(
            net.neoforged.neoforge.registries.DeferredHolder<Item, Item> item, String area) {
        return item.isBound() && allowed(item.get(), area);
    }

    public static boolean isCarrying(
            ServerPlayer player,
            DeferredHolder<Item, Item> item) {
        return item.isBound() && isCarrying(player, item.get());
    }

    public static CarryingResult query(
            ServerPlayer player,
            DeferredHolder<Item, Item> item) {
        return item.isBound() ? query(player, item.get()) : CarryingResult.ABSENT;
    }

    public enum CarryingResult {
        PRESENT,
        ABSENT,
        UNKNOWN
    }

    private static final Map<ResourceLocation, Long> NEXT_WARNING = new HashMap<>();

    @FunctionalInterface
    public interface Provider {
        boolean carries(ServerPlayer player, Item item);
    }

    private record Signal(ResourceLocation source, Item item) {}

    private record Location(String area, String slot, int index) {}

    private static final Map<ResourceLocation, Provider> PROVIDERS = new LinkedHashMap<>();
    private static volatile List<Map.Entry<ResourceLocation, Provider>> PROVIDER_SNAPSHOT =
            List.of();
    private static final String[] BUILTIN_AREAS = {"inventory", "offhand", "armor", "enderChest"};
    private static final Map<ServerPlayer, Map<Signal, Long>> SIGNALS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Map<Item, Location>> LOCATIONS = new WeakHashMap<>();
    private static final Set<ServerPlayer> QUERYING =
            Collections.newSetFromMap(new IdentityHashMap<>());
    private static final ResourceLocation LEGACY =
            ResourceLocation.fromNamespaceAndPath("the_long_travail", "legacy_inventory_tick");

    public static void registerProvider(ResourceLocation id, Provider provider) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(provider);
        if (PROVIDERS.putIfAbsent(id, provider) != null)
            throw new IllegalArgumentException("Duplicate carrying provider: " + id);
        // 注册时更新快照；回调中新注册的提供方仍从下一次查询开始生效。
        PROVIDER_SNAPSHOT = List.copyOf(PROVIDERS.entrySet());
    }

    public static void reportCarried(ServerPlayer player, Item item, ResourceLocation source) {
        checkThread(player);
        SIGNALS.computeIfAbsent(player, p -> new HashMap<>())
                .put(
                        new Signal(Objects.requireNonNull(source), Objects.requireNonNull(item)),
                        player.level().getGameTime());
    }

    public static void inventoryTick(ServerPlayer player, Item item, int slot) {
        if (slot < 0 && allowed(item, "externalInventoryTick")) reportCarried(player, item, LEGACY);
    }

    private static void checkThread(ServerPlayer player) {
        if (!player.server.isSameThread())
            throw new IllegalStateException("CarryingApi requires the server game thread");
    }

    public static boolean allowed(Item item, String area) {
        if (!CarryingConfig.enabled(area)) return false;
        if (com.thelongtravail.registry.RegisteredItems.is(item, ModRegistry.EKI))
            return switch (area) {
                case "inventory" -> RainConfig.INVENTORY.get();
                case "offhand" -> RainConfig.OFFHAND.get();
                case "armor" -> RainConfig.ARMOR.get();
                case "enderChest" -> RainConfig.ENDER.get();
                case "curios" -> RainConfig.CURIOS.get();
                default -> RainConfig.EXTERNAL_TICK.get();
            };
        return !com.thelongtravail.registry.RegisteredItems.is(item, ModRegistry.TOWER_OF_BABEL)
                || FarReachRelicsConfig.carrying(area);
    }

    // 返回布尔值的兼容接口仅将已确认存在的物品视为携带；需要保守判定的调用应使用 query 处理 UNKNOWN。
    public static boolean isCarrying(ServerPlayer player, Item item) {
        return query(player, item) == CarryingResult.PRESENT;
    }

    public static CarryingResult query(ServerPlayer player, Item item) {
        checkThread(player);
        if (!player.isAlive() || player.isSpectator()) return CarryingResult.ABSENT;
        if (!QUERYING.add(player))
            throw new IllegalStateException("Recursive carrying provider query");
        try {
            var locations = LOCATIONS.computeIfAbsent(player, p -> new HashMap<>());
            var hint = locations.get(item);
            if (hint != null && valid(player, item, hint)) return CarryingResult.PRESENT;
            locations.remove(item);
            for (String area : BUILTIN_AREAS) {
                if (!allowed(item, area)) continue;
                var enderChest = area.equals("enderChest") ? player.getEnderChestInventory() : null;
                var contents = enderChest != null ? null : stacks(player, area);
                int size = enderChest != null ? enderChest.getContainerSize() : contents.size();
                for (int i = 0; i < size; i++) {
                    ItemStack stack = enderChest != null ? enderChest.getItem(i) : contents.get(i);
                    if (stack.is(item)) {
                        locations.put(item, new Location(area, "", i));
                        return CarryingResult.PRESENT;
                    }
                }
            }
            if (allowed(item, "curios")) {
                var first = CurioLookup.findFunctional(player, item);
                if (first.isPresent()) {
                    var slot = first.get().slotContext();
                    locations.put(item, new Location("curios", slot.identifier(), slot.index()));
                    return CarryingResult.PRESENT;
                }
            }
            if (!allowed(item, "externalInventoryTick")) return CarryingResult.ABSENT;
            var signals = SIGNALS.get(player);
            long now = player.level().getGameTime();
            if (signals != null) {
                boolean present = false;
                // 同一次遍历完成过期清理和命中判断；命中后仍清理其余过期来源。
                for (var iterator = signals.entrySet().iterator(); iterator.hasNext(); ) {
                    var entry = iterator.next();
                    long reported = entry.getValue();
                    if (now < reported || now - reported > 2) iterator.remove();
                    else if (entry.getKey().item == item) present = true;
                }
                if (present) return CarryingResult.PRESENT;
            }
            boolean failed = false;
            for (var entry : PROVIDER_SNAPSHOT) {
                try {
                    if (entry.getValue().carries(player, item)) return CarryingResult.PRESENT;
                } catch (RuntimeException ex) {
                    failed = true;
                    long time = System.nanoTime();
                    Long next = NEXT_WARNING.get(entry.getKey());
                    if (next == null || time - next >= 0) {
                        NEXT_WARNING.put(entry.getKey(), time + 60_000_000_000L);
                        com.thelongtravail.TheLongTravail.LOGGER.warn(
                                "Carrying provider {} failed; result remains unknown",
                                entry.getKey(),
                                ex);
                    }
                }
            }
            return failed ? CarryingResult.UNKNOWN : CarryingResult.ABSENT;
        } finally {
            QUERYING.remove(player);
        }
    }

    // 返回真实物品栈，供需要标记或消耗物品的入口使用；死亡入口不要求玩家仍存活。
    public static ItemStack findStack(
            ServerPlayer player, Item item, java.util.function.Predicate<ItemStack> filter) {
        checkThread(player);
        for (String area : BUILTIN_AREAS) {
            if (!allowed(item, area)) continue;
            if (area.equals("enderChest")) {
                var inventory = player.getEnderChestInventory();
                for (int i = 0; i < inventory.getContainerSize(); i++) {
                    ItemStack stack = inventory.getItem(i);
                    if (stack.is(item) && filter.test(stack)) return stack;
                }
            } else {
                for (ItemStack stack : stacks(player, area))
                    if (stack.is(item) && filter.test(stack)) return stack;
            }
        }
        if (allowed(item, "curios"))
            return CurioLookup.findFunctional(player, item, result -> filter.test(result.stack()))
                    .map(top.theillusivec4.curios.api.SlotResult::stack)
                    .orElse(ItemStack.EMPTY);
        return ItemStack.EMPTY;
    }

    private static List<ItemStack> stacks(ServerPlayer p, String area) {
        return switch (area) {
            case "inventory" -> p.getInventory().items;
            case "offhand" -> p.getInventory().offhand;
            default -> p.getInventory().armor;
        };
    }

    private static boolean valid(ServerPlayer p, Item item, Location l) {
        if (!allowed(item, l.area) || l.index < 0) return false;
        if (l.area.equals("curios"))
            return CuriosApi.getCuriosInventory(p)
                    .flatMap(h -> h.getStacksHandler(l.slot))
                    .map(
                            h ->
                                    l.index < h.getStacks().getSlots()
                                            && h.getStacks().getStackInSlot(l.index).is(item))
                    .orElse(false);
        if (l.area.equals("enderChest"))
            return l.index < p.getEnderChestInventory().getContainerSize()
                    && p.getEnderChestInventory().getItem(l.index).is(item);
        var stacks = stacks(p, l.area);
        return l.index < stacks.size() && stacks.get(l.index).is(item);
    }

    public static void forget(ServerPlayer player) {
        SIGNALS.remove(player);
        LOCATIONS.remove(player);
    }

    public static void clear() {
        SIGNALS.clear();
        LOCATIONS.clear();
        QUERYING.clear();
        NEXT_WARNING.clear();
    }

    private CarryingApi() {}
}
