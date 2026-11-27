package fr.shardaria.nemaria.blocks;

import fr.shardaria.nemaria.Tags;
import fr.shardaria.nemaria.core.utils.Utils;

public class BlockOldRose extends BaseFlower {

	public BlockOldRose() {
		setBlockName(Utils.getUnlocalisedName("rose"));
		setBlockTextureName(Tags.MOD_ID + ":flower_rose");
	}
}