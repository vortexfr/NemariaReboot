package fr.shardaria.nemaria.blocks;

import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.ModBlocks;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.block.BlockButtonStone;
import net.minecraft.util.IIcon;

public class BlockPolishedBlackstoneButton extends BlockButtonStone {

	public BlockPolishedBlackstoneButton() {
		super();
		setHardness(0.5F);
		setResistance(0.5F);
		setBlockName(Utils.getUnlocalisedName("polished_blackstone_button"));
		setCreativeTab(Nemaria.creativeTabBlocks);
	}

	/**
	 * Gets the block's texture. Args: side, meta
	 */
	@Override
	public IIcon getIcon(int side, int meta) {
		return ModBlocks.BLACKSTONE.get().getIcon(0, 1);
	}
}
