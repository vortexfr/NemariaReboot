package fr.shardaria.nemaria.items;

import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.Tags;
import net.minecraft.item.ItemRecord;
import net.minecraft.util.ResourceLocation;

public class ItemNemariaRecord extends ItemRecord {

	public ItemNemariaRecord(String recordName) {
		super(recordName);
		setTextureName("music_disc_" + recordName);
		setUnlocalizedName("record");
		setCreativeTab(Nemaria.creativeTabItems);
	}

	@Override
	public ResourceLocation getRecordResource(String name) {
		return new ResourceLocation(Tags.MC_ASSET_VER + ":music_disc." + recordName);
	}

}
