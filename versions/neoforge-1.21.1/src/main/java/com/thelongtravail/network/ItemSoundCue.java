package com.thelongtravail.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.thelongtravail.TravailAspect;

public enum ItemSoundCue implements CustomPacketPayload {
    HOMECOMING,
    RENEWAL,
    FLOURISHING,
    ABYSS,
    FAR_REACH,
    DEEP_VALLEY,
    UNDERWORLD,
    BOUNDLESS;
        public static final Type<ItemSoundCue> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "item_sound_cue"));
        @Override public Type<ItemSoundCue> type() { return TYPE; }

    public static java.util.function.Consumer<ItemSoundCue> receiver = cue -> {};

    public static ItemSoundCue stone(TravailAspect aspect) {
        return switch (aspect) {
            case FLOURISHING -> FLOURISHING;
            case ABYSS -> ABYSS;
            case FAR_REACH -> FAR_REACH;
            case DEEP_VALLEY -> DEEP_VALLEY;
            case UNDERWORLD -> UNDERWORLD;
            case BOUNDLESS -> BOUNDLESS;
        };
    }
}
