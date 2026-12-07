package com.thelongtravail.runtime.attributes;

import com.thelongtravail.config.Ability;
import com.thelongtravail.TravailAspect;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.journey.LongTravailData;
import com.thelongtravail.journey.PlayerJourneyData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public interface WitnessAttributes {
    void travail$setWitnessAttributes(int health, float threshold, float armor, float toughness);

    static void update(ServerPlayer player, ItemStack diary) {
        boolean flourishing =
                !diary.isEmpty()
                        && Ability.healthGrowth.enabled()
                        && LongTravailData.hasWitness(diary, TravailAspect.FLOURISHING);
        boolean farReach =
                !diary.isEmpty()
                        && Ability.armorFloor.enabled()
                        && LongTravailData.hasWitness(diary, TravailAspect.FAR_REACH);
        ((WitnessAttributes) player)
                .travail$setWitnessAttributes(
                        flourishing
                                ? FlourishingBonus.extraHealth(
                                        PlayerJourneyData.discoveredBiomeCount(player),
                                        TravailConfig.BIOMES_PER_HEALTH_STEP.get())
                                : 0,
                        farReach ? TravailConfig.FAR_ARMOR_HEALTH_THRESHOLD.get().floatValue() : 0,
                        farReach ? TravailConfig.FAR_ARMOR_FLOOR.get().floatValue() : 0,
                        farReach ? TravailConfig.FAR_TOUGHNESS_FLOOR.get().floatValue() : 0);
    }
}
