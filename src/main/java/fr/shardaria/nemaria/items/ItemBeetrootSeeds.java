package fr.shardaria.nemaria.items;

import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.ModBlocks;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemSeeds;

public class ItemBeetrootSeeds extends ItemSeeds {

	public ItemBeetrootSeeds() {
		super(ModBlocks.BEETROOTS.get(), Blocks.farmland);
		setTextureName("beetroot_seeds");
		setUnlocalizedName(Utils.getUnlocalisedName("beetroot_seeds"));
		setCreativeTab(Nemaria.creativeTabItems);
	}
}