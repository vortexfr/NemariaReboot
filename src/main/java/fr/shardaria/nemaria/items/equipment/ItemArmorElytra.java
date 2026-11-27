package fr.shardaria.nemaria.items.equipment;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.items.BaseItem;
import net.minecraft.block.BlockDispenser;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ItemArmorElytra extends BaseItem {

	private IIcon broken;

	public ItemArmorElytra() {
		super("elytra");
		setMaxStackSize(1);
		setMaxDamage(432);
		BlockDispenser.dispenseBehaviorRegistry.putObject(this, BlockDispenser.dispenseBehaviorRegistry.getObject(Items.iron_chestplate));
	}

	public static boolean isBroken(ItemStack stack) {
		return stack.getItemDamage() >= stack.getMaxDamage();
	}

	/**
	 * Return whether this item is repairable in an anvil.
	 */
	@Override
	public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
		return repair.getItem() == Items.leather;
	}

	@Override
	public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer playerIn) {
		if (getElytra(playerIn) != null) {
			return itemStackIn;
		}
		if (itemStackIn.stackSize > 0) {
			ItemStack itemStack = playerIn.getEquipmentInSlot(3);
			if (itemStack == null) {
				playerIn.setCurrentItemOrArmor(3, itemStackIn.copy());
				if (!playerIn.capabilities.isCreativeMode) {
					itemStackIn.stackSize = 0;
				}
				return itemStackIn;
			}
		}
		return itemStackIn;
	}

	@Override
	public boolean isValidArmor(ItemStack stack, int armorType, Entity entity) {
		return armorType == 1 && entity instanceof EntityLivingBase && getElytra((EntityLivingBase) entity) == null;
	}

	@Override
	public IIcon getIconFromDamage(int meta) {
		return meta >= getMaxDamage() ? broken : super.getIconFromDamage(meta);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister reg) {
		super.registerIcons(reg);
		broken = reg.registerIcon("broken_elytra");
	}

	public static ItemStack getElytra(EntityLivingBase entity) {
		ItemStack armorSlot = entity.getEquipmentInSlot(3);
		if (armorSlot != null && armorSlot.getItem() instanceof ItemArmorElytra) {
			return armorSlot;
		}
		return null;
	}

}
