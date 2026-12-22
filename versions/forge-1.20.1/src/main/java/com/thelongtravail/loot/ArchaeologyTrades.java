package com.thelongtravail.loot;

import com.thelongtravail.config.ItemAcquisitionConfig;
import com.thelongtravail.registry.RegisteredItems;

import com.thelongtravail.TheLongTravail;
import com.thelongtravail.registry.ModRegistry;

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

    private static MerchantOffer sunOffer() {
        if (!ModRegistry.ICARUS.isPresent() || !ModRegistry.SUN_CHASER.isPresent()) return null;
        return new MerchantOffer(
                new ItemStack(ModRegistry.ICARUS.get()),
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
            if (!ModRegistry.ICARUS.isPresent() || !ModRegistry.SUN_CHASER.isPresent()) return;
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
            if (!ModRegistry.ICARUS.isPresent() || !ModRegistry.SUN_CHASER.isPresent()) return;
            if (!ItemAcquisitionConfig.enabled("sun_chaser")) {
                BuiltInTrades.remove(offers, sunOffer());
                return;
            }
            boolean found = false;
            for (var iterator = offers.iterator(); iterator.hasNext(); ) {
                var offer = iterator.next();
                if (!RegisteredItems.is(offer.getResult(), ModRegistry.SUN_CHASER)) continue;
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
                        && RegisteredItems.is(offer.getBaseCostA(), ModRegistry.ICARUS)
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
