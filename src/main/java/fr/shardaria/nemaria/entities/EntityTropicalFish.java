package fr.shardaria.nemaria.entities;

import fr.shardaria.nemaria.ModItems;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class EntityTropicalFish extends EntityFishBase {

    public EntityTropicalFish(World world) {
        super(world);
        this.setSize(0.5F, 0.4F);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(18, (byte) this.rand.nextInt(2));
    }

    public int getFishShape() {
        return this.dataWatcher.getWatchableObjectByte(18);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setByte("Shape", (byte) getFishShape());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        this.dataWatcher.updateObject(18, nbt.getByte("Shape"));
    }

    @Override
    protected Item getDropItem() {
        return ModItems.TROPICAL_FISH.get();
    }

    @Override
    protected Item getFishBucketItem() {
        return ModItems.TROPICAL_FISH_BUCKET.get();
    }
}
