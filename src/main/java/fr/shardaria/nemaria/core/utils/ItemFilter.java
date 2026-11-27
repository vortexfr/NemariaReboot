package fr.shardaria.nemaria.core.utils;

import net.minecraft.item.ItemStack;

public interface ItemFilter {
	boolean matches(ItemStack var1);

	interface ItemFilterProvider {
		ItemFilter getFilter();
	}
}
