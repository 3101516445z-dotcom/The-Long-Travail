package com.thelongtravail.config;

import static com.thelongtravail.config.TravailDefinitionSupport.integer;

import net.minecraftforge.common.ForgeConfigSpec;

// 视觉剥夺的画面参数。施加概率和持续时间仍由来源决定。
record VisualDeprivationDefinition(
        ForgeConfigSpec.IntValue valleyVisualDeprivationFadeInTicks,
        ForgeConfigSpec.IntValue valleyVisualDeprivationFadeOutTicks,
        ForgeConfigSpec.DoubleValue visualDarkening,
        ForgeConfigSpec.DoubleValue visualOpacity,
        ForgeConfigSpec.DoubleValue visualRadius,
        ForgeConfigSpec.DoubleValue visualSoftness,
        ForgeConfigSpec.DoubleValue visualDistanceStart,
        ForgeConfigSpec.DoubleValue visualDistanceEnd,
        ForgeConfigSpec.DoubleValue visualPulsePeriod,
        ForgeConfigSpec.DoubleValue visualPulseDepth,
        ForgeConfigSpec.BooleanValue visualDistanceEnabled,
        ForgeConfigSpec.BooleanValue visualPulseRadius,
        ForgeConfigSpec.IntValue visualRefreshTicks,
        ForgeConfigSpec.IntValue visualClearTicks) {
    static VisualDeprivationDefinition define(ForgeConfigSpec.Builder builder) {
        ForgeConfigSpec.IntValue valleyVisualDeprivationFadeInTicks =
                integer(
                        builder,
                        "visual_deprivation.fadeInTicks",
                        30,
                        0,
                        100,
                        "视觉剥夺的淡入时间，单位：游戏刻；淡入与淡出时间之和超过总持续时间时，按比例缩短。",
                        "Visual Deprivation fade-in duration, in game ticks. If fade-in and"
                                + " fade-out together exceed the total duration, both are shortened"
                                + " proportionally.");
        ForgeConfigSpec.IntValue valleyVisualDeprivationFadeOutTicks =
                integer(
                        builder,
                        "visual_deprivation.fadeOutTicks",
                        30,
                        0,
                        100,
                        "视觉剥夺的淡出时间，单位：游戏刻；淡入与淡出时间之和超过总持续时间时，按比例缩短。",
                        "Visual Deprivation fade-out duration, in game ticks. If fade-in and"
                                + " fade-out together exceed the total duration, both are shortened"
                                + " proportionally.");
        ForgeConfigSpec.DoubleValue visualDarkening =
                builder.comment(
                                "世界画面的整体变暗比例；0表示不变暗，1表示全黑。",
                                "Overall world darkening fraction; 0 leaves the view unchanged, and"
                                        + " 1 makes it completely black.")
                        .defineInRange(
                                "visual_deprivation.worldDarkening", 0.65D, 0.0D, 1.0D);
        ForgeConfigSpec.DoubleValue visualOpacity =
                builder.comment(
                                "屏幕外围的遮蔽强度；0表示关闭外围遮蔽。",
                                "Strength of the peripheral screen mask; 0 disables it.")
                        .defineInRange(
                                "visual_deprivation.peripheralOpacity", 0.98D, 0.0D, 1.0D);
        ForgeConfigSpec.DoubleValue visualRadius =
                builder.comment(
                                "屏幕中央清晰区域的椭圆半径；1表示横向和纵向均延伸至屏幕边缘，不改变实际视野角度（FOV）。",
                                "Elliptical radius of the clear central area. 1 reaches the screen"
                                        + " edges horizontally and vertically. Does not change the"
                                        + " actual field of view (FOV).")
                        .defineInRange("visual_deprivation.clearRadius", 0.45D, 0.0D, 2.0D);
        ForgeConfigSpec.DoubleValue visualSoftness =
                builder.comment(
                                "外围遮蔽边缘的过渡宽度。",
                                "Transition width at the edge of the peripheral mask.")
                        .defineInRange(
                                "visual_deprivation.edgeSoftness", 0.45D, 0.01D, 2.0D);
        ForgeConfigSpec.DoubleValue visualDistanceStart =
                builder.comment(
                                "距离雾的起始距离，单位：方块；自动限制为不超过结束距离。",
                                "Distance at which the distance veil starts, in blocks,"
                                        + " automatically capped at its end distance.")
                        .defineInRange(
                                "visual_deprivation.distanceVeilStart",
                                1.25D,
                                0.0D,
                                1024.0D);
        ForgeConfigSpec.DoubleValue visualDistanceEnd =
                builder.comment(
                                "距离雾的结束距离，单位：方块；使用光影包时，显示效果可能不同。",
                                "Distance at which the distance veil ends, in blocks. Shader packs"
                                        + " may change its appearance.")
                        .defineInRange(
                                "visual_deprivation.distanceVeilEnd", 5.0D, 0.1D, 4096.0D);
        ForgeConfigSpec.DoubleValue visualPulsePeriod =
                builder.comment(
                                "视觉强度的波动周期，单位：秒。",
                                "Period of visual intensity fluctuations, in seconds.")
                        .defineInRange(
                                "visual_deprivation.pulsePeriodSeconds", 4.0D, 0.1D, 120.0D);
        ForgeConfigSpec.DoubleValue visualPulseDepth =
                builder.comment(
                                "视觉强度的波动幅度；0表示不波动，0.2表示在80%至100%强度之间波动。",
                                "Amplitude of visual intensity fluctuations; 0 disables"
                                        + " fluctuations, and 0.2 varies intensity between 80% and"
                                        + " 100%.")
                        .defineInRange("visual_deprivation.pulseDepth", 0.0D, 0.0D, 1.0D);
        ForgeConfigSpec.BooleanValue visualDistanceEnabled =
                builder.comment(
                                "启用距离雾；关闭后仍保留屏幕遮蔽。",
                                "Enable the distance veil. Disabling it preserves screen masking.")
                        .define("visual_deprivation.distanceVeilEnabled", true);
        ForgeConfigSpec.BooleanValue visualPulseRadius =
                builder.comment(
                                "视觉强度减弱时，同步扩大屏幕中央的清晰区域。",
                                "Expand the clear central area as visual intensity decreases.")
                        .define("visual_deprivation.pulseAffectsRadius", false);
        ForgeConfigSpec.IntValue visualRefreshTicks =
                builder.comment(
                                "淡出期间再次触发时，恢复遮蔽强度所需的游戏刻数。",
                                "Game ticks needed to restore mask intensity when the effect is"
                                        + " triggered again during fade-out.")
                        .defineInRange("visual_deprivation.refreshBlendTicks", 5, 0, 100);
        ForgeConfigSpec.IntValue visualClearTicks =
                builder.comment(
                                "通过饮用牛奶等方式主动解除视觉剥夺后，遮蔽画面逐渐消退所需的时间，单位：游戏刻。视觉剥夺状态本身会立即解除。",
                                "Time for the visual mask to fade after Visual Deprivation is"
                                        + " actively removed, for example by drinking milk, in game"
                                        + " ticks. The status effect itself is removed immediately.")
                        .defineInRange("visual_deprivation.clearFadeOutTicks", 4, 0, 100);
        return new VisualDeprivationDefinition(
                valleyVisualDeprivationFadeInTicks,
                valleyVisualDeprivationFadeOutTicks,
                visualDarkening,
                visualOpacity,
                visualRadius,
                visualSoftness,
                visualDistanceStart,
                visualDistanceEnd,
                visualPulsePeriod,
                visualPulseDepth,
                visualDistanceEnabled,
                visualPulseRadius,
                visualRefreshTicks,
                visualClearTicks);
    }
}
