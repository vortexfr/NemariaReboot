package fr.shardaria.nemaria.hogutils.api.blocksanditems.utils;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import fr.shardaria.nemaria.hogutils.api.blocksanditems.utils.base.RegistryEntry;

public class RegistryEntryItem extends RegistryEntry<Item> {
    protected RegistryEntryItem(String name, boolean isEnabled, Item object) {
        super(name, isEnabled, object);
    }

    @Override
    protected void doRegistration() {
        GameRegistry.registerItem(object, name);
    }
}
