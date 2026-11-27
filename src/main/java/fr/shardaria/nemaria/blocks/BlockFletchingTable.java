package fr.shardaria.nemaria.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockFletchingTable extends Block {

	private IIcon topIcon;
	private IIcon sideIcon;

	public BlockFletchingTable() {
		super(Material.wood);
		this.setStepSound(soundTypeWood);
		this.setHardness(2.5F);
		this.setHarvestLevel("axe", 0);
		this.setResistance(2.5F);
		this.setBlockName(Utils.getUnlocalisedName("fletching_table"));
		this.setBlockTextureName("fletching_table");
		this.setCreativeTab(Nemaria.creativeTabBlocks);
	}

	@Override
	public IIcon getIcon(int side, int meta) {
		return side == 1 ? this.topIcon : (side == 0 ? Blocks.planks.getIcon(0, 2) : (side != 2 && side != 3 ? this.blockIcon : this.sideIcon));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		this.blockIcon = reg.registerIcon(this.getTextureName() + "_side");
		this.topIcon = reg.registerIcon(this.getTextureName() + "_top");
		this.sideIcon = reg.registerIcon(this.getTextureName() + "_front");
	}

	@Override
	public boolean isFlammable(IBlockAccess aWorld, int aX, int aY, int aZ, ForgeDirection aSide) {
		return true;
	}

	@Override
	public int getFlammability(IBlockAccess aWorld, int aX, int aY, int aZ, ForgeDirection aSide) {
		return 5;
	}

	@Override
	public int getFireSpreadSpeed(IBlockAccess aWorld, int aX, int aY, int aZ, ForgeDirection aSide) {
		return 20;
	}

	@Override
	public boolean onBlockActivated(net.minecraft.world.World world, int x, int y, int z, net.minecraft.entity.player.EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		net.minecraft.item.ItemStack held = player.getCurrentEquippedItem();
		if (held == null) return false;
		if (held.getItem() == net.minecraft.init.Items.flint && player.inventory.hasItem(net.minecraft.init.Items.stick) && player.inventory.hasItem(net.minecraft.init.Items.feather)) {
			if (!world.isRemote) {
				if (!player.capabilities.isCreativeMode) {
					player.inventory.consumeInventoryItem(net.minecraft.init.Items.flint);
					player.inventory.consumeInventoryItem(net.minecraft.init.Items.stick);
					player.inventory.consumeInventoryItem(net.minecraft.init.Items.feather);
				}
				net.minecraft.item.ItemStack out = new net.minecraft.item.ItemStack(net.minecraft.init.Items.arrow, 6);
				if (!player.inventory.addItemStackToInventory(out)) player.entityDropItem(out, 0.5F);
				world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.bow", 0.6F, 1.4F);
			}
			return true;
		}
		if (held.getItem() == net.minecraft.init.Items.glowstone_dust && fr.shardaria.nemaria.ModItems.SPECTRAL_ARROW.isEnabled() && player.inventory.hasItem(net.minecraft.init.Items.arrow)) {
			if (!world.isRemote) {
				if (!player.capabilities.isCreativeMode) {
					player.inventory.consumeInventoryItem(net.minecraft.init.Items.glowstone_dust);
					player.inventory.consumeInventoryItem(net.minecraft.init.Items.arrow);
				}
				net.minecraft.item.ItemStack out = fr.shardaria.nemaria.ModItems.SPECTRAL_ARROW.newItemStack(2);
				if (!player.inventory.addItemStackToInventory(out)) player.entityDropItem(out, 0.5F);
				world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.bow", 0.6F, 1.6F);
			}
			return true;
		}
		return false;
	}

}
