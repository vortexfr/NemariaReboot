package fr.shardaria.nemaria.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.client.sound.ModSounds;
import fr.shardaria.nemaria.configuration.configs.ConfigBlocksItems;
import fr.shardaria.nemaria.configuration.configs.ConfigExperiments;
import fr.shardaria.nemaria.ModBlocks;
import fr.shardaria.nemaria.world.generate.decorate.WorldGenCherryTrees;
import fr.shardaria.nemaria.world.generate.decorate.WorldGenMangroveTrees;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSapling;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraftforge.event.terraingen.TerrainGen;
import fr.shardaria.nemaria.hogutils.api.blocksanditems.block.IMultiBlockSound;

import java.util.List;
import java.util.Random;

public class BlockModernSapling extends BlockSapling implements ISubBlocksBlock, IMultiBlockSound {
	private final String[] types = new String[]{"mangrove_propagule", "cherry_sapling"};
	private final IIcon[] icons = new IIcon[types.length];

	public BlockModernSapling() {
		setStepSound(Block.soundTypeGrass);
		setCreativeTab(Nemaria.creativeTabBlocks);
	}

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
	public IIcon getIcon(int side, int meta) {
		return icons[(meta & 7) % icons.length];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		for (int i = 0; i < icons.length; ++i) {
			icons[i] = reg.registerIcon(types[i]);
		}
	}

	private static final WorldGenAbstractTree mangrove = new WorldGenMangroveTrees(true);
	private static final WorldGenAbstractTree cherry = new WorldGenCherryTrees(true);

	@Override
	protected boolean canPlaceBlockOn(Block ground) {
		return super.canPlaceBlockOn(ground) || ground == Blocks.clay
				|| (ModBlocks.MUD.isEnabled() && ground == ModBlocks.MUD.get())
				|| (ModBlocks.MUDDY_MANGROVE_ROOTS.isEnabled() && ground == ModBlocks.MUDDY_MANGROVE_ROOTS.get());
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z) & 7;
		if (meta == 0 && ModBlocks.LEAVES.isEnabled()) {
			Block above = world.getBlock(x, y + 1, z);
			if (above == ModBlocks.LEAVES.get() && (world.getBlockMetadata(x, y + 1, z) & 3) == 0) {
				return true;
			}
		}
		return super.canBlockStay(world, x, y, z);
	}

	/**
	 * MCP name: {@code growTree}
	 */
	@Override
	public void func_149878_d(World p_149878_1_, int p_149878_2_, int p_149878_3_, int p_149878_4_, Random p_149878_5_) {
		if (!TerrainGen.saplingGrowTree(p_149878_1_, p_149878_5_, p_149878_2_, p_149878_3_, p_149878_4_)) {
			return;
		}

		int l = p_149878_1_.getBlockMetadata(p_149878_2_, p_149878_3_, p_149878_4_) & 7;
		WorldGenAbstractTree tree = null;

		switch (l) {
			case 0:
				if (ConfigExperiments.enableMangroveBlocks) {
					tree = mangrove;
				}
				break;
			case 1:
				if (ConfigBlocksItems.enableCherryBlocks) {
					tree = cherry;
				}
				break;
		}

		if (tree != null) {
			Block block = p_149878_1_.getBlock(p_149878_2_, p_149878_3_, p_149878_4_);
			int meta = p_149878_1_.getBlockMetadata(p_149878_2_, p_149878_3_, p_149878_4_);
			p_149878_1_.setBlock(p_149878_2_, p_149878_3_, p_149878_4_, Blocks.air);
			boolean success = tree.generate(p_149878_1_, p_149878_5_, p_149878_2_, p_149878_3_, p_149878_4_);
			if (!success) {
				p_149878_1_.setBlock(p_149878_2_, p_149878_3_, p_149878_4_, block, meta, 2);
			}
		}
	}

	@Override
	public IIcon[] getIcons() {
		return icons;
	}

	@Override
	public String[] getTypes() {
		return types;
	}

	@Override
	public String getNameFor(ItemStack stack) {
		return types[stack.getItemDamage() % types.length];
	}

	@Override
	
	public Block.SoundType getSoundType(World world, int x, int y, int z, SoundMode type) {
		int meta = world.getBlockMetadata(x, y, z);
		return meta == 1 || meta == 9 ? ModSounds.soundCherrySapling : stepSound;
	}
}
