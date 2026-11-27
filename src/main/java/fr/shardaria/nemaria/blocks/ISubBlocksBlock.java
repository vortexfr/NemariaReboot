package fr.shardaria.nemaria.blocks;

import fr.shardaria.nemaria.Tags;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

public interface ISubBlocksBlock {

	IIcon[] getIcons();

	String[] getTypes();

	String getNameFor(ItemStack stack);

	default String getTextureDomain() {
		return "";
	}

	default String getTextureSubfolder() {
		return "";
	}

	default String getNameDomain() {
		return Tags.MOD_ID;
	}
}
