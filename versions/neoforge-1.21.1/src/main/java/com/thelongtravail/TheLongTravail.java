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
        com.thelongtravail.registry.AcquisitionCondition.register(modBus);
        var mods = net.neoforged.fml.ModList.get();
        com.thelongtravail.compat.OptionalCompatState.GRAVESTONE.check(
                mods.isLoaded("gravestone"), () -> true);
        com.thelongtravail.compat.OptionalCompatState.CAELUS.check(
                mods.isLoaded("caelus"), () -> true);
        if (mods.isLoaded("touhou_little_maid")) {
            com.thelongtravail.integration.MaidIntegration.install(
                    new com.thelongtravail.compat.maid.MaidIntegrationProvider());
            com.thelongtravail.compat.maid.MaidAccessories.init();
            modBus.addListener(com.thelongtravail.config.defaults.PerfectFluidCompatDefaults::loaded);
            NeoForge.EVENT_BUS.addListener(
                    com.thelongtravail.config.defaults.PerfectFluidCompatDefaults::starting);
        }
        com.thelongtravail.compat.fluid.FluidStorageAdapters.initialize();
        ModRegistry.register(modBus);
        if (mods.isLoaded("goety")) modBus.addListener(com.thelongtravail.compat.goety.FocusStaff::register);
        modBus.addListener(TravailNetwork::register);
        modBus.addListener(com.thelongtravail.config.defaults.BiomeCompatDefaults::loaded);
        NeoForge.EVENT_BUS.addListener(
                com.thelongtravail.config.defaults.BiomeCompatDefaults::starting);
        modBus.addListener(com.thelongtravail.config.defaults.StructureCompatDefaults::loaded);
        NeoForge.EVENT_BUS.addListener(
                com.thelongtravail.config.defaults.StructureCompatDefaults::starting);
        modBus.addListener(com.thelongtravail.config.defaults.EffectCompatDefaults::loaded);
        NeoForge.EVENT_BUS.addListener(
                com.thelongtravail.config.defaults.EffectCompatDefaults::starting);
        modBus.addListener(com.thelongtravail.config.defaults.RewardCompatDefaults::loaded);
        NeoForge.EVENT_BUS.addListener(
                com.thelongtravail.config.defaults.RewardCompatDefaults::starting);
        modBus.addListener(com.thelongtravail.config.defaults.AquaticEntityCompatDefaults::loaded);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                com.thelongtravail.config.defaults.AquaticEntityCompatDefaults::starting);
        modBus.addListener(com.thelongtravail.config.defaults.GoldenAgeCompatDefaults::loaded);
        NeoForge.EVENT_BUS.addListener(
                com.thelongtravail.config.defaults.GoldenAgeCompatDefaults::starting);
        ConfigFiles.register(container);
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient())
            com.thelongtravail.client.config.TravailConfigScreen.register(container);
        NeoForge.EVENT_BUS.register(new TravailEvents());
    }
}
