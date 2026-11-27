package fr.shardaria.nemaria.recipes.crafting;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapelessOreRecipe;

public class ShapelessNemariaRecipe extends ShapelessOreRecipe {

	/**
	 * Used to sort all Et Futurum recipes before the default ones to solve recipe conflicts
	 */
	public ShapelessNemariaRecipe(ItemStack result, Object[] recipe) {
		super(result, recipe);
	}

}
