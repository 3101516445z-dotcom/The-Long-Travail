package com.thelongtravail;

import com.mojang.logging.LogUtils;
import com.thelongtravail.config.storage.ConfigFiles;
import com.thelongtravail.config.ConfigReloadCoordinator;
import com.thelongtravail.event.TravailEvents;
import com.thelongtravail.network.TravailNetwork;
import com.thelongtravail.registry.ModRegistry;

import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;


import org.slf4j.Logger;

@Mod(TheLongTravail.MODID)
public class TheLongTravail {
    public static final String MODID = "the_long_travail";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TheLongTravail(IEventBus modBus, net.neoforged.fml.ModContainer container) {
        com.thelongtravail.underworld.CursedBookIngredient.register(modBus);
        ModRegistry.register(modBus);
        modBus.addListener(TravailNetwork::register);
        ConfigFiles.register(container);
        NeoForge.EVENT_BUS.register(new TravailEvents());
    }
}
