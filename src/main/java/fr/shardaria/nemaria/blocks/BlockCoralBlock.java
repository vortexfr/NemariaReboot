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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;
import java.util.Random;

public class BlockCoralBlock extends Block {

    public static final String[] TYPES = {
        "tube", "brain", "bubble", "fire", "horn",
        "dead_tube", "dead_brain", "dead_bubble", "dead_fire", "dead_horn"
    };

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockCoralBlock() {
        super(Material.rock);
        setBlockName(Utils.getUnlocalisedName("coral_block"));
        setHardness(1.5F);
        setResistance(6.0F);
        setHarvestLevel("pickaxe", 0);
        Utils.setBlockSound(this, ModSounds.soundCoralBlock);
        setCreativeTab(Nemaria.creativeTabBlocks);
        setTickRandomly(true);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        this.icons = new IIcon[TYPES.length];
        for (int i = 0; i < TYPES.length; i++) {
            this.icons[i] = reg.registerIcon("nemaria:" + TYPES[i] + "_coral_block");
        }
        this.blockIcon = this.icons[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.icons[meta % TYPES.length];
    }

    @Override
    public int damageDropped(int meta) {
        return meta % TYPES.length;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < TYPES.length; i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        if (!hasWaterNeighbor(world, x, y, z)) {
            world.scheduleBlockUpdate(x, y, z, this, 60 + world.rand.nextInt(40));
        }
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        int meta = world.getBlockMetadata(x, y, z);
        if (meta < 5 && !hasWaterNeighbor(world, x, y, z)) {
            world.scheduleBlockUpdate(x, y, z, this, 60 + world.rand.nextInt(40));
        }
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        if (world.isRemote) return;
        int meta = world.getBlockMetadata(x, y, z);
        if (meta < 5 && !hasWaterNeighbor(world, x, y, z)) {
            world.setBlockMetadataWithNotify(x, y, z, meta + 5, 2);
        }
    }

    private boolean hasWaterNeighbor(World world, int x, int y, int z) {
        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            if (world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ).getMaterial() == Material.water) {
                return true;
            }
        }
        return false;
    }
}
