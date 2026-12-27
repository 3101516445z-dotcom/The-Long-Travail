package com.thelongtravail.wip;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class WipItems {
    private static final String CANOPY_ID = "treasure_beneath_the_canopy";

    private final Supplier<Item> primeMover;
    private final Supplier<Item> lordsDelay;
    private final Supplier<Item> fromTheNewWorld;
    private final Supplier<Item> seaSaltHoliday;
    private final Supplier<Item> wuchang;
    private final Supplier<Item> treasureBeneathTheCanopy;

    // 注册阶段只保存句柄，创造栏和客户端模型绑定在注册完成后取值。
    public WipItems(DeferredRegister<Block> blocks, DeferredRegister<Item> items) {
        primeMover =
                items.register(
                        "prime_mover", () -> new BowItem(new Item.Properties().durability(384)));
        lordsDelay = items.register("lords_delay", WipItems::placeholder);
        fromTheNewWorld = items.register("from_the_new_world", WipItems::placeholder);
        seaSaltHoliday = items.register("sea_salt_holiday", WipItems::placeholder);
        wuchang = items.register("wuchang", WipItems::placeholder);

        Supplier<Block> canopy =
                blocks.register(
                        CANOPY_ID,
                        () -> new Block(BlockBehaviour.Properties.of().strength(1.0F).noOcclusion()));
        treasureBeneathTheCanopy =
                items.register(
                        CANOPY_ID,
                        () -> new BlockItem(canopy.get(), new Item.Properties().stacksTo(1)));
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
        output.accept(wuchang.get());
        output.accept(treasureBeneathTheCanopy.get());
    }
}
