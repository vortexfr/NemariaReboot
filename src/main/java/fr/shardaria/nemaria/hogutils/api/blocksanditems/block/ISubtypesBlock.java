package fr.shardaria.nemaria.hogutils.api.blocksanditems.block;

import net.minecraft.item.ItemStack;
import fr.shardaria.nemaria.hogutils.api.blocksanditems.ISubtypesBase;

public interface ISubtypesBlock extends ISubtypesBase {
    /// Used for providing the block-specific name to the ItemBlock without creating a new ItemBlock for every specific name
    String getDisplayName(ItemStack stack);
}
