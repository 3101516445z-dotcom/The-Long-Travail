package com.thelongtravail.compat.attributeslib;

import com.electronwill.nightconfig.core.CommentedConfig;
import java.util.ArrayList;
import java.util.List;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class AttributesLibEffectDefaults {
    private static final String MARKER = "presets.witness.apothic_attributes.positiveEffectsAdded";
    private static final String POOL = "travail.witness.positiveEffects";
    private static final String EFFECT = "apothic_attributes:vitality";

    public static void define(ModConfigSpec.Builder builder) {
        builder.comment("Whether Bursting Vitality has been added to this witness effect pool.")
                .define(MARKER, false);
    }

    public static boolean apply(CommentedConfig config) {
        if (!config.contains(MARKER)
                || Boolean.TRUE.equals(config.get(MARKER))
                || !ModList.get().isLoaded("apothic_attributes")) return false;
        var entries = new ArrayList<>(config.<List<String>>get(POOL));
        if (entries.stream().noneMatch(entry -> entry.split("\\|", 2)[0].trim().equals(EFFECT)))
            entries.add(EFFECT + "|4|1");
        config.set(POOL, entries);
        config.set(MARKER, true);
        return true;
    }

    private AttributesLibEffectDefaults() {}
}
