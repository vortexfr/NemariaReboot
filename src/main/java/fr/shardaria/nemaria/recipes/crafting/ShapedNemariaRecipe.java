package fr.shardaria.nemaria.recipes.crafting;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;

public class ShapedNemariaRecipe extends ShapedOreRecipe {

	/**
	 * Used to sort all Et Futurum recipes before the default ones to solve recipe conflicts
	 */
	public ShapedNemariaRecipe(ItemStack result, Object[] recipe) {
		super(result, recipe);
	}

}
