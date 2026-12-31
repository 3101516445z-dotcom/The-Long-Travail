package com.thelongtravail.compat.youkaishomecoming;

import java.util.List;

public final class YoukaisHomecomingEffectDefaults {
    private static final List<String> EFFECTS =
            List.of(
                    "youkaishomecoming:caffeinated|2|1",
                    "youkaishomecoming:tea_polyphenols|2|1",
                    "youkaishomecoming:refreshing|1|1",
                    "youkaishomecoming:smoothing|1|1",
                    "youkaishomecoming:thick|1|1");

    public static List<String> farReach() {
        return EFFECTS;
    }

    public static List<String> deepValley() {
        return EFFECTS;
    }

    private YoukaisHomecomingEffectDefaults() {}
}
