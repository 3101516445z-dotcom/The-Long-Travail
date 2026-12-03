package com.thelongtravail.flourishing;

import com.thelongtravail.TravailAspect;
import com.thelongtravail.config.ModeEffectRules;
import com.thelongtravail.equipment.TravailCurios;
import com.thelongtravail.journey.LongTravailData;
import net.minecraft.world.entity.player.Player;

public final class FlourishingHunger {
    public interface FoodOwner {
        void travail$bindOwner(Player player);
    }

    public static boolean applies(Player player, boolean witness) {
        if (player == null || !ModeEffectRules.diaryApplies(player)) return false;
        var diary = TravailCurios.stack(player);
        return !diary.isEmpty() && LongTravailData.hasWitness(diary, TravailAspect.FLOURISHING) == witness;
    }

    private FlourishingHunger() {}
}
