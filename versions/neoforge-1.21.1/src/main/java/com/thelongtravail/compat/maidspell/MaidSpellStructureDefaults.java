package com.thelongtravail.compat.maidspell;

import com.thelongtravail.TravailAspect;

import java.util.List;

public final class MaidSpellStructureDefaults {
    public static List<String> structures(TravailAspect aspect) {
        return switch (aspect) {
            case FLOURISHING ->
                    List.of(
                            "touhou_little_maid_spell:hidden_cherry_tree",
                            "touhou_little_maid_spell:elven_realm");
            case UNDERWORLD -> List.of("touhou_little_maid_spell:fallen_sanctum");
            default -> List.of();
        };
    }

    private static final java.util.Map<
                    TravailAspect, net.neoforged.neoforge.common.ModConfigSpec.BooleanValue>
            ADDED = new java.util.EnumMap<>(TravailAspect.class);

    public static void define(
            net.neoforged.neoforge.common.ModConfigSpec.Builder builder, TravailAspect aspect) {
        if (!structures(aspect).isEmpty())
            ADDED.put(
                    aspect, builder.define("presets.exploration.maidSpellStructuresAdded", false));
    }

    public static void starting(net.neoforged.neoforge.event.server.ServerStartingEvent event) {
        var registry =
                event.getServer()
                        .registryAccess()
                        .registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
        ADDED.forEach(
                (aspect, marker) -> {
                    if (marker.get()) return;
                    var available =
                            structures(aspect).stream()
                                    .filter(
                                            id ->
                                                    registry.containsKey(
                                                            net.minecraft.resources.ResourceLocation
                                                                    .parse(id)))
                                    .toList();
                    if (available.isEmpty()) return;
                    var pool = com.thelongtravail.config.TravailConfig.STRUCTURE_POOLS.get(aspect);
                    var entries = new java.util.ArrayList<String>(pool.get());
                    for (String id : available)
                        if (entries.stream()
                                .noneMatch(entry -> entry.split("\\|", 2)[0].trim().equals(id)))
                            entries.add(id + "|@structure." + id.replace(':', '.') + "|1");
                    pool.set(entries);
                    marker.set(true);
                    marker.save();
                });
        com.thelongtravail.journey.RequirementPools.invalidate();
    }

    private MaidSpellStructureDefaults() {}
}
