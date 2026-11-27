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
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

public class BlockKelp extends Block implements IGrowable {

    @SideOnly(Side.CLIENT)
    private IIcon iconTop;
    @SideOnly(Side.CLIENT)
    private IIcon iconPlant;

    public BlockKelp() {
        super(Material.water);
        setBlockName(Utils.getUnlocalisedName("kelp"));
        setHardness(0.0F);
        Utils.setBlockSound(this, ModSounds.soundWetGrass);
        setCreativeTab(Nemaria.creativeTabBlocks);
        setTickRandomly(true);
        setBlockBounds(0.1F, 0.0F, 0.1F, 0.9F, 1.0F, 0.9F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        this.iconTop = reg.registerIcon("nemaria:kelp");
        this.iconPlant = reg.registerIcon("nemaria:kelp_plant");
        this.blockIcon = this.iconTop;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
        return world.getBlock(x, y + 1, z) == this ? this.iconPlant : this.iconTop;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return meta == 1 ? this.iconPlant : this.iconTop;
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
        if (world.getBlock(x, y, z).getMaterial() != Material.water) {
            return false;
        }
        return canBlockStay(world, x, y, z);
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        Block below = world.getBlock(x, y - 1, z);
        if (below != this && !below.isSideSolid(world, x, y - 1, z, ForgeDirection.UP)) {
            return false;
        }
        Block above = world.getBlock(x, y + 1, z);
        return above == this || above.getMaterial() == Material.water;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!canBlockStay(world, x, y, z)) {
            dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
            world.setBlock(x, y, z, Blocks.water, 0, 3);
        }
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        if (world.isRemote) return;
        int meta = world.getBlockMetadata(x, y, z);
        if (meta == 0 && world.getBlock(x, y + 1, z) == Blocks.water && world.getBlock(x, y + 2, z).getMaterial() == Material.water && rand.nextInt(7) == 0) {
            world.setBlockMetadataWithNotify(x, y, z, 1, 2);
            world.setBlock(x, y + 1, z, this, 0, 3);
        }
    }

    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        if (willHarvest && !player.capabilities.isCreativeMode) {
            dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
        }
        if (world.getBlock(x, y - 1, z) == this) {
            world.setBlockMetadataWithNotify(x, y - 1, z, 0, 3);
        }
        return world.setBlock(x, y, z, Blocks.water, 0, 3);
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return ModItems.KELP.get();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return ModItems.KELP.get();
    }

    @Override
    public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
        return findTopY(world, x, y, z) > 0;
    }

    @Override
    public boolean func_149852_a(World world, Random rand, int x, int y, int z) {
        return true;
    }

    @Override
    public void func_149853_b(World world, Random rand, int x, int y, int z) {
        int topY = findTopY(world, x, y, z);
        if (topY > 0 && world.getBlock(x, topY + 1, z) == Blocks.water && world.getBlock(x, topY + 2, z).getMaterial() == Material.water) {
            world.setBlockMetadataWithNotify(x, topY, z, 1, 2);
            world.setBlock(x, topY + 1, z, this, 0, 3);
        }
    }

    private int findTopY(World world, int x, int y, int z) {
        int cy = y;
        while (cy < 254 && world.getBlock(x, cy + 1, z) == this) {
            cy++;
        }
        return (world.getBlock(x, cy + 1, z) == Blocks.water) ? cy : -1;
    }
}
