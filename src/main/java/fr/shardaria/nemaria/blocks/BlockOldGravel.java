package fr.shardaria.nemaria.blocks;

import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.block.BlockGravel;
import net.minecraft.item.Item;

import java.util.Random;

public class BlockOldGravel extends BlockGravel {

	public BlockOldGravel() {
		setHardness(0.6F);
		setStepSound(soundTypeGravel);
		setBlockTextureName("old_gravel");
		setBlockName(Utils.getUnlocalisedName("old_gravel"));
		setCreativeTab(Nemaria.creativeTabBlocks);
	}

	@Override
	public Item getItemDropped(int meta, Random rand, int fortune) {
		return Item.getItemFromBlock(this);
	}
}