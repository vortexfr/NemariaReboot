package fr.shardaria.nemaria.items.equipment;

import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.ModItems;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;

public class ItemEFRSpade extends ItemSpade {

	public ItemEFRSpade(ToolMaterial material, int durabilityOverride) {
		super(material);
		this.setMaxDamage(durabilityOverride > -1 ? durabilityOverride : material.getMaxUses());
		this.setUnlocalizedName(Utils.getUnlocalisedName("netherite_spade"));
		this.setTextureName("netherite_shovel");
		this.setCreativeTab(Nemaria.creativeTabItems);
	}

	@Override
	public boolean getIsRepairable(ItemStack par1ItemStack, ItemStack par2ItemStack) {
		return ModItems.NETHERITE_INGOT.get() == par2ItemStack.getItem() || super.getIsRepairable(par1ItemStack, par2ItemStack);
	}
}
