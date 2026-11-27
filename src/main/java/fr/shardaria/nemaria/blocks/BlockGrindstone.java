package fr.shardaria.nemaria.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.core.utils.Utils;
import fr.shardaria.nemaria.lib.GUIIDs;
import fr.shardaria.nemaria.lib.RenderIDs;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockGrindstone extends Block {

    @SideOnly(Side.CLIENT)
    private IIcon iconRound;
    @SideOnly(Side.CLIENT)
    private IIcon iconPivot;

    public BlockGrindstone() {
        super(Material.rock);
        setBlockName(Utils.getUnlocalisedName("grindstone"));
        setHardness(2.0F);
        setResistance(6.0F);
        setHarvestLevel("pickaxe", 0);
        setStepSound(soundTypeStone);
        setCreativeTab(Nemaria.creativeTabBlocks);
        setBlockBounds(0.125F, 0.0F, 0.125F, 0.875F, 0.875F, 0.875F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        this.blockIcon = reg.registerIcon("nemaria:grindstone_side");
        this.iconRound = reg.registerIcon("nemaria:grindstone_round");
        this.iconPivot = reg.registerIcon("nemaria:grindstone_pivot");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (side == 0 || side == 1) return this.iconRound;
        if (side == 2 || side == 3) return this.iconPivot;
        return this.blockIcon;
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconSide() {
        return this.blockIcon;
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconRound() {
        return this.iconRound;
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconPivot() {
        return this.iconPivot;
    }

    @Override
    public int getRenderType() {
        return RenderIDs.GRINDSTONE;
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
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int dir = MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, dir, 2);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            player.openGui(Nemaria.instance, GUIIDs.GRINDSTONE, world, x, y, z);
        }
        return true;
    }
}
