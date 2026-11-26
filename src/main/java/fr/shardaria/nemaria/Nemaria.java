package fr.shardaria.nemaria;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import fr.shardaria.nemaria.common.CommonProxy;

@Mod(modid = Nemaria.MODID, version = Tags.VERSION, name = Nemaria.NAME, acceptedMinecraftVersions = "[1.7.10]")
public class Nemaria {

    public static final String MODID = "nemaria";
    public static final String NAME = "Nemaria";
    public static final Logger LOG = LogManager.getLogger(MODID);

    @Mod.Instance(MODID)
    public static Nemaria instance;

    @SidedProxy(
        clientSide = "fr.shardaria.nemaria.client.ClientProxy",
        serverSide = "fr.shardaria.nemaria.server.ServerProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        proxy.serverStarting(event);
    }
}
