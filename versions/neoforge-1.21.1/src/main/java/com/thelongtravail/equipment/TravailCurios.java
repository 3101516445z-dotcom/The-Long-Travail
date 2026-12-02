package com.thelongtravail.equipment;

import com.thelongtravail.registry.ModRegistry;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import java.util.function.IntConsumer;

public final class TravailCurios {
    private static final ResourceLocation EXTRA_CURIO_SLOTS =
            ResourceLocation.fromNamespaceAndPath("the_long_travail", "diary_extra_slots");

    public static void syncExtraSlots(ServerPlayer player, int desired) {
        syncExtraSlots(player, desired, EXTRA_CURIO_SLOTS);
    }

    public static void reconcileExtraSlots(
            ICurioStacksHandler slots, int desired, IntConsumer evacuate) {
        reconcileExtraSlots(slots, desired, evacuate, EXTRA_CURIO_SLOTS);
    }

    public static void syncExtraSlots(ServerPlayer player, int desired, ResourceLocation source) {
        syncExtraSlots(player, desired, source, count -> evacuateAddedCurioSlots(player, count));
    }

    public static void syncExtraSlots(
            net.minecraft.world.entity.LivingEntity entity,
            int desired,
            ResourceLocation source,
            IntConsumer evacuate) {
        CuriosApi.getCuriosInventory(entity)
                .ifPresent(
                        handler ->
                                handler.getStacksHandler("curio")
                                        .ifPresent(
                                                slots ->
                                                        reconcileExtraSlots(
                                                                slots, desired, evacuate, source)));
    }

    public static void reconcileExtraSlots(
            ICurioStacksHandler slots, int desired, IntConsumer evacuate, ResourceLocation source) {
        var current = slots.getModifiers().get(source);
        slots.getCachedModifiers().removeIf(modifier -> source.equals(modifier.id()));
        int applied = current == null ? 0 : Math.max(0, (int) current.amount());
        if (current != null
                && current.amount() == desired
                && current.operation() == AttributeModifier.Operation.ADD_VALUE) {
            slots.getPermanentModifiers().add(current);
            return;
        }
        if (applied > desired) evacuate.accept(applied - desired);
        if (current != null) slots.removeModifier(source);
        if (desired > 0)
            slots.addPermanentModifier(
                    new AttributeModifier(
                            source,
                            desired,
                            AttributeModifier.Operation.ADD_VALUE));
    }

    public static Optional<SlotResult> find(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .flatMap(handler -> handler.findFirstCurio(ModRegistry.LONG_TRAVAIL.get()));
    }

    public static ItemStack stack(Player player) {
        return find(player).map(SlotResult::stack).orElse(ItemStack.EMPTY);
    }

    public static void evacuateAddedCurioSlots(ServerPlayer player, int addedSlots) {
        if (addedSlots <= 0) return;
        CuriosApi.getCuriosInventory(player)
                .ifPresent(
                        handler ->
                                handler.getStacksHandler("curio")
                                        .ifPresent(
                                                stacksHandler -> {
                                                    var stacks = stacksHandler.getStacks();
                                                    int firstAddedSlot =
                                                            Math.max(
                                                                    0,
                                                                    stacks.getSlots() - addedSlots);
                                                    for (int slot = firstAddedSlot;
                                                            slot < stacks.getSlots();
                                                            slot++) {
                                                        ItemStack contained =
                                                                stacks.getStackInSlot(slot);
                                                        if (contained.isEmpty()) continue;
                                                        ItemStack moving = contained.copy();
                                                        stacks.setStackInSlot(
                                                                slot, ItemStack.EMPTY);
                                                        returnToInventoryOrDrop(player, moving);
                                                    }
                                                }));
    }

    // Inventory.add 在创造模式下可能静默丢弃溢出物品，返还装备时不能使用。
    public static void returnToInventoryOrDrop(Player player, ItemStack stack) {
        com.thelongtravail.common.ItemDelivery.give(player, stack);
    }

    private TravailCurios() {}
}
