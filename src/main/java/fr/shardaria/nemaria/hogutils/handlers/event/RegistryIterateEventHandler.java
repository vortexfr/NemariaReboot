package fr.shardaria.nemaria.hogutils.handlers.event;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import fr.shardaria.nemaria.hogutils.HogUtils;
import fr.shardaria.nemaria.hogutils.api.event.BlockItemIterateEvent;

public class RegistryIterateEventHandler {
    private RegistryIterateEventHandler() {}
    public static final Object INSTANCE = new RegistryIterateEventHandler();

    @SubscribeEvent
    public void iterateBlockRegistry(BlockItemIterateEvent.BlockRegister.Init event) {
        HogUtils.registerTagDynamicBlock(event.objToRegister);
    }

    @SubscribeEvent
    public void iterateBlockRegistry(BlockItemIterateEvent.ItemRegister.Init event) {
        HogUtils.registerTagDynamicItem(event.objToRegister);
    }
}
