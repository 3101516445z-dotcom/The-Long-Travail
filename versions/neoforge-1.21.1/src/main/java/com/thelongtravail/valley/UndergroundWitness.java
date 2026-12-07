package com.thelongtravail.valley;

import com.thelongtravail.config.Ability;
import com.thelongtravail.api.TravailStateApi;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.network.TooltipConfigSync;
import com.thelongtravail.runtime.attributes.GroundSpeed;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;

public final class UndergroundWitness {
    private static final ResourceLocation SPEED =
            ResourceLocation.fromNamespaceAndPath("the_long_travail", "underground_witness_speed");

    public static boolean active(Player player) {
        double height = TravailConfig.VALLEY_HEIGHT.get();
        if (player.level().isClientSide)
            height = TooltipConfigSync.decimal("deepValley.undergroundHeightThreshold", height);
        return Ability.underground.enabled(player.level().isClientSide)
                && player.getY() < height
                && TravailStateApi.hasDeepValleyWitness(player);
    }

    public static void update(Player player) {
        GroundSpeed.update(player, SPEED, active(player) ? TravailConfig.VALLEY_SPEED.get() : 0);
    }

    private UndergroundWitness() {}
}
