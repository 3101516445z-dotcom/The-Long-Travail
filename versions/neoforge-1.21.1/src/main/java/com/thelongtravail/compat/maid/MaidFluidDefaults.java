package com.thelongtravail.compat.maid;

import java.util.List;

public final class MaidFluidDefaults {
    public record Rule(String mod, List<String> items, String flag) {}

    public static List<Rule> rules() {
        return List.of(
                new Rule(
                        "touhou_little_maid",
                        List.of(
                                "touhou_little_maid:smart_slab_init",
                                "touhou_little_maid:smart_slab_has_maid"),
                        "maidSoulAdded"),
                new Rule(
                        "touhou_little_maid_personality",
                        List.of("touhou_little_maid_personality:monster_battle_device"),
                        "monsterBattleDeviceAdded"));
    }

    public static void starting(net.neoforged.neoforge.event.server.ServerStartingEvent event) {
        var marker = com.thelongtravail.config.AbyssItemsConfig.MAID_SOUL_ADDED;
        if (marker.get()) return;
        var items =
                rules().stream()
                        .filter(rule -> rule.mod().equals("touhou_little_maid"))
                        .findFirst()
                        .orElseThrow()
                        .items();
        if (!items.stream()
                .allMatch(
                        id ->
                                net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(
                                        net.minecraft.resources.ResourceLocation.parse(id))))
            return;
        var blacklist = com.thelongtravail.config.AbyssItemsConfig.BLACKLIST;
        var entries = new java.util.ArrayList<String>(blacklist.get());
        for (String id : items) if (!entries.contains(id)) entries.add(id);
        blacklist.set(entries);
        marker.set(true);
        marker.save();
    }

    private MaidFluidDefaults() {}
}
