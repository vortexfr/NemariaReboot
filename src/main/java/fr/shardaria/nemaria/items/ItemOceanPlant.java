package fr.shardaria.nemaria.items;

import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.core.utils.Utils;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemOceanPlant extends Item {

    private final Block targetBlock;

    public ItemOceanPlant(String name, Block targetBlock) {
        this.targetBlock = targetBlock;
        setUnlocalizedName(Utils.getUnlocalisedName(name));
        setTextureName("nemaria:" + name);
        setCreativeTab(Nemaria.creativeTabItems);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
        if (side == 0) --y;
        else if (side == 1) ++y;
        else if (side == 2) --z;
        else if (side == 3) ++z;
        else if (side == 4) --x;
        else if (side == 5) ++x;

        if (!player.canPlayerEdit(x, y, z, side, stack)) {
            return false;
        }
        if (world.getBlock(x, y, z).getMaterial() == Material.water && this.targetBlock.canBlockStay(world, x, y, z)) {
            if (!world.isRemote) {
                world.setBlock(x, y, z, this.targetBlock, 0, 3);
                if (!player.capabilities.isCreativeMode) {
                    --stack.stackSize;
                }
            }
            return true;
        }
        return false;
    }
}
