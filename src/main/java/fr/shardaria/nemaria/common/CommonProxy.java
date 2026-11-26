package fr.shardaria.nemaria.common;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.Tags;
import fr.shardaria.nemaria.common.config.NemariaConfig;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        NemariaConfig.synchronizeConfiguration(event.getSuggestedConfigurationFile());
        Nemaria.LOG.info("Loading {} version {}", Nemaria.NAME, Tags.VERSION);
    }

    public void init(FMLInitializationEvent event) {}

    public void postInit(FMLPostInitializationEvent event) {}

    public void serverStarting(FMLServerStartingEvent event) {}
}
