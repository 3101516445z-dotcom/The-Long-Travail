package com.thelongtravail.compat.l2complements;

import java.util.List;

public final class L2ComplementsGoldenAgeDefaults {
    public static List<String> enchantmentBlacklist() {
        return List.of(
                "l2complements:projectile_immunity",
                "l2complements:fire_immunity",
                "l2complements:environment_immunity",
                "l2complements:explosion_immunity",
                "l2complements:magic_immunity",
                "l2complements:invincible");
    }

    private L2ComplementsGoldenAgeDefaults() {}
}
