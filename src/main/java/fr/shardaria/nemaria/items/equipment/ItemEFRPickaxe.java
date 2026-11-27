package fr.shardaria.nemaria.items.equipment;

import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.ModItems;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;

public class ItemEFRPickaxe extends ItemPickaxe {

	public ItemEFRPickaxe(ToolMaterial material, int durabilityOverride) {
		super(material);
		this.setMaxDamage(durabilityOverride > -1 ? durabilityOverride : material.getMaxUses());
		this.setUnlocalizedName(Utils.getUnlocalisedName("netherite_pickaxe"));
		this.setTextureName("netherite_pickaxe");
		this.setCreativeTab(Nemaria.creativeTabItems);
	}

	@Override
	public boolean getIsRepairable(ItemStack par1ItemStack, ItemStack par2ItemStack) {
		return ModItems.NETHERITE_INGOT.get() == par2ItemStack.getItem() || super.getIsRepairable(par1ItemStack, par2ItemStack);
	}
}
