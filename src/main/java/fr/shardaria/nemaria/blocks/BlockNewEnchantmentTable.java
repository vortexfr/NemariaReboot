package fr.shardaria.nemaria.blocks;

import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.ModBlocks;
import fr.shardaria.nemaria.configuration.configs.ConfigWorld;
import fr.shardaria.nemaria.lib.GUIIDs;
import net.minecraft.block.BlockEnchantmentTable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.world.World;

import java.util.Random;

public class BlockNewEnchantmentTable extends BlockEnchantmentTable {

	public BlockNewEnchantmentTable() {
		setHardness(5.0F);
		setResistance(2000.0F);
		setBlockTextureName("enchanting_table");
		setBlockName("enchantmentTable");
		setCreativeTab(ConfigWorld.tileReplacementMode == -1 ? Nemaria.creativeTabBlocks : null);
	}

	@Override
	public Item getItemDropped(int meta, Random rand, int fortune) {
		if (ConfigWorld.tileReplacementMode == -1)
			return Item.getItemFromBlock(ModBlocks.ENCHANTMENT_TABLE.get());
		return Item.getItemFromBlock(Blocks.enchanting_table);
	}

	@Override
	public Item getItem(World world, int x, int y, int z) {
		if (ConfigWorld.tileReplacementMode == -1)
			return Item.getItemFromBlock(ModBlocks.ENCHANTMENT_TABLE.get());
		return Item.getItemFromBlock(Blocks.enchanting_table);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote)
			return true;
		player.openGui(Nemaria.instance, GUIIDs.ENCHANTING_TABLE, world, x, y, z);
		return true;
	}
}