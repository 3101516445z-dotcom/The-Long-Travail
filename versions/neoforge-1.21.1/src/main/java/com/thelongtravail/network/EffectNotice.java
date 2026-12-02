package com.thelongtravail.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record EffectNotice(ResourceLocation effect, Kind kind, long serial, long batch) implements CustomPacketPayload {
        public static final Type<EffectNotice> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "effect_notice"));
        @Override public Type<EffectNotice> type() { return TYPE; }

    public enum Kind {
        GAIN,
        CLEAR,
        MALICE_CLEAR,
        EXPIRE,
        RESET,
        DIAGNOSE
    }

    public boolean gain() {
        return kind == Kind.GAIN;
    }

    public static java.util.function.Consumer<EffectNotice> receiver = notice -> {};
}
