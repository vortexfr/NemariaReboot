package fr.shardaria.nemaria.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.core.utils.Utils;
import fr.shardaria.nemaria.lib.RenderIDs;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

public class BlockSeaPickle extends Block {

    public BlockSeaPickle() {
        super(Material.water);
        setBlockName(Utils.getUnlocalisedName("sea_pickle"));
        setHardness(0.0F);
        setStepSound(soundTypeGrass);
        setCreativeTab(Nemaria.creativeTabBlocks);
        setBlockBounds(0.25F, 0.0F, 0.25F, 0.75F, 0.45F, 0.75F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        this.blockIcon = reg.registerIcon("nemaria:sea_pickle");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getItemIconName() {
        return "nemaria:sea_pickle";
    }

    @Override
    public int getRenderType() {
        return RenderIDs.SEA_PICKLE;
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
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        int count = (world.getBlockMetadata(x, y, z) & 3) + 1;
        return 3 + count * 3; // 6, 9, 12, 15
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        return world.getBlock(x, y - 1, z).isSideSolid(world, x, y - 1, z, ForgeDirection.UP);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!canBlockStay(world, x, y, z)) {
            dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
            world.setBlock(x, y, z, Blocks.water, 0, 3);
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getCurrentEquippedItem();
        if (held != null && held.getItem() == Item.getItemFromBlock(this)) {
            int meta = world.getBlockMetadata(x, y, z);
            if ((meta & 3) < 3) {
                if (!world.isRemote) {
                    world.setBlockMetadataWithNotify(x, y, z, (meta & 3) + 1, 3);
                    if (!player.capabilities.isCreativeMode) {
                        held.stackSize--;
                    }
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public int quantityDropped(int meta, int fortune, Random rand) {
        return (meta & 3) + 1;
    }

    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        if (willHarvest && !player.capabilities.isCreativeMode) {
            dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
        }
        return world.setBlock(x, y, z, Blocks.water, 0, 3);
    }
}
