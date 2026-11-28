package fr.shardaria.nemaria.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.ModBlocks;
import fr.shardaria.nemaria.ModItems;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.core.utils.Utils;
import fr.shardaria.nemaria.tileentities.TileEntityCreakingHeart;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Creaking Heart block: becomes awake at night when placed between two Pale Oak Logs,
 * spawning and linking a Creaking mob. Dropping Resin Clumps when broken.
 */
public class BlockCreakingHeart extends BlockContainer {

    @SideOnly(Side.CLIENT)
    private IIcon iconTopDormant;
    @SideOnly(Side.CLIENT)
    private IIcon iconSideAwake;
    @SideOnly(Side.CLIENT)
    private IIcon iconTopAwake;

    public BlockCreakingHeart() {
        super(Material.wood);
        setBlockName(Utils.getUnlocalisedName("creaking_heart"));
        setHardness(10.0F);
        setResistance(10.0F);
        setHarvestLevel("axe", 0);
        setStepSound(soundTypeWood);
        setCreativeTab(Nemaria.creativeTabBlocks);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityCreakingHeart();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        this.blockIcon = reg.registerIcon("nemaria:creaking_heart_dormant");
        this.iconTopDormant = reg.registerIcon("nemaria:creaking_heart_top_dormant");
        this.iconSideAwake = reg.registerIcon("nemaria:creaking_heart_awake");
        this.iconTopAwake = reg.registerIcon("nemaria:creaking_heart_top_awake");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        boolean awake = (meta & 1) == 1;
        if (side == 0 || side == 1) {
            return awake ? this.iconTopAwake : this.iconTopDormant;
        }
        return awake ? this.iconSideAwake : this.blockIcon;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileEntityCreakingHeart) {
            ((TileEntityCreakingHeart) te).onHeartBroken();
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return ModItems.RESIN_CLUMP.isEnabled() ? ModItems.RESIN_CLUMP.get() : null;
    }

    @Override
    public int quantityDropped(Random rand) {
        return 1 + rand.nextInt(3);
    }
}
