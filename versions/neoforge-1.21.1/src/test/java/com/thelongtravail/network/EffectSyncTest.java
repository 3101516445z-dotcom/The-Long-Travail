package com.thelongtravail.network;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.effect.EffectNumbers;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Map;

public final class EffectSyncTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void verify(java.nio.file.Path directory) throws Exception {
        var isolated = java.nio.file.Files.createTempDirectory(directory, "registration-");
        net.neoforged.fml.loading.FMLPaths.loadAbsolutePaths(isolated);
        for (var entry : TravailConfig.SPECS.entrySet()) {
            var file = entry.getKey();
            var spec = entry.getValue();
            var config = CommentedConfig.inMemory();
            spec.correct(config);
            if (file.equals("effects.toml")) {
                check(config.valueMap().size() == 10, "Effect groups");
                check(Double.valueOf(2.5).equals(config.get("solar_flame.fireWeaknessMultiplier")),
                        "Solar I");
                config.set("solar_flame.fireWeaknessMultiplier", 3.75);
                config.set("sea_salt_erosion.slowdownPerLevel", .31);
                config.set("mistletoe.damageBonusPerLevel", .07);
                config.set("visual_deprivation.fadeInTicks", 21);
                config.set("among_all_things.immuneToKill", false);
                config.set("revival.speedReduction", .25);
                config.set("physical_purification.maxReduction", .67);
                config.set("magic_purification.reductionPerLevel", .11);
                config.set("hatred_fire.onHitSeconds", 6);
                config.set("mara_transformation.witherLevel", 4);
            }
            var constructor = Class.forName("net.neoforged.fml.config.LoadedConfig")
                    .getDeclaredConstructor(CommentedConfig.class, java.nio.file.Path.class,
                            net.neoforged.fml.config.ModConfig.class);
            constructor.setAccessible(true);
            spec.acceptConfig((net.neoforged.fml.config.IConfigSpec.ILoadedConfig)
                    constructor.newInstance(config, isolated.resolve(file), null));
        }
        var values = TooltipConfigSync.serverValues();
        var snapshot = new TooltipConfigCodec.Snapshot(values, Map.of());
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            TooltipConfigCodec.encode(snapshot, buffer);
            var received = TooltipConfigCodec.decode(buffer);
            check(received.equals(snapshot), "Tooltip codec round trip");
            TooltipConfigSync.accept(received.values(), received.pools());
            int synced = 0;
            for (var key : values.keySet()) {
                if (key.startsWith("effects.") || key.startsWith("visual.")
                        || key.startsWith("deepValley.visualDeprivationFade")
                        || (key.startsWith("floral.mistletoe.") && !key.endsWith(".durationSeconds"))
                        || key.equals("holiday.slow")) synced++;
            }
            check(synced == 34, "Effect settings in snapshot: " + synced);
            expect("effects.solar_flame.fireWeaknessMultiplier", 3.75);
            expect("holiday.slow", .31);
            expect("floral.mistletoe.damageBonusPerLevel", .07);
            expect("deepValley.visualDeprivationFadeInTicks", 21);
            expect("effects.among_all_things.immuneToKill", 0);
            expect("effects.revival.speedReduction", .25);
            expect("effects.physical_purification.maxReduction", .67);
            expect("effects.magic_purification.reductionPerLevel", .11);
            expect("effects.hatred_fire.onHitSeconds", 6);
            expect("effects.mara_transformation.witherLevel", 4);
            String fire = "effects.solar_flame.fireWeaknessMultiplier";
            TooltipConfigSync.accept(Map.of(fire, 4.0, "effects.mara_transformation.witherLevel", 3.0,
                    "effects.magic_purification.maxReduction", .78), Map.of());
            com.thelongtravail.client.catalog.EffectCardsTest.verify();
            expect(fire, 4);
            TooltipConfigSync.reset();
            check(TooltipConfigSync.decimal(fire, 2.5) == 2.5, "Disconnect reset");
        } finally {
            buffer.release();
        }
        check(EffectNumbers.solarModifier(0, 2.5) == 1.5, "Solar I modifier");
        check(EffectNumbers.solarModifier(1, 3.75) == 19, "Solar II unchanged");
        check(EffectNumbers.erosionModifier(1, .31) == -.62, "Erosion per level");
        check(EffectNumbers.erosionModifier(19, .31) == -1, "Erosion cap");
        check(Math.abs(EffectNumbers.remaining(9, .10, .99) - .01) < 1e-12, "Default cap");
        check(Math.abs(EffectNumbers.remaining(2, .11, .67) - .67) < 1e-12, "Custom reduction");
        check(EffectNumbers.remaining(Integer.MAX_VALUE, 1, 1) == 0, "Overflow-safe cap");
        System.out.println("Effect sync and calculations passed, numeric keys: " + values.size());
    }

    private static void expect(String key, double value) {
        check(TooltipConfigSync.decimal(key, -1) == value, key);
    }

    private EffectSyncTest() {}
}
