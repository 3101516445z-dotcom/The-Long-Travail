package com.thelongtravail.client.catalog;

import java.util.Arrays;

// 离线测试只校验传给语言组件的实参，不依赖原版客户端资源包。
public final class EffectCardsTest {
    public static void verify() {
        card("solar_flame", "4");
        card("mara_transformation", "15", "Ⅲ", "5", "5");
        card("magic_purification", "11", "78");
        card("physical_purification", "10", "67");
        card("revival", "99", "25");
        card("hatred_fire", "6");
    }

    private static void card(String id, String... expected) {
        var actual = EffectCards.arguments(id);
        if (!Arrays.equals(actual, expected))
            throw new AssertionError("Glossary " + id + " " + Arrays.toString(actual));
    }

    private EffectCardsTest() {}
}
