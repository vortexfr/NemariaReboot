package fr.shardaria.nemaria.entities;

import fr.shardaria.nemaria.ModItems;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class EntitySalmon extends EntityFishBase {

    public EntitySalmon(World world) {
        super(world);
        this.setSize(0.7F, 0.4F);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.SALMON.get();
    }

    @Override
    protected Item getFishBucketItem() {
        return ModItems.SALMON_BUCKET.get();
    }
}
