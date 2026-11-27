package fr.shardaria.nemaria.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.core.utils.Utils;
import fr.shardaria.nemaria.lib.RenderIDs;
import fr.shardaria.nemaria.tileentities.TileEntityCampfire;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import java.util.Random;

public class BlockCampfire extends BlockContainer {

    private final boolean isSoul;
    @SideOnly(Side.CLIENT)
    private IIcon iconLog;
    @SideOnly(Side.CLIENT)
    private IIcon iconFire;

    public BlockCampfire(boolean isSoul) {
        super(Material.wood);
        this.isSoul = isSoul;
        setBlockName(Utils.getUnlocalisedName(isSoul ? "soul_campfire" : "campfire"));
        setHardness(2.0F);
        setHarvestLevel("axe", 0);
        setStepSound(soundTypeWood);
        setLightLevel(isSoul ? 0.666F : 1.0F);
        setCreativeTab(Nemaria.creativeTabBlocks);
        setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.4375F, 1.0F);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityCampfire();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        this.iconLog = reg.registerIcon(this.isSoul ? "nemaria:soul_campfire_log_lit" : "nemaria:campfire_log_lit");
        this.iconFire = reg.registerIcon(this.isSoul ? "nemaria:soul_campfire_fire" : "nemaria:campfire_fire");
        this.blockIcon = this.iconLog;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getItemIconName() {
        return this.isSoul ? "nemaria:soul_campfire" : "nemaria:campfire";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return (side == 1) ? this.iconFire : this.iconLog;
    }

    @Override
    public int getRenderType() {
        return RenderIDs.CAMPFIRE;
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
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote && entity instanceof EntityLivingBase && !entity.isImmuneToFire()) {
            entity.attackEntityFrom(DamageSource.inFire, this.isSoul ? 2.0F : 1.0F);
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getCurrentEquippedItem();
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileEntityCampfire && held != null) {
            if (((TileEntityCampfire) te).addFood(held)) {
                if (!world.isRemote && !player.capabilities.isCreativeMode) {
                    held.stackSize--;
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileEntityCampfire) {
            ((TileEntityCampfire) te).dropAllItems();
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
        if (rand.nextInt(12) == 0) {
            world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, "mc_modern:block.campfire.crackle", 0.5F + rand.nextFloat() * 0.3F, 0.8F + rand.nextFloat() * 0.4F, false);
        }
        if (rand.nextInt(4) == 0) {
            world.spawnParticle("largesmoke", x + 0.5D + (rand.nextDouble() - 0.5D) * 0.3D, y + 0.5D, z + 0.5D + (rand.nextDouble() - 0.5D) * 0.3D, 0.0D, 0.07D, 0.0D);
        }
        if (!this.isSoul && rand.nextInt(6) == 0) {
            world.spawnParticle("flame", x + 0.5D + (rand.nextDouble() - 0.5D) * 0.25D, y + 0.35D, z + 0.5D + (rand.nextDouble() - 0.5D) * 0.25D, 0.0D, 0.02D, 0.0D);
        }
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return Items.coal;
    }

    @Override
    public int damageDropped(int meta) {
        return 1;
    }

    @Override
    public int quantityDropped(Random rand) {
        return 2;
    }

    @Override
    protected boolean canSilkHarvest() {
        return true;
    }
}
