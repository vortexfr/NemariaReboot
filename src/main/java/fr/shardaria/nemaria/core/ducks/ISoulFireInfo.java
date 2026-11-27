package fr.shardaria.nemaria.core.ducks;

import fr.shardaria.nemaria.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

public interface ISoulFireInfo {

	default boolean efr$isSoulFire(IBlockAccess world, int x, int y, int z) {
		Block block = world.getBlock(x, y - 1, z);
		return block == Blocks.soul_sand || block == ModBlocks.SOUL_SOIL.get();
	}

	IIcon getSoulFireIcon(int type);
}
