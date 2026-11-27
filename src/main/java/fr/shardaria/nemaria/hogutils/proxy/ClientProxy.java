package fr.shardaria.nemaria.hogutils.proxy;

import cpw.mods.fml.common.event.FMLConstructionEvent;
import net.minecraftforge.common.MinecraftForge;
import fr.shardaria.nemaria.hogutils.api.client.renderer.block.BlockRenderers;
import fr.shardaria.nemaria.hogutils.handlers.event.HogTagsDisplayEventHandler;
import fr.shardaria.nemaria.hogutils.handlers.event.MultiBlockSoundEventHandler;

public class ClientProxy extends CommonProxy {

    @Override
    public void onConstructing(FMLConstructionEvent event) {
        super.onConstructing(event);

        MinecraftForge.EVENT_BUS.register(HogTagsDisplayEventHandler.INSTANCE);
        MinecraftForge.EVENT_BUS.register(MultiBlockSoundEventHandler.INSTANCE);

        BlockRenderers.RegisterRenderers();
    }
}
