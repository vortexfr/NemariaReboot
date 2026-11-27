package fr.shardaria.nemaria.blocks.ores;

import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.block.BlockOre;

public class BlockCopperOre extends BlockOre {

	public BlockCopperOre() {
		super();
		setHardness(3);
		setResistance(3);
		setBlockName(Utils.getUnlocalisedName("copper_ore"));
		setBlockTextureName("copper_ore");
		setHarvestLevel("pickaxe", 1);
		setCreativeTab(Nemaria.creativeTabBlocks);
	}
}
