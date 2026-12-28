package com.thelongtravail.loot;

import com.thelongtravail.TheLongTravail;

import java.util.Optional;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

@EventBusSubscriber(modid = TheLongTravail.MODID)
public final class ExplorerMapTrades {
    private static final VillagerTrades.ItemListing TREE = map("celestial_jade_tree", 14, 10);
    private static final VillagerTrades.ItemListing DOJO = map("mirage_dojo", 18, 15);
    private static final VillagerTrades.ItemListing WANDERING_TREE = map("celestial_jade_tree", 8, 10);
    private static final VillagerTrades.ItemListing WANDERING_DOJO = map("mirage_dojo", 8, 10);

    private ExplorerMapTrades() {}

    @SubscribeEvent
    public static void cartographer(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.CARTOGRAPHER) return;
        var trades = event.getTrades();
        if (!trades.get(3).contains(TREE)) trades.get(3).add(TREE);
        if (!trades.get(4).contains(DOJO)) trades.get(4).add(DOJO);
    }

    @SubscribeEvent
    public static void wanderingTrader(WandererTradesEvent event) {
        var rare = event.getRareTrades();
        if (!rare.contains(WANDERING_TREE)) rare.add(WANDERING_TREE);
        if (!rare.contains(WANDERING_DOJO)) rare.add(WANDERING_DOJO);
    }

    private static VillagerTrades.ItemListing map(String id, int price, int xp) {
        TagKey<Structure> destination =
                TagKey.create(
                        Registries.STRUCTURE,
                        ResourceLocation.fromNamespaceAndPath(
                                TheLongTravail.MODID, "explorer_maps/" + id));
        String name = "filled_map." + TheLongTravail.MODID + "." + id;
        return (merchant, random) -> {
            if (!(merchant.level() instanceof ServerLevel level)) return null;
            var target =
                    level.findNearestMapStructure(destination, merchant.blockPosition(), 100, true);
            if (target == null) return null;

            var map = MapItem.create(level, target.getX(), target.getZ(), (byte) 2, true, true);
            MapItem.renderBiomePreviewMap(level, map);
            var data = MapItem.getSavedData(map, level);
            if (data == null) return null;
            MapItemSavedData.addTargetDecoration(
                    map, visibleMarker(target, data), "+", MapDecorationTypes.TARGET_X);
            map.set(DataComponents.ITEM_NAME, Component.translatable(name));
            return new MerchantOffer(
                    new ItemCost(Items.EMERALD, price),
                    Optional.of(new ItemCost(Items.COMPASS)),
                    map,
                    12,
                    xp,
                    0.2F);
        };
    }

    // 原版只显示中心 63 像素以内的非玩家标记，边缘目标向内移至最后一个可见像素。
    static BlockPos visibleMarker(BlockPos target, MapItemSavedData data) {
        int radius = 63 << data.scale;
        return new BlockPos(
                Mth.clamp(target.getX(), data.centerX - radius, data.centerX + radius),
                target.getY(),
                Mth.clamp(target.getZ(), data.centerZ - radius, data.centerZ + radius));
    }
}
