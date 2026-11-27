package fr.shardaria.nemaria.items;

import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.core.utils.Utils;
import fr.shardaria.nemaria.entities.EntityCod;
import fr.shardaria.nemaria.entities.EntityFishBase;
import fr.shardaria.nemaria.entities.EntityPufferfish;
import fr.shardaria.nemaria.entities.EntitySalmon;
import fr.shardaria.nemaria.entities.EntityTropicalFish;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class ItemFishBucket extends Item {

    public enum FishType {
        COD("cod_bucket"),
        SALMON("salmon_bucket"),
        PUFFERFISH("pufferfish_bucket"),
        TROPICAL_FISH("tropical_fish_bucket");

        final String name;

        FishType(String name) {
            this.name = name;
        }
    }

    private final FishType fishType;

    public ItemFishBucket(FishType fishType) {
        this.fishType = fishType;
        setMaxStackSize(1);
        setUnlocalizedName(Utils.getUnlocalisedName(fishType.name));
        setTextureName("nemaria:" + fishType.name);
        setCreativeTab(Nemaria.creativeTabItems);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        MovingObjectPosition mop = this.getMovingObjectPositionFromPlayer(world, player, false);
        if (mop != null && mop.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            int x = mop.blockX;
            int y = mop.blockY;
            int z = mop.blockZ;
            if (mop.sideHit == 0) --y;
            if (mop.sideHit == 1) ++y;
            if (mop.sideHit == 2) --z;
            if (mop.sideHit == 3) ++z;
            if (mop.sideHit == 4) --x;
            if (mop.sideHit == 5) ++x;

            if (!player.canPlayerEdit(x, y, z, mop.sideHit, stack)) {
                return stack;
            }
            if (!world.isRemote) {
                if (world.isAirBlock(x, y, z) || !world.getBlock(x, y, z).getMaterial().isSolid()) {
                    world.setBlock(x, y, z, Blocks.flowing_water, 0, 3);
                }
                EntityFishBase fish = createFish(world);
                fish.setLocationAndAngles(x + 0.5D, y + 0.2D, z + 0.5D, world.rand.nextFloat() * 360.0F, 0.0F);
                world.spawnEntityInWorld(fish);
            }
            if (!player.capabilities.isCreativeMode) {
                return new ItemStack(Items.bucket);
            }
        }
        return stack;
    }

    private EntityFishBase createFish(World world) {
        switch (this.fishType) {
            case SALMON:
                return new EntitySalmon(world);
            case PUFFERFISH:
                return new EntityPufferfish(world);
            case TROPICAL_FISH:
                return new EntityTropicalFish(world);
            case COD:
            default:
                return new EntityCod(world);
        }
    }
}
