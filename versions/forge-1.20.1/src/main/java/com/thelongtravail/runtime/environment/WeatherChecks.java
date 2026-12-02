package com.thelongtravail.runtime.environment;

import com.thelongtravail.abyss.rain.PrecipitationScope;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

// 直接读取天气状态，不维护跨刻缓存；露天、维度例外与物品生效条件由调用方决定。
public final class WeatherChecks {
    public static boolean isRaining(Level level) {
        return level.getLevelData().isRaining();
    }

    public static boolean isThundering(Level level) {
        return level.getLevelData().isThundering();
    }

    public static boolean hasPrecipitationWeather(Level level) {
        return isRaining(level) || isThundering(level);
    }

    public static boolean isClear(Level level) {
        return !hasPrecipitationWeather(level);
    }

    // 返回当地可用的降水类型，不代表此刻正在降水；保留唤雨对干旱、降雪群系的覆盖。
    public static Biome.Precipitation precipitationAt(Level level, BlockPos pos) {
        try (var scope = new PrecipitationScope(level)) {
            return level.getBiome(pos).value().getPrecipitationAt(pos);
        }
    }

    private WeatherChecks() {}
}
