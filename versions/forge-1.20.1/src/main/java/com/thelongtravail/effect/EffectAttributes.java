package com.thelongtravail.effect;

import com.thelongtravail.config.EffectConfig;
import com.thelongtravail.config.HolidayConfig;
import com.thelongtravail.network.TooltipConfigSync;
import com.thelongtravail.registry.ModRegistry;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.server.ServerLifecycleHooks;

// 注册属性模板时配置可能尚未加载。世界初始化起服务端直接读配置，远程客户端使用登录快照。
public final class EffectAttributes {
    public static double solar(int amplifier) {
        double multiplier = ServerLifecycleHooks.getCurrentServer() != null
                ? EffectConfig.FIRE_WEAKNESS.get()
                : TooltipConfigSync.decimal("effects.solar_flame.fireWeaknessMultiplier",
                        EffectConfig.DEFAULT_FIRE_WEAKNESS);
        return EffectNumbers.solarModifier(amplifier, multiplier);
    }

    public static double erosion(int amplifier) {
        double perLevel = ServerLifecycleHooks.getCurrentServer() != null
                ? HolidayConfig.SLOWNESS.get()
                : TooltipConfigSync.decimal("holiday.slow", HolidayConfig.DEFAULT_SLOWNESS);
        return EffectNumbers.erosionModifier(amplifier, perLevel);
    }

    // 只重建属性，不重新施加效果，保留剩余时间、隐藏效果和施加来源。
    public static void refresh(MinecraftServer server) {
        for (var level : server.getAllLevels()) {
            for (var entity : level.getAllEntities()) {
                if (!(entity instanceof LivingEntity living)) continue;
                refresh(living, living.getEffect(ModRegistry.SOLAR_FLAME.get()));
                refresh(living, living.getEffect(ModRegistry.SEA_SALT_EROSION.get()));
            }
        }
    }

    private static void refresh(LivingEntity entity, MobEffectInstance instance) {
        if (instance == null) return;
        var effect = instance.getEffect();
        effect.removeAttributeModifiers(entity, entity.getAttributes(), instance.getAmplifier());
        effect.addAttributeModifiers(entity, entity.getAttributes(), instance.getAmplifier());
    }

    private EffectAttributes() {}
}
