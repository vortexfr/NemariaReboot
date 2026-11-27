package fr.shardaria.nemaria.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.core.utils.Utils;
import fr.shardaria.nemaria.lib.RenderIDs;
import fr.shardaria.nemaria.tileentities.TileEntityLectern;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockLectern extends BlockContainer {

    @SideOnly(Side.CLIENT)
    private IIcon iconTop;
    @SideOnly(Side.CLIENT)
    private IIcon iconBase;
    @SideOnly(Side.CLIENT)
    private IIcon iconFront;

    public BlockLectern() {
        super(Material.wood);
        setBlockName(Utils.getUnlocalisedName("lectern"));
        setHardness(2.5F);
        setHarvestLevel("axe", 0);
        setStepSound(soundTypeWood);
        setCreativeTab(fr.shardaria.nemaria.Nemaria.creativeTabBlocks);
        setBlockBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityLectern();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        this.blockIcon = reg.registerIcon("nemaria:lectern_sides");
        this.iconTop = reg.registerIcon("nemaria:lectern_top");
        this.iconBase = reg.registerIcon("nemaria:lectern_base");
        this.iconFront = reg.registerIcon("nemaria:lectern_front");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (side == 1) return this.iconTop;
        if (side == 0) return this.iconBase;
        int facing = meta & 3;
        int frontSide = (facing == 0) ? 2 : (facing == 1 ? 5 : (facing == 2 ? 3 : 4));
        return (side == frontSide) ? this.iconFront : this.blockIcon;
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconTop() { return this.iconTop; }

    @SideOnly(Side.CLIENT)
    public IIcon getIconBase() { return this.iconBase; }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFront() { return this.iconFront; }

    @SideOnly(Side.CLIENT)
    public IIcon getIconSides() { return this.blockIcon; }

    @Override
    public int getRenderType() {
        return RenderIDs.LECTERN;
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
        TileEntity te = world.getTileEntity(x, y, z);
        if (!(te instanceof TileEntityLectern)) {
            return false;
        }
        TileEntityLectern lectern = (TileEntityLectern) te;
        ItemStack book = lectern.getBook();
        if (book == null) {
            ItemStack held = player.getCurrentEquippedItem();
            if (held != null && (held.getItem() == Items.written_book || held.getItem() == Items.writable_book)) {
                if (!world.isRemote) {
                    ItemStack placed = held.copy();
                    placed.stackSize = 1;
                    lectern.setBook(placed);
                    if (!player.capabilities.isCreativeMode) held.stackSize--;
                    world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "mc_modern:item.book.page_turn", 0.8F, 1.0F);
                }
                return true;
            }
            return false;
        }
        if (player.isSneaking()) {
            if (!world.isRemote) {
                if (!player.inventory.addItemStackToInventory(book.copy())) {
                    world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 1.0D, z + 0.5D, book.copy()));
                }
                lectern.setBook(null);
            }
            return true;
        }
        if (world.isRemote) {
            openBookGui(player, book);
        } else {
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "mc_modern:item.book.page_turn", 0.8F, 1.0F);
        }
        return true;
    }

    @SideOnly(Side.CLIENT)
    private void openBookGui(EntityPlayer player, ItemStack book) {
        Minecraft.getMinecraft().displayGuiScreen(new GuiScreenBook(player, book, false));
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileEntityLectern && ((TileEntityLectern) te).getBook() != null) {
            world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, ((TileEntityLectern) te).getBook()));
        }
        super.breakBlock(world, x, y, z, block, meta);
    }
}
