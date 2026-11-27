package fr.shardaria.nemaria.items;

import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.configuration.configs.ConfigBlocksItems;
import fr.shardaria.nemaria.core.utils.Utils;
import fr.shardaria.nemaria.core.dispenser.DispenserBehaviourSpectralArrow;
import fr.shardaria.nemaria.entities.EntitySpectralArrow;
import net.minecraft.block.BlockDispenser;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemSpectralArrow extends Item {

	public ItemSpectralArrow() {
		setTextureName("spectral_arrow");
		setUnlocalizedName(Utils.getUnlocalisedName("spectral_arrow"));
		setCreativeTab(Nemaria.creativeTabItems);

		if (ConfigBlocksItems.enableSpectralArrows)
			BlockDispenser.dispenseBehaviorRegistry.putObject(this, new DispenserBehaviourSpectralArrow());
	}

	public EntitySpectralArrow createArrow(World world, ItemStack stack, EntityLivingBase shooter) {
		return new EntitySpectralArrow(world, shooter, 2.0F);
	}
}
