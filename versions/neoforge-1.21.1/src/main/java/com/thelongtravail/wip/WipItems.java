package com.thelongtravail.wip;

import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class WipItems {
    private final Supplier<Item> primeMover;
    private final Supplier<Item> lordsDelay;
    private final Supplier<Item> fromTheNewWorld;
    private final Supplier<Item> seaSaltHoliday;

    // 注册阶段只保存句柄，创造栏和客户端模型绑定在注册完成后取值。
    public WipItems(DeferredRegister<Item> items) {
        primeMover =
                items.register(
                        "prime_mover", () -> new BowItem(new Item.Properties().durability(384)));
        lordsDelay = items.register("lords_delay", WipItems::placeholder);
        fromTheNewWorld = items.register("from_the_new_world", WipItems::placeholder);
        seaSaltHoliday = items.register("sea_salt_holiday", WipItems::placeholder);
    }

    private static Item placeholder() {
        return new Item(new Item.Properties().stacksTo(1));
    }

    public Item primeMover() {
        return primeMover.get();
    }

    public void addToTab(CreativeModeTab.Output output) {
        output.accept(primeMover.get());
        output.accept(lordsDelay.get());
        output.accept(fromTheNewWorld.get());
        output.accept(seaSaltHoliday.get());
    }
}
