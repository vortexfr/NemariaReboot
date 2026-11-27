package fr.shardaria.nemaria.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.client.sound.ModSounds;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;
import java.util.Random;

public class BlockCoralPlant extends Block {

    private final boolean isFan;
    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockCoralPlant(boolean isFan) {
        super(Material.water);
        this.isFan = isFan;
        setBlockName(Utils.getUnlocalisedName(isFan ? "coral_fan" : "coral"));
        setHardness(0.0F);
        Utils.setBlockSound(this, ModSounds.soundCoralBlock);
        setCreativeTab(Nemaria.creativeTabBlocks);
        setBlockBounds(0.1F, 0.0F, 0.1F, 0.9F, isFan ? 0.3F : 0.85F, 0.9F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        this.icons = new IIcon[BlockCoralBlock.TYPES.length];
        String suffix = this.isFan ? "_coral_fan" : "_coral";
        for (int i = 0; i < BlockCoralBlock.TYPES.length; i++) {
            this.icons[i] = reg.registerIcon("nemaria:" + BlockCoralBlock.TYPES[i] + suffix);
        }
        this.blockIcon = this.icons[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.icons[meta % BlockCoralBlock.TYPES.length];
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
    public boolean canBlockStay(World world, int x, int y, int z) {
        return world.getBlock(x, y - 1, z).isSideSolid(world, x, y - 1, z, ForgeDirection.UP)
            && world.getBlock(x, y + 1, z).getMaterial() == Material.water;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!canBlockStay(world, x, y, z)) {
            world.setBlock(x, y, z, Blocks.water, 0, 3);
        }
    }

    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        if (willHarvest && !player.capabilities.isCreativeMode) {
            dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
        }
        return world.setBlock(x, y, z, Blocks.water, 0, 3);
    }

    @Override
    public int damageDropped(int meta) {
        return meta % BlockCoralBlock.TYPES.length;
    }

    @Override
    public int quantityDropped(Random rand) {
        return 0;
    }

    @Override
    protected boolean canSilkHarvest() {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < BlockCoralBlock.TYPES.length; i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }
}
