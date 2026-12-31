package com.thelongtravail.text;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class ActionMessages {
    private static final int RED = 0xFF5555;

    public static MutableComponent text(String key, Object... arguments) {
        return switch (key) {
            case "message.the_long_travail.homecoming.unavailable",
                    "message.the_long_travail.wayguide.unavailable" ->
                    red(key, Component.translatable("item.the_long_travail.the_long_travail"));
            case "message.the_long_travail.journey.no_diary",
                    "message.the_long_travail.affection.invalid",
                    "message.the_long_travail.mistletoe.player_target",
                    "message.the_long_travail.mistletoe.rejected",
                    "message.the_long_travail.last_affairs.no_death",
                    "message.the_long_travail.last_affairs.dimension",
                    "message.the_long_travail.last_affairs.failed" -> red(key);
            case "message.the_long_travail.homecoming.success",
                    "message.the_long_travail.renewal.success",
                    "message.the_long_travail.wayguide.invalid",
                    "message.the_long_travail.wayguide.no_targets" ->
                    body(key, title("item.the_long_travail.the_long_travail"));
            case "message.the_long_travail.wayguide.searching",
                    "message.the_long_travail.wayguide.busy",
                    "message.the_long_travail.wayguide.not_found",
                    "message.the_long_travail.wayguide.timeout",
                    "message.the_long_travail.wayguide.cancelled",
                    "message.the_long_travail.wayguide.error" ->
                    body(key, title("item.the_long_travail.wayguide"));
            case "message.the_long_travail.wayguide.above",
                    "message.the_long_travail.wayguide.below",
                    "message.the_long_travail.last_affairs.charging_spawn",
                    "message.the_long_travail.last_affairs.charging_death",
                    "message.the_long_travail.last_affairs.spawn",
                    "message.the_long_travail.last_affairs.death" -> body(key, title(key + ".target"));
            case "message.the_long_travail.growth.enabled",
                    "message.the_long_travail.growth.disabled" ->
                    toggle(key, "message.the_long_travail.growth.name");
            case "message.the_long_travail.lorentz.on",
                    "message.the_long_travail.lorentz.off" ->
                    toggle(key, "message.the_long_travail.lorentz.name");
            case "message.the_long_travail.sword_lantern.light_on",
                    "message.the_long_travail.sword_lantern.light_off" ->
                    toggle(key, "item.the_long_travail.sword_and_lantern");
            case "message.the_long_travail.wuchang.collection_on",
                    "message.the_long_travail.wuchang.collection_off" ->
                    toggle(key, "item.the_long_travail.wuchang");
            case "message.the_long_travail.icarus.flight_on",
                    "message.the_long_travail.icarus.flight_off" ->
                    toggle(key, "item.the_long_travail.icarus");
            case "message.the_long_travail.abundance.empty",
                    "message.the_long_travail.abundance.data_error",
                    "message.the_long_travail.abundance.failed" ->
                    body(key, red(key + ".error"), title("item.the_long_travail.liquefied_abundance"));
            case "message.the_long_travail.underground_velvet.failed" ->
                    body(key, red(key + ".error"), title("item.the_long_travail.underground_velvet"));
            case "message.the_long_travail.high_frequency_tremor.failure",
                    "message.the_long_travail.high_frequency_tremor.blacklisted" ->
                    body(key, red(key + ".error"),
                            title("item.the_long_travail.high_frequency_tremor"));
            case "message.the_long_travail.transfer.failed" -> body(key, red(key + ".error"));
            case "message.the_long_travail.transfer.enchantment_failed" ->
                    body(key, title(key + ".name", arguments[0]), red(key + ".error"));
            default -> {
                Object[] args = arguments.clone();
                for (int i = 0; i < args.length; i++) {
                    if (args[i] instanceof Component name)
                        args[i] = name.copy().withStyle(s -> s.withColor(TooltipStyle.TITLE_COLOR));
                }
                yield body(key, args);
            }
        };
    }

    public static Component canopy(Component mode, boolean cage, Component target,
            int nearby, int limit, String state) {
        String key = "message.the_long_travail.canopy.";
        var selection = mode.copy().withStyle(s -> s.withColor(TooltipStyle.ACCENT_COLOR));
        if (cage) selection.append(Component.literal(" → ").withStyle(net.minecraft.ChatFormatting.WHITE))
                .append(target == null ? Component.literal("×").withStyle(s -> s.withColor(RED))
                        : target.copy().withStyle(net.minecraft.ChatFormatting.YELLOW));
        var count = Component.literal(nearby + "/" + limit);
        if (nearby >= limit) count.withStyle(s -> s.withColor(RED));
        int color = switch (state) {
            case "disabled", "inactive" -> 0xAAAAAA;
            case "throttled" -> 0xFFFF55;
            case "dark" -> TooltipStyle.TITLE_COLOR;
            case "normal" -> TooltipStyle.ACCENT_COLOR;
            default -> RED;
        };
        var status = Component.translatable(key + state).withStyle(s -> s.withColor(color));
        return Component.translatable(key + "status", title("block.the_long_travail.treasure_beneath_the_canopy"),
                selection, count, status);
    }

    private static MutableComponent toggle(String key, String name) {
        boolean enabled = key.endsWith("on") || key.endsWith(".enabled");
        int color = enabled ? TooltipStyle.ACCENT_COLOR : RED;
        var state = Component.translatable(key + ".state").withStyle(s -> s.withColor(color));
        return body(key, title(name), state);
    }

    private static MutableComponent body(String key, Object... args) {
        return Component.translatable(key, args).withStyle(s -> s.withColor(TooltipStyle.BODY_COLOR));
    }

    private static MutableComponent title(String key, Object... args) {
        return Component.translatable(key, args).withStyle(s -> s.withColor(TooltipStyle.TITLE_COLOR));
    }

    private static MutableComponent red(String key, Object... args) {
        return Component.translatable(key, args).withStyle(s -> s.withColor(RED));
    }

    private ActionMessages() {}
}
