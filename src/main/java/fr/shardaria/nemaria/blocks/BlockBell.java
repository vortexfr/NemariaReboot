package fr.shardaria.nemaria.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.core.utils.Utils;
import fr.shardaria.nemaria.tileentities.TileEntityBell;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

public class BlockBell extends BlockContainer {

    @SideOnly(Side.CLIENT)
    private IIcon iconTop;
    @SideOnly(Side.CLIENT)
    private IIcon iconBottom;

    public BlockBell() {
        super(Material.iron);
        setBlockName(Utils.getUnlocalisedName("bell"));
        setHardness(5.0F);
        setResistance(5.0F);
        setHarvestLevel("pickaxe", 0);
        setStepSound(soundTypeAnvil);
        setCreativeTab(Nemaria.creativeTabBlocks);
        setBlockBounds(0.2F, 0.0F, 0.2F, 0.8F, 0.9F, 0.8F);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityBell();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        this.blockIcon = reg.registerIcon("nemaria:bell_side");
        this.iconTop = reg.registerIcon("nemaria:bell_top");
        this.iconBottom = reg.registerIcon("nemaria:bell_bottom");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getItemIconName() {
        return "nemaria:bell";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (side == 1) return this.iconTop;
        if (side == 0) return this.iconBottom;
        return this.blockIcon;
    }

    @Override
    public int getRenderType() {
        return -1;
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
        ringBell(world, x, y, z, side);
        return true;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!world.isRemote && world.isBlockIndirectlyGettingPowered(x, y, z)) {
            ringBell(world, x, y, z, 2);
        }
    }

    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int eventId, int eventData) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileEntityBell && eventId == 1) {
            ((TileEntityBell) te).ring(eventData);
            return true;
        }
        return super.onBlockEventReceived(world, x, y, z, eventId, eventData);
    }

    private void ringBell(World world, int x, int y, int z, int dir) {
        if (world.isRemote) {
            world.spawnParticle("note", x + 0.5D, y + 1.05D, z + 0.5D, 0.5D, 0.0D, 0.0D);
            return;
        }
        world.addBlockEvent(x, y, z, this, 1, dir);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "mc_modern:block.bell.use", 2.0F, 1.0F);
        List<?> villagers = world.getEntitiesWithinAABB(
            EntityVillager.class,
            AxisAlignedBB.getBoundingBox(x - 32, y - 16, z - 32, x + 32, y + 16, z + 32)
        );
        for (Object obj : villagers) {
            EntityVillager v = (EntityVillager) obj;
            v.getNavigator().tryMoveToXYZ(x + 0.5D, y, z + 0.5D, 0.7D);
        }
    }
}
