package com.thelongtravail.abyss.holiday;

import com.thelongtravail.config.HolidayConfig;
import com.thelongtravail.network.TooltipConfigSync;
import com.thelongtravail.registry.ModRegistry;
import com.thelongtravail.runtime.effects.TravailEffectActions;
import com.thelongtravail.runtime.pools.EffectSelection;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class HolidayEffects {
    // 配置加载前查询属性模板时使用默认减速比例。
    private static double slowdown = HolidayConfig.DEFAULT_SLOWNESS;
    private static Pools server = new Pools(Map.of());
    private static Pools client;
    private static long revision = -1;

    record Pools(Map<String, MobEffect> effects) {
        MobEffectCategory category(String id) {
            var effect = effects.get(id);
            return effect == null ? MobEffectCategory.NEUTRAL : effect.getCategory();
        }
    }

    public static MobEffect erosion() {
        return new MobEffect(MobEffectCategory.HARMFUL, 0x78BDCC) {
            @Override
            public double getAttributeModifierValue(int amplifier, AttributeModifier modifier) {
                return slow(amplifier);
            }
        }.addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                "90d334c4-b652-4a33-b62b-1914f8140016", 0,
                AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    private static double slow(int amplifier) {
        return -Math.min(1, (1.0 + amplifier) * slowdown);
    }

    public static void reload() {
        slowdown = HolidayConfig.SLOWNESS.get();
        server = pools(HolidayConfig.EROSION_ALLOW.get(), HolidayConfig.EROSION_DENY.get(),
                HolidayConfig.CARNIVAL_ALLOW.get(), HolidayConfig.CARNIVAL_DENY.get());
    }

    // 只同步名单，客户端每次收到新配置时才重建。单人游戏也不覆盖服务端池。
    static Pools display() {
        long current = TooltipConfigSync.revision();
        if (current != revision) {
            var allow = TooltipConfigSync.pool("holiday.erosionAllow", null);
            client = allow == null ? null : pools(allow,
                    TooltipConfigSync.pool("holiday.erosionDeny", List.of()),
                    TooltipConfigSync.pool("holiday.carnivalAllow", List.of()),
                    TooltipConfigSync.pool("holiday.carnivalDeny", List.of()));
            revision = current;
        }
        return client == null ? server : client;
    }

    private static Pools pools(List<? extends String> erosionAllow, List<? extends String> erosionDeny,
            List<? extends String> carnivalAllow, List<? extends String> carnivalDeny) {
        var effects = new HashMap<String, MobEffect>();
        select(effects, MobEffectCategory.HARMFUL, erosionAllow, erosionDeny);
        select(effects, MobEffectCategory.BENEFICIAL, carnivalAllow, carnivalDeny);
        return new Pools(Map.copyOf(effects));
    }

    private static void select(Map<String, MobEffect> effects, MobEffectCategory category,
            List<? extends String> whitelist, List<? extends String> blacklist) {
        var name = category == MobEffectCategory.HARMFUL ? "sea salt erosion" : "holiday carnival";
        for (var effect : EffectSelection.select(name, whitelist, blacklist)) {
            if (effect == ModRegistry.HOLIDAY_CARNIVAL.get() || effect == ModRegistry.SEA_SALT_EROSION.get()
                    || effect.getCategory() != category) continue;
            try {
                if (!effect.isInstantenous())
                    effects.put(ForgeRegistries.MOB_EFFECTS.getKey(effect).toString(), effect);
            } catch (RuntimeException failure) {
                com.thelongtravail.common.RuntimeFailures.report(
                        "holiday effect " + ForgeRegistries.MOB_EFFECTS.getKey(effect), failure);
            }
        }
    }

    static List<MobEffect> collected(ItemStack stack, MobEffectCategory category) {
        return HolidayCollection.ids(stack).map(server.effects()::get)
                .filter(effect -> effect != null && effect.getCategory() == category).toList();
    }

    static void roll(LivingEntity target, List<MobEffect> pool, double seconds) {
        if (pool.isEmpty()) return;
        var effect = pool.get(target.getRandom().nextInt(pool.size()));
        // 只通过正常施加路径，让免疫和穷遐提级各自生效。
        target.addEffect(new MobEffectInstance(effect, ticks(seconds), 0));
    }

    static int ticks(double seconds) {
        return TravailEffectActions.secondsToTicks(seconds);
    }

    private HolidayEffects() {}
}
