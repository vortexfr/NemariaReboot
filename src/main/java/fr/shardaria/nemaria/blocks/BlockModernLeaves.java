package fr.shardaria.nemaria.blocks;

import cpw.mods.fml.client.FMLClientHandler;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.ModBlocks;
import fr.shardaria.nemaria.client.particle.CustomParticles;
import fr.shardaria.nemaria.client.sound.ModSounds;
import fr.shardaria.nemaria.configuration.configs.ConfigBlocksItems;
import fr.shardaria.nemaria.configuration.configs.ConfigExperiments;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import fr.shardaria.nemaria.hogutils.api.blocksanditems.block.IMultiBlockSound;

import java.util.List;
import java.util.Random;

public class BlockModernLeaves extends BaseLeaves implements IMultiBlockSound, IGrowable {

	public BlockModernLeaves() {
		super("mangrove", "cherry");
		setCreativeTab(Nemaria.creativeTabBlocks);
	}

	/**
	 * returns a list of blocks with the same ID, but different meta (eg: wood returns 4 blocks)
	 */
	@Override
	public void getSubBlocks(Item itemIn, CreativeTabs tab, List<ItemStack> list) {
		if (ConfigExperiments.enableMangroveBlocks) {
			list.add(new ItemStack(itemIn, 1, 0));
		}
		if (ConfigBlocksItems.enableCherryBlocks) {
			list.add(new ItemStack(itemIn, 1, 1));
		}
	}

	@Override
	public int getRange(int meta) {
		return meta == 1 ? 7 : 4;
	}

	@Override
	public int quantityDropped(int meta, int fortune, Random random) {
		if (meta % 4 == 0) {
			return 0;
		}
		return super.quantityDropped(meta, fortune, random);
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		if (meta % 4 == 0) {
			return null;
		}
		return ModBlocks.SAPLING.getItem();
	}

	@Override
	public int colorMultiplier(IBlockAccess worldIn, int x, int y, int z) {
		return worldIn.getBlockMetadata(x, y, z) % 4 == 0 ? super.colorMultiplier(worldIn, x, y, z) : 0xFFFFFF;
	}

	@Override
	public int getRenderColor(int meta) {
		return meta % 4 == 0 ? 0x92C648 : 0xFFFFFF;
	}

	@Override
	public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
		if (world.getBlockMetadata(x, y, z) % 4 == 1) {
			if (FMLClientHandler.instance().getClient().gameSettings.particleSetting == 0) {
				if (world.getBlock(x, y - 1, z).getMaterial() == Material.air && rand.nextInt(10) == 0) {
					CustomParticles.spawnCherryLeaf(world, x + rand.nextFloat(), y, z + rand.nextFloat());
				}
			}
			return;
		}
		super.randomDisplayTick(world, x, y, z, rand);
	}

	@Override
	public Block.SoundType getSoundType(World world, int x, int y, int z, SoundMode type) {
		int meta = world.getBlockMetadata(x, y, z);
		return meta == 1 || meta == 5 || meta == 9 || meta == 13 ? ModSounds.soundCherryLeaves : stepSound;
	}

	@Override
	public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
		return (world.getBlockMetadata(x, y, z) & 3) == 0 && world.isAirBlock(x, y - 1, z);
	}

	@Override
	public boolean func_149852_a(World world, Random rand, int x, int y, int z) {
		return true;
	}

	@Override
	public void func_149853_b(World world, Random rand, int x, int y, int z) {
		if (ModBlocks.SAPLING.isEnabled() && world.isAirBlock(x, y - 1, z)) {
			world.setBlock(x, y - 1, z, ModBlocks.SAPLING.get(), 0, 2);
		}
	}
}
