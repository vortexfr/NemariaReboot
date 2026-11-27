package fr.shardaria.nemaria.blocks.itemblocks;

import fr.shardaria.nemaria.blocks.BlockCoralBlock;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlockWithMetadata;
import net.minecraft.item.ItemStack;

public class ItemBlockCoral extends ItemBlockWithMetadata {

    public ItemBlockCoral(Block block) {
        super(block, block);
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        int meta = stack.getItemDamage() % BlockCoralBlock.TYPES.length;
        return super.getUnlocalizedName() + "." + BlockCoralBlock.TYPES[meta];
    }
}
