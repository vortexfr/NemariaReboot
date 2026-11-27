package fr.shardaria.nemaria.entities;

import fr.shardaria.nemaria.ModItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import java.util.List;

public class EntityPufferfish extends EntityFishBase {

    private int puffTimer;

    public EntityPufferfish(World world) {
        super(world);
        this.setSize(0.5F, 0.5F);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(18, (byte) 0);
    }

    public int getPuffState() {
        return this.dataWatcher.getWatchableObjectByte(18);
    }

    public void setPuffState(int state) {
        this.dataWatcher.updateObject(18, (byte) state);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.worldObj.isRemote && !this.isDead) {
            List<?> nearby = this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.boundingBox.expand(2.0D, 2.0D, 2.0D));
            boolean threatened = false;
            for (Object obj : nearby) {
                EntityPlayer player = (EntityPlayer) obj;
                if (!player.capabilities.isCreativeMode) {
                    threatened = true;
                    if (this.getPuffState() == 2 && this.ticksExisted % 20 == 0) {
                        player.attackEntityFrom(DamageSource.causeMobDamage(this), 2.0F);
                        player.addPotionEffect(new PotionEffect(Potion.poison.id, 120, 0));
                    }
                }
            }
            if (threatened) {
                this.puffTimer = 60;
                if (this.getPuffState() < 2) {
                    this.setPuffState(2);
                }
            } else if (this.puffTimer > 0) {
                this.puffTimer--;
                if (this.puffTimer == 0) {
                    this.setPuffState(0);
                }
            }
        }
    }

    @Override
    protected Item getDropItem() {
        return ModItems.PUFFERFISH.get();
    }

    @Override
    protected Item getFishBucketItem() {
        return ModItems.PUFFERFISH_BUCKET.get();
    }
}
