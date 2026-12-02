package com.thelongtravail.registry;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;

// 未注册的可选物品不匹配任何物品栈，包括空栈。
public final class RegisteredItems {
    public static boolean is(ItemStack stack, DeferredHolder<Item, Item> item) {
        return item.isBound() && stack.is(item.get());
    }

    public static boolean is(Item value, DeferredHolder<Item, Item> item) {
        return item.isBound() && value == item.get();
    }

    private RegisteredItems() {}
}
