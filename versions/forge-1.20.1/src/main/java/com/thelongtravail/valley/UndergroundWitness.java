package com.thelongtravail.valley;

import com.thelongtravail.config.Ability;
import com.thelongtravail.api.TravailStateApi;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.network.TooltipConfigSync;
import com.thelongtravail.runtime.attributes.GroundSpeed;
import net.minecraft.world.entity.player.Player;
import java.util.UUID;

public final class UndergroundWitness {
    private static final UUID SPEED = UUID.fromString("0ede1e83-1c74-460d-8e78-7cc050e2b2b2");

    public static boolean active(Player player) {
        double height = TravailConfig.VALLEY_HEIGHT.get();
        if (player.level().isClientSide)
            height = TooltipConfigSync.decimal("deepValley.undergroundHeightThreshold", height);
        return Ability.underground.enabled(player.level().isClientSide)
                && player.getY() < height
                && TravailStateApi.hasDeepValleyWitness(player);
    }

    public static void update(Player player) {
        GroundSpeed.update(
                player,
                SPEED,
                active(player) ? TravailConfig.VALLEY_SPEED.get() : 0,
                "Deep Valley underground speed");
    }

    private UndergroundWitness() {}
}
