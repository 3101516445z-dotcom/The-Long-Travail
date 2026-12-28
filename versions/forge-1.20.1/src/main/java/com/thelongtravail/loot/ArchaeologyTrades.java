package com.thelongtravail.loot;

import com.thelongtravail.config.ItemAcquisitionConfig;
import com.thelongtravail.registry.RegisteredItems;

import com.thelongtravail.TheLongTravail;
import com.thelongtravail.registry.ModRegistry;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.*;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TheLongTravail.MODID)
public final class ArchaeologyTrades {
    public static final VillagerTrades.ItemListing FLETCHER = (entity, random) -> sunOffer();

    private static boolean useIcarus() {
        return ItemAcquisitionConfig.enabled("icarus") && ModRegistry.ICARUS.isPresent();
    }

    private static Item sunCost() {
        return useIcarus() ? ModRegistry.ICARUS.get() : Items.ELYTRA;
    }

    // 在未注册物品被过滤、交易被反序列化之前切换原价，保留已用次数、需求和其余交易数据。
    public static void migrateSunCost(CompoundTag villager) {
        var data = villager.getCompound("VillagerData");
        if (data.getInt("level") < 5 || !"minecraft:fletcher".equals(data.getString("profession"))
                || !ModRegistry.SUN_CHASER.isPresent()) return;
        boolean icarus = useIcarus();
        String previous = icarus ? "minecraft:elytra" : "the_long_travail:icarus";
        var offers = villager.getCompound("Offers").getList("Recipes", 10);
        for (int i = 0; i < offers.size(); i++) {
            var offer = offers.getCompound(i);
            if (offer.getInt("maxUses") != 1 || offer.getInt("xp") != 30
                    || offer.getFloat("priceMultiplier") != 0F
                    || !single(offer.getCompound("buy"), previous)
                    || !single(offer.getCompound("buyB"), "the_long_travail:far_reach_essence")
                    || !single(offer.getCompound("sell"), "the_long_travail:sun_chaser")) continue;
            offer.put("buy", new ItemStack(sunCost()).save(new CompoundTag()));
        }
    }

    private static boolean single(CompoundTag stack, String id) {
        return id.equals(stack.getString("id")) && stack.getInt("Count") == 1
                && (!stack.contains("tag") || ("minecraft:elytra".equals(id)
                        && stack.getCompound("tag").size() == 1
                        && stack.getCompound("tag").contains("Damage", 99)
                        && stack.getCompound("tag").getInt("Damage") == 0));
    }

    private static MerchantOffer sunOffer() {
        if (!ModRegistry.SUN_CHASER.isPresent()) return null;
        return new MerchantOffer(
                new ItemStack(sunCost()),
                new ItemStack(
                        ModRegistry.ESSENCES
                                .get(com.thelongtravail.TravailAspect.FAR_REACH.ordinal())
                                .get()),
                new ItemStack(ModRegistry.SUN_CHASER.get()),
                1,
                30,
                0F);
    }

    public static final VillagerTrades.ItemListing SHEPHERD = (entity, random) -> offer(true);
    public static final VillagerTrades.ItemListing MASON = (entity, random) -> offer(false);

    private static Item result(boolean shepherd) {
        return shepherd ? ModRegistry.DON_QUIXOTE.get() : ModRegistry.PHOSPHOPHYLLITE.get();
    }

    private static MerchantOffer offer(boolean shepherd) {
        if (!(shepherd ? ModRegistry.DON_QUIXOTE : ModRegistry.PHOSPHOPHYLLITE).isPresent())
            return null;
        return new MerchantOffer(
                shepherd ? new ItemStack(Items.SHIELD) : new ItemStack(Items.ECHO_SHARD, 9),
                new ItemStack(shepherd ? Items.NETHERITE_SWORD : Items.AMETHYST_CLUSTER),
                new ItemStack(result(shepherd)),
                1,
                30,
                0F);
    }

    @SubscribeEvent
    public static void register(VillagerTradesEvent event) {
        var profession = event.getType();
        if (profession == VillagerProfession.FLETCHER
                && !ItemAcquisitionConfig.enabled("sun_chaser")) return;
        if (profession == VillagerProfession.SHEPHERD
                && !ItemAcquisitionConfig.enabled("don_quixote")) return;
        if (profession == VillagerProfession.MASON
                && !ItemAcquisitionConfig.enabled("phosphophyllite")) return;
        if (profession == VillagerProfession.FLETCHER) {
            if (!ModRegistry.SUN_CHASER.isPresent()) return;
            if (!event.getTrades().get(5).contains(FLETCHER))
                event.getTrades().get(5).add(FLETCHER);
            return;
        }
        if (profession != VillagerProfession.SHEPHERD && profession != VillagerProfession.MASON)
            return;
        if (!(profession == VillagerProfession.SHEPHERD
                        ? ModRegistry.DON_QUIXOTE
                        : ModRegistry.PHOSPHOPHYLLITE)
                .isPresent()) return;
        var listing = profession == VillagerProfession.SHEPHERD ? SHEPHERD : MASON;
        if (!event.getTrades().get(5).contains(listing)) event.getTrades().get(5).add(listing);
    }

    @SubscribeEvent
    public static void loaded(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide
                && event.getEntity() instanceof Villager villager
                && eligible(villager)) villager.getOffers();
    }

    private static boolean eligible(Villager villager) {
        var profession = villager.getVillagerData().getProfession();
        return villager.getVillagerData().getLevel() >= 5
                && (profession == VillagerProfession.SHEPHERD
                        || profession == VillagerProfession.MASON
                        || profession == VillagerProfession.FLETCHER);
    }

    public static void ensure(Villager villager, MerchantOffers offers) {
        if (villager.level().isClientSide || !eligible(villager)) return;
        if (villager.getVillagerData().getProfession() == VillagerProfession.FLETCHER) {
            if (!ModRegistry.SUN_CHASER.isPresent()) return;
            if (!ItemAcquisitionConfig.enabled("sun_chaser")) {
                BuiltInTrades.remove(offers, sunOffer());
                return;
            }
            boolean found = false;
            for (var iterator = offers.iterator(); iterator.hasNext(); ) {
                var offer = iterator.next();
                if (!RegisteredItems.is(offer.getResult(), ModRegistry.SUN_CHASER)
                        || !fixed(offer) || offer.getMaxUses() != 1 || offer.getXp() != 30
                        || offer.getPriceMultiplier() != 0F) continue;
                if (found) iterator.remove();
                else found = true;
            }
            if (!found) offers.add(sunOffer());
            return;
        }
        boolean shepherd =
                villager.getVillagerData().getProfession() == VillagerProfession.SHEPHERD;
        if (!(shepherd ? ModRegistry.DON_QUIXOTE : ModRegistry.PHOSPHOPHYLLITE).isPresent()) return;
        if (!ItemAcquisitionConfig.enabled(shepherd ? "don_quixote" : "phosphophyllite")) {
            BuiltInTrades.remove(offers, offer(shepherd));
            return;
        }
        boolean found = false;
        for (var iterator = offers.listIterator(); iterator.hasNext(); ) {
            var current = iterator.next();
            if (!current.getResult().is(result(shepherd))) continue;
            if (found) iterator.remove();
            else {
                found = true;
                if (!shepherd && !fixed(current)) {
                    var tag = current.createTag();
                    tag.put(
                            "buy",
                            new ItemStack(Items.ECHO_SHARD, 9)
                                    .save(new net.minecraft.nbt.CompoundTag()));
                    tag.put(
                            "buyB",
                            new ItemStack(Items.AMETHYST_CLUSTER)
                                    .save(new net.minecraft.nbt.CompoundTag()));
                    iterator.set(new MerchantOffer(tag));
                }
            }
        }
        if (!found) offers.add(offer(shepherd));
    }

    public static boolean fixed(MerchantOffer offer) {
        return (RegisteredItems.is(offer.getResult(), ModRegistry.SUN_CHASER)
                        && offer.getBaseCostA().is(sunCost())
                        && offer.getBaseCostA().getCount() == 1
                        && offer.getCostB()
                                .is(
                                        ModRegistry.ESSENCES
                                                .get(
                                                        com.thelongtravail.TravailAspect.FAR_REACH
                                                                .ordinal())
                                                .get())
                        && offer.getCostB().getCount() == 1)
                || (RegisteredItems.is(offer.getResult(), ModRegistry.DON_QUIXOTE)
                        && offer.getBaseCostA().is(Items.SHIELD)
                        && offer.getBaseCostA().getCount() == 1
                        && offer.getCostB().is(Items.NETHERITE_SWORD)
                        && offer.getCostB().getCount() == 1)
                || (RegisteredItems.is(offer.getResult(), ModRegistry.PHOSPHOPHYLLITE)
                        && offer.getBaseCostA().is(Items.ECHO_SHARD)
                        && offer.getBaseCostA().getCount() == 9
                        && offer.getCostB().is(Items.AMETHYST_CLUSTER)
                        && offer.getCostB().getCount() == 1);
    }

    private ArchaeologyTrades() {}
}
