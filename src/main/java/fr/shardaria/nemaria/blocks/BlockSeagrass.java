package fr.shardaria.nemaria.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.ModItems;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.client.sound.ModSounds;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

public class BlockSeagrass extends Block implements IGrowable {

    @SideOnly(Side.CLIENT)
    private IIcon iconShort;
    @SideOnly(Side.CLIENT)
    private IIcon iconTallBottom;
    @SideOnly(Side.CLIENT)
    private IIcon iconTallTop;

    public BlockSeagrass() {
        super(Material.water);
        setBlockName(Utils.getUnlocalisedName("seagrass"));
        setHardness(0.0F);
        Utils.setBlockSound(this, ModSounds.soundWetGrass);
        setCreativeTab(Nemaria.creativeTabBlocks);
        setBlockBounds(0.1F, 0.0F, 0.1F, 0.9F, 0.85F, 0.9F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        this.iconShort = reg.registerIcon("nemaria:seagrass");
        this.iconTallBottom = reg.registerIcon("nemaria:tall_seagrass_bottom");
        this.iconTallTop = reg.registerIcon("nemaria:tall_seagrass_top");
        this.blockIcon = this.iconShort;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (meta == 1) return this.iconTallBottom;
        if (meta == 2) return this.iconTallTop;
        return this.iconShort;
    }

    @Override
    public int getRenderType() {
        return 1;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return world.getBlock(x, y, z).getMaterial() == Material.water && canBlockStay(world, x, y, z);
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        if (meta == 2) {
            return world.getBlock(x, y - 1, z) == this && world.getBlockMetadata(x, y - 1, z) == 1;
        }
        Block below = world.getBlock(x, y - 1, z);
        if (!below.isSideSolid(world, x, y - 1, z, ForgeDirection.UP)) {
            return false;
        }
        if (meta == 1) {
            return world.getBlock(x, y + 1, z) == this && world.getBlockMetadata(x, y + 1, z) == 2;
        }
        return world.getBlock(x, y + 1, z).getMaterial() == Material.water || world.getBlock(x, y + 1, z) == this;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!canBlockStay(world, x, y, z)) {
            world.setBlock(x, y, z, Blocks.water, 0, 3);
        }
    }

    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        int meta = world.getBlockMetadata(x, y, z);
        if (meta == 1 && world.getBlock(x, y + 1, z) == this) {
            world.setBlock(x, y + 1, z, Blocks.water, 0, 3);
        } else if (meta == 2 && world.getBlock(x, y - 1, z) == this) {
            world.setBlock(x, y - 1, z, Blocks.water, 0, 3);
        }
        if (willHarvest && !player.capabilities.isCreativeMode) {
            dropBlockAsItem(world, x, y, z, meta, 0);
        }
        return world.setBlock(x, y, z, Blocks.water, 0, 3);
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return ModItems.SEAGRASS.get();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return ModItems.SEAGRASS.get();
    }

    @Override
    public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
        return world.getBlockMetadata(x, y, z) == 0 && world.getBlock(x, y + 1, z) == Blocks.water && world.getBlock(x, y + 2, z).getMaterial() == Material.water;
    }

    @Override
    public boolean func_149852_a(World world, Random rand, int x, int y, int z) {
        return true;
    }

    @Override
    public void func_149853_b(World world, Random rand, int x, int y, int z) {
        if (func_149851_a(world, x, y, z, false)) {
            world.setBlock(x, y, z, this, 1, 3);
            world.setBlock(x, y + 1, z, this, 2, 3);
        }
    }
}
