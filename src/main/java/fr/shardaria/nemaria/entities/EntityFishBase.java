package fr.shardaria.nemaria.entities;

import net.minecraft.block.material.Material;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public abstract class EntityFishBase extends EntityWaterMob {

    private float swimTargetX;
    private float swimTargetY;
    private float swimTargetZ;
    private int swimChangeTimer;

    public EntityFishBase(World world) {
        super(world);
        this.setSize(0.5F, 0.35F);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(3.0D);
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    protected void updateEntityActionState() {
        // Prevent EntityCreature's default AI from jumping to the water surface
        this.isJumping = false;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (this.isInWater()) {
            this.moveEntity(this.motionX, this.motionY, this.motionZ);
        } else {
            super.moveEntityWithHeading(strafe, forward);
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        this.isJumping = false;

        if (!this.worldObj.isRemote) {
            if (this.isInWater()) {
                int bx = MathHelper.floor_double(this.posX);
                int by = MathHelper.floor_double(this.posY);
                int bz = MathHelper.floor_double(this.posZ);

                boolean nearSurface = this.worldObj.getBlock(bx, by + 1, bz).getMaterial() != Material.water
                    || this.worldObj.getBlock(bx, by + 2, bz).getMaterial() != Material.water;
                boolean nearFloor = this.worldObj.getBlock(bx, by - 1, bz).getMaterial().isSolid();

                this.swimChangeTimer--;
                if (this.swimChangeTimer <= 0 || this.isCollidedHorizontally) {
                    this.swimChangeTimer = 35 + this.rand.nextInt(55);
                    float angle = this.rand.nextFloat() * (float) Math.PI * 2.0F;
                    float speed = 0.08F + this.rand.nextFloat() * 0.06F;
                    this.swimTargetX = MathHelper.cos(angle) * speed;
                    this.swimTargetZ = MathHelper.sin(angle) * speed;
                    this.swimTargetY = (this.rand.nextFloat() - 0.5F) * 0.05F;
                }

                if (nearSurface) {
                    this.swimTargetY = -0.05F;
                } else if (nearFloor && this.swimTargetY < 0.0F) {
                    this.swimTargetY = 0.03F;
                }

                this.motionX += (this.swimTargetX - this.motionX) * 0.15D;
                this.motionY += (this.swimTargetY - this.motionY) * 0.15D;
                this.motionZ += (this.swimTargetZ - this.motionZ) * 0.15D;

                if (this.motionX * this.motionX + this.motionZ * this.motionZ > 1.0E-4D) {
                    this.rotationYaw = -((float) Math.atan2(this.motionX, this.motionZ)) * 180.0F / (float) Math.PI;
                    this.renderYawOffset = this.rotationYaw;
                }
            } else if (this.onGround) {
                this.motionY += 0.35D;
                this.motionX += (this.rand.nextFloat() - 0.5F) * 0.25D;
                this.motionZ += (this.rand.nextFloat() - 0.5F) * 0.25D;
                this.rotationYaw += (this.rand.nextFloat() - 0.5F) * 60.0F;
            }
        }
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack held = player.inventory.getCurrentItem();
        Item bucket = getFishBucketItem();
        if (held != null && held.getItem() == Items.water_bucket && bucket != null && !this.isDead) {
            if (!this.worldObj.isRemote) {
                ItemStack fishBucket = new ItemStack(bucket);
                if (held.stackSize == 1) {
                    player.inventory.setInventorySlotContents(player.inventory.currentItem, fishBucket);
                } else {
                    held.stackSize--;
                    if (!player.inventory.addItemStackToInventory(fishBucket)) {
                        player.entityDropItem(fishBucket, 0.5F);
                    }
                }
                this.setDead();
            }
            return true;
        }
        return super.interact(player);
    }

    protected abstract Item getFishBucketItem();

    @Override
    protected int getExperiencePoints(EntityPlayer player) {
        return 1 + this.worldObj.rand.nextInt(3);
    }

    @Override
    public boolean getCanSpawnHere() {
        return this.posY > 36.0D && this.posY < 60.0D && super.getCanSpawnHere();
    }
}
