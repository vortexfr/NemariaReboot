package fr.shardaria.nemaria.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.ModBlocks;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class BlockPaleOakLeaves extends BlockLeaves {

    private IIcon icon;

    public BlockPaleOakLeaves() {
        setBlockName(Utils.getUnlocalisedName("pale_oak_leaves"));
        setStepSound(soundTypeGrass);
        setCreativeTab(Nemaria.creativeTabBlocks);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        this.icon = reg.registerIcon("nemaria:pale_oak_leaves");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.icon;
    }

    @Override
    public String[] func_150125_e() {
        return new String[]{"pale_oak"};
    }

    @Override
    public int getRenderColor(int meta) {
        return 0xFFFFFF;
    }

    @Override
    public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
        return 0xFFFFFF;
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return ModBlocks.PALE_OAK_SAPLING.isEnabled() ? ModBlocks.PALE_OAK_SAPLING.getItem() : Item.getItemFromBlock(Blocks.sapling);
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        return world.getBlock(x, y, z) != this || super.shouldSideBeRendered(world, x, y, z, side);
    }
}
