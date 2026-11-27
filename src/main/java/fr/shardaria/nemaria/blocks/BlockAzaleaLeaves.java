package fr.shardaria.nemaria.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.ModBlocks;
import fr.shardaria.nemaria.client.sound.ModSounds;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.item.Item;
import net.minecraft.world.IBlockAccess;

import java.util.Random;

public class BlockAzaleaLeaves extends BaseLeaves {

	public BlockAzaleaLeaves() {
		super("azalea", "flowering_azalea");
		Utils.setBlockSound(this, ModSounds.soundAzaleaLeaves);
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return ModBlocks.AZALEA.getItem();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int colorMultiplier(IBlockAccess worldIn, int x, int y, int z) {
		return 0xFFFFFF;
	}

	@Override
	public int getRenderColor(int meta) {
		return 0xFFFFFF;
	}
}
