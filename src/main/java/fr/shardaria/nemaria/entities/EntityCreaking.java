package fr.shardaria.nemaria.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

/**
 * The Creaking (Minecraft 1.21.4 / 26.3):
 * Freezes completely when looked at by a player, and is invulnerable while linked
 * to a Creaking Heart block.
 */
public class EntityCreaking extends EntityMob {

    private boolean hasHomeHeart = false;
    private int heartX, heartY, heartZ;

    public EntityCreaking(World world) {
        super(world);
        this.setSize(0.9F, 2.7F);
        this.stepHeight = 1.0F;
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1.0D, false));
        this.tasks.addTask(7, new EntityAIWander(this, 0.8D));
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 16.0F));
        this.targetTasks.addTask(1, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(18, (byte) 0); // 1 = frozen
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.32D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3.0D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32.0D);
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    public void setHomeHeart(int x, int y, int z) {
        this.hasHomeHeart = true;
        this.heartX = x;
        this.heartY = y;
        this.heartZ = z;
    }

    public boolean isFrozen() {
        return this.dataWatcher.getWatchableObjectByte(18) == 1;
    }

    public void onHeartDestroyed() {
        if (!this.worldObj.isRemote) {
            this.playSound("mc_modern:mob.creaking.death", 1.0F, 1.0F);
            this.setDead();
        }
    }

    @Override
    public void onLivingUpdate() {
        if (!this.worldObj.isRemote) {
            boolean lookedAt = isLookedAtByAnyPlayer();
            boolean wasFrozen = isFrozen();
            this.dataWatcher.updateObject(18, (byte) (lookedAt ? 1 : 0));
            if (lookedAt && !wasFrozen) {
                this.playSound("mc_modern:mob.creaking.freeze", 1.0F, 1.0F);
            } else if (!lookedAt && wasFrozen) {
                this.playSound("mc_modern:mob.creaking.unfreeze", 1.0F, 1.0F);
            }
            if (lookedAt) {
                this.motionX = 0.0D;
                this.motionZ = 0.0D;
                this.getNavigator().clearPathEntity();
            }
        }
        if (!isFrozen()) {
            super.onLivingUpdate();
        } else {
            this.moveStrafing = 0.0F;
            this.moveForward = 0.0F;
            this.isJumping = false;
        }
    }

    private boolean isLookedAtByAnyPlayer() {
        @SuppressWarnings("unchecked")
        List<EntityPlayer> players = this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.boundingBox.expand(32.0D, 16.0D, 32.0D));
        for (EntityPlayer player : players) {
            if (player.capabilities.disableDamage) {
                continue;
            }
            Vec3 look = player.getLook(1.0F).normalize();
            Vec3 toMob = Vec3.createVectorHelper(
                    this.posX - player.posX,
                    (this.posY + this.getEyeHeight() * 0.8D) - (player.posY + player.getEyeHeight()),
                    this.posZ - player.posZ
            ).normalize();
            double dot = look.dotProduct(toMob);
            if (dot > 0.35D && player.canEntityBeSeen(this)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (isFrozen()) {
            return false;
        }
        this.playSound("mc_modern:mob.creaking.attack", 1.0F, 1.0F);
        return super.attackEntityAsMob(target);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (this.hasHomeHeart && source != DamageSource.outOfWorld) {
            if (!this.worldObj.isRemote) {
                this.playSound("mc_modern:mob.creaking.sway", 1.0F, 1.0F);
            }
            return false;
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    protected String getLivingSound() {
        return "mc_modern:mob.creaking.idle";
    }

    @Override
    protected String getHurtSound() {
        return "mc_modern:mob.creaking.sway";
    }

    @Override
    protected String getDeathSound() {
        return "mc_modern:mob.creaking.death";
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setBoolean("HasHomeHeart", this.hasHomeHeart);
        if (this.hasHomeHeart) {
            nbt.setInteger("HeartX", this.heartX);
            nbt.setInteger("HeartY", this.heartY);
            nbt.setInteger("HeartZ", this.heartZ);
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        this.hasHomeHeart = nbt.getBoolean("HasHomeHeart");
        if (this.hasHomeHeart) {
            this.heartX = nbt.getInteger("HeartX");
            this.heartY = nbt.getInteger("HeartY");
            this.heartZ = nbt.getInteger("HeartZ");
        }
    }
}
