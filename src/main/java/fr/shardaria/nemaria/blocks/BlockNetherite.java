package fr.shardaria.nemaria.blocks;

import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.client.sound.ModSounds;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;

public class BlockNetherite extends Block {

	public BlockNetherite() {
		super(Material.iron);
		setHarvestLevel("pickaxe", 3);
		setHardness(50F);
		setResistance(1200F);
		Utils.setBlockSound(this, ModSounds.soundNetherite);
		setBlockTextureName("netherite_block");
		setBlockName(Utils.getUnlocalisedName("netherite_block"));
		setCreativeTab(Nemaria.creativeTabBlocks);
	}

	@Override
	public boolean isBeaconBase(IBlockAccess world, int x, int y, int z, int bX, int bY, int bZ) {
		return true;
	}
}
