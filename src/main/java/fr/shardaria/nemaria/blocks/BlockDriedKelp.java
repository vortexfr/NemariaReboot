package fr.shardaria.nemaria.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

public class BlockDriedKelp extends Block {

    @SideOnly(Side.CLIENT)
    private IIcon iconTop;
    @SideOnly(Side.CLIENT)
    private IIcon iconBottom;

    public BlockDriedKelp() {
        super(Material.grass);
        setBlockName(Utils.getUnlocalisedName("dried_kelp_block"));
        setHardness(0.5F);
        setResistance(2.5F);
        setStepSound(soundTypeGrass);
        setCreativeTab(Nemaria.creativeTabBlocks);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        this.blockIcon = reg.registerIcon("nemaria:dried_kelp_side");
        this.iconTop = reg.registerIcon("nemaria:dried_kelp_top");
        this.iconBottom = reg.registerIcon("nemaria:dried_kelp_bottom");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (side == 1) return this.iconTop;
        if (side == 0) return this.iconBottom;
        return this.blockIcon;
    }
}
