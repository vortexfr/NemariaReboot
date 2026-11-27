package fr.shardaria.nemaria.entities;

import fr.shardaria.nemaria.ModItems;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class EntityCod extends EntityFishBase {

    public EntityCod(World world) {
        super(world);
        this.setSize(0.5F, 0.3F);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.COD.get();
    }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        this.dropItem(ModItems.COD.get(), 1);
        if (this.rand.nextInt(20) == 0) {
            this.dropItem(Items.dye, 1); // bone meal chance
        }
    }

    @Override
    protected Item getFishBucketItem() {
        return ModItems.COD_BUCKET.get();
    }
}
