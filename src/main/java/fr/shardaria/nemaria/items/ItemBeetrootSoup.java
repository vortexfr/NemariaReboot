package fr.shardaria.nemaria.items;

import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.item.ItemSoup;

public class ItemBeetrootSoup extends ItemSoup {

	public ItemBeetrootSoup() {
		super(6);
		setTextureName("beetroot_soup");
		setUnlocalizedName(Utils.getUnlocalisedName("beetroot_soup"));
		setCreativeTab(Nemaria.creativeTabItems);
	}
}