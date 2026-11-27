package fr.shardaria.nemaria.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;
import net.minecraft.client.renderer.texture.IIconRegister;

public class BaseStairs extends BlockStairs {

	protected final int meta;

	public BaseStairs(Block p_i45428_1_, int p_i45428_2_) {
		super(p_i45428_1_, p_i45428_2_);
		useNeighborBrightness = true;
		meta = p_i45428_2_;
		String name = p_i45428_1_.getUnlocalizedName().replace("tile.", "").replace("nemaria.", "");
		setUnlocalizedNameWithPrefix(name);
		setCreativeTab(Nemaria.creativeTabBlocks);
	}

	public BaseStairs setUnlocalizedNameWithPrefix(String name) {
		setBlockName(Utils.getUnlocalisedName(name.replace("bricks", "brick").replace("tiles", "tile")) + "_stairs");
		return this;
	}

	public BaseStairs setBlockSound(SoundType type) {
		Utils.setBlockSound(this, type);
		return this;
	}


	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		field_150149_b.registerBlockIcons(reg); //We do this in case the base block isn't actually registered
	}
}