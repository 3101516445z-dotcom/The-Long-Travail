package com.thelongtravail.exploration;

import com.thelongtravail.TheLongTravail;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.CatVariant;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = TheLongTravail.MODID)
public final class MirageDojoCat {
    private static final String MARKER = "the_long_travail.mirage_dojo_cat";

    private MirageDojoCat() {}

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        // 原版在读取模板后会随机花色。进世界时消耗标记，只校正一次。
        if (event.getEntity() instanceof Cat cat
                && !event.getLevel().isClientSide
                && cat.removeTag(MARKER)) {
            cat.setVariant(BuiltInRegistries.CAT_VARIANT.getHolderOrThrow(CatVariant.CALICO));
        }
    }
}
