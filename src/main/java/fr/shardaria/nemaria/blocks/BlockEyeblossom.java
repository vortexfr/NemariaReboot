package fr.shardaria.nemaria.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.block.BlockBush;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Eyeblossom flower: closes during the day, opens at night with glowing orange eyes.
 */
public class BlockEyeblossom extends BlockBush {

    @SideOnly(Side.CLIENT)
    private IIcon iconOpen;

    public BlockEyeblossom() {
        super(Material.plants);
        setBlockName(Utils.getUnlocalisedName("eyeblossom"));
        setStepSound(soundTypeGrass);
        setTickRandomly(true);
        setCreativeTab(Nemaria.creativeTabBlocks);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        this.blockIcon = reg.registerIcon("nemaria:closed_eyeblossom");
        this.iconOpen = reg.registerIcon("nemaria:open_eyeblossom");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return (meta & 1) == 1 ? this.iconOpen : this.blockIcon;
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return (world.getBlockMetadata(x, y, z) & 1) == 1 ? 5 : 0;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        if (!world.isRemote) {
            boolean isNight = !world.isDaytime();
            int meta = world.getBlockMetadata(x, y, z) & 1;
            if (isNight && meta == 0) {
                world.setBlockMetadataWithNotify(x, y, z, 1, 2);
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "mc_modern:block.eyeblossom.open", 0.6F, 1.0F);
            } else if (!isNight && meta == 1) {
                world.setBlockMetadataWithNotify(x, y, z, 0, 2);
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "mc_modern:block.eyeblossom.close", 0.6F, 1.0F);
            }
        }
    }
}
