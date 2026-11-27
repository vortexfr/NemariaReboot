package fr.shardaria.nemaria.blocks;

import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.client.sound.ModSounds;
import fr.shardaria.nemaria.configuration.configs.ConfigSounds;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.block.material.Material;

public class BlockNewNetherBrick extends BaseSubtypesBlock {

	public BlockNewNetherBrick() {
		super(Material.rock, "red_nether_bricks", "cracked_nether_bricks", "chiseled_nether_bricks");
		this.setResistance(6);
		this.setHardness(2);
		setStepSound(ConfigSounds.newBlockSounds ? ModSounds.soundNetherBricks : soundTypePiston);
		this.setHarvestLevel("pickaxe", 0);
		this.setBlockTextureName("nether_bricks");
		setBlockName(Utils.getUnlocalisedName("red_netherbrick"));
		setCreativeTab(Nemaria.creativeTabBlocks);
	}
}
