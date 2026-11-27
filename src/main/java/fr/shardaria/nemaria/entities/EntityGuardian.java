package fr.shardaria.nemaria.entities;

import java.util.List;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import fr.shardaria.nemaria.ModBlocks;
import fr.shardaria.nemaria.ModItems;

public class EntityGuardian extends EntityMob {

    private static final int DW_FLAGS = 16;
    private static final int DW_TARGET_ID = 17;

    private float clientSideTailAnimation;
    private float clientSideTailAnimationO;
    private float clientSideTailAnimationSpeed;
    private float clientSideSpikesAnimation;
    private float clientSideSpikesAnimationO;
    private int attackTime;
    private int swimTicker;
    private double swimTargetX;
    private double swimTargetY;
    private double swimTargetZ;

    public EntityGuardian(World world) {
        super(world);
        this.experienceValue = 10;
        this.setSize(0.85F, 0.85F);
        this.clientSideTailAnimation = this.rand.nextFloat();
        this.clientSideTailAnimationO = this.clientSideTailAnimation;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DW_FLAGS, (byte) 0);
        this.dataWatcher.addObject(DW_TARGET_ID, 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(6.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0.5D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange)
            .setBaseValue(16.0D);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(30.0D);
    }

    public boolean isElder() {
        return (this.dataWatcher.getWatchableObjectByte(DW_FLAGS) & 4) != 0;
    }

    public void setElder(boolean elder) {
        byte flags = this.dataWatcher.getWatchableObjectByte(DW_FLAGS);
        this.dataWatcher.updateObject(DW_FLAGS, (byte) (elder ? (flags | 4) : (flags & ~4)));
        if (elder) {
            this.setSize(1.9975F, 1.9975F);
            this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
                .setBaseValue(0.30000001192092896D);
            this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
                .setBaseValue(8.0D);
            this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
                .setBaseValue(80.0D);
            this.setHealth(80.0F);
            this.experienceValue = 25;
            this.func_110163_bv(); // persistenceRequired
        }
    }

    public boolean isRetractedSpikes() {
        return (this.dataWatcher.getWatchableObjectByte(DW_FLAGS) & 2) != 0;
    }

    private void setMoving(boolean moving) {
        byte flags = this.dataWatcher.getWatchableObjectByte(DW_FLAGS);
        this.dataWatcher.updateObject(DW_FLAGS, (byte) (moving ? (flags | 2) : (flags & ~2)));
    }

    public void setTargetedEntity(int entityId) {
        this.dataWatcher.updateObject(DW_TARGET_ID, entityId);
    }

    public boolean hasTargetedEntity() {
        return this.dataWatcher.getWatchableObjectInt(DW_TARGET_ID) != 0;
    }

    public EntityLivingBase getTargetedEntity() {
        int id = this.dataWatcher.getWatchableObjectInt(DW_TARGET_ID);
        if (id == 0) {
            return null;
        }
        Entity e = this.worldObj.getEntityByID(id);
        return e instanceof EntityLivingBase ? (EntityLivingBase) e : null;
    }

    public float getAttackAnimationScale(float partialTicks) {
        return ((float) this.attackTime + partialTicks) / (float) this.getAttackDuration();
    }

    public int getAttackDuration() {
        return this.isElder() ? 60 : 80;
    }

    public float getTailAnimation(float partialTicks) {
        return this.clientSideTailAnimationO
            + (this.clientSideTailAnimation - this.clientSideTailAnimationO) * partialTicks;
    }

    public float getSpikesAnimation(float partialTicks) {
        return this.clientSideSpikesAnimationO
            + (this.clientSideSpikesAnimation - this.clientSideSpikesAnimationO) * partialTicks;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean getCanSpawnHere() {
        return this.worldObj.difficultySetting.getDifficultyId() > 0
            && this.worldObj.checkNoEntityCollision(this.boundingBox);
    }

    @Override
    public void onLivingUpdate() {
        if (this.worldObj.isRemote) {
            this.clientSideTailAnimationO = this.clientSideTailAnimation;
            if (!this.isInWater()) {
                this.clientSideTailAnimationSpeed = 2.0F;
            } else if (this.isRetractedSpikes()) {
                this.clientSideTailAnimationSpeed += (0.5F - this.clientSideTailAnimationSpeed) * 0.1F;
            } else {
                this.clientSideTailAnimationSpeed += (0.125F - this.clientSideTailAnimationSpeed) * 0.2F;
            }
            this.clientSideTailAnimation += this.clientSideTailAnimationSpeed;
            this.clientSideSpikesAnimationO = this.clientSideSpikesAnimation;
            if (!this.isInWater()) {
                this.clientSideSpikesAnimation = this.rand.nextFloat();
            } else if (this.isRetractedSpikes()) {
                this.clientSideSpikesAnimation += (0.0F - this.clientSideSpikesAnimation) * 0.25F;
            } else {
                this.clientSideSpikesAnimation += (1.0F - this.clientSideSpikesAnimation) * 0.06F;
            }

            if (this.hasTargetedEntity()) {
                if (this.attackTime < this.getAttackDuration()) {
                    this.attackTime++;
                }
            } else {
                this.attackTime = 0;
            }
        } else {
            this.updateServerLogic();
        }
        super.onLivingUpdate();
    }

    private void updateServerLogic() {
        // Elder Guardian applies Mining Fatigue III periodically
        if (this.isElder() && (this.ticksExisted + this.getEntityId()) % 1200 == 0) {
            List<?> players = this.worldObj
                .getEntitiesWithinAABB(EntityPlayerMP.class, this.boundingBox.expand(50.0D, 50.0D, 50.0D));
            for (Object obj : players) {
                EntityPlayerMP p = (EntityPlayerMP) obj;
                if (!p.capabilities.isCreativeMode && this.getDistanceSqToEntity(p) < 2500.0D) {
                    PotionEffect current = p.getActivePotionEffect(Potion.digSlowdown);
                    if (current == null || current.getAmplifier() < 2 || current.getDuration() < 1200) {
                        p.addPotionEffect(new PotionEffect(Potion.digSlowdown.id, 6000, 2));
                    }
                }
            }
        }

        // Target acquisition: Player or Squid
        EntityLivingBase target = this.getTargetedEntity();
        if (target == null || !target.isEntityAlive()
            || this.getDistanceSqToEntity(target) > 256.0D
            || !this.canEntityBeSeen(target)) {
            this.setTargetedEntity(0);
            this.attackTime = 0;
            target = findTarget();
            if (target != null) {
                this.setTargetedEntity(target.getEntityId());
            }
        }

        if (target != null) {
            this.getLookHelper()
                .setLookPositionWithEntity(target, 90.0F, 90.0F);
            this.faceEntity(target, 30.0F, 30.0F);
            this.attackTime++;
            if (this.attackTime >= this.getAttackDuration()) {
                float magicDmg = this.isElder() ? 2.0F : 1.0F;
                float directDmg = (float) this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
                    .getAttributeValue();
                target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), magicDmg);
                target.attackEntityFrom(DamageSource.causeMobDamage(this), directDmg);
                this.setTargetedEntity(0);
                this.attackTime = 0;
            }
        }

        // Swimming movement in water
        if (this.isInWater()) {
            this.setMoving(target == null);
            if (target == null) {
                this.swimTicker--;
                if (this.swimTicker <= 0
                    || this.getDistanceSq(this.swimTargetX, this.swimTargetY, this.swimTargetZ) < 2.0D) {
                    this.swimTicker = 40 + this.rand.nextInt(60);
                    int tx = MathHelper.floor_double(this.posX) + this.rand.nextInt(15) - 7;
                    int ty = MathHelper.floor_double(this.posY) + this.rand.nextInt(7) - 3;
                    int tz = MathHelper.floor_double(this.posZ) + this.rand.nextInt(15) - 7;
                    if (this.worldObj.getBlock(tx, ty, tz)
                        .getMaterial() == Material.water) {
                        this.swimTargetX = tx + 0.5D;
                        this.swimTargetY = ty + 0.5D;
                        this.swimTargetZ = tz + 0.5D;
                    } else {
                        this.swimTargetX = this.posX;
                        this.swimTargetY = this.posY;
                        this.swimTargetZ = this.posZ;
                    }
                }
                double dx = this.swimTargetX - this.posX;
                double dy = this.swimTargetY - this.posY;
                double dz = this.swimTargetZ - this.posZ;
                double dist = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);
                if (dist > 0.2D) {
                    double speed = this.isElder() ? 0.04D : 0.06D;
                    this.motionX += (dx / dist) * speed;
                    this.motionY += (dy / dist) * speed;
                    this.motionZ += (dz / dist) * speed;
                    this.rotationYaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
                    this.renderYawOffset = this.rotationYaw;
                }
            }
        } else if (this.onGround) {
            this.motionY += 0.5D;
            this.motionX += (this.rand.nextFloat() * 2.0F - 1.0F) * 0.4F;
            this.motionZ += (this.rand.nextFloat() * 2.0F - 1.0F) * 0.4F;
            this.rotationYaw = this.rand.nextFloat() * 360.0F;
            this.onGround = false;
            this.isAirBorne = true;
            this.worldObj.playSoundAtEntity(this, "nemaria:entity.guardian.flop", 1.0F, 1.0F);
        }
    }

    private EntityLivingBase findTarget() {
        EntityPlayer player = this.worldObj.getClosestVulnerablePlayerToEntity(this, 16.0D);
        if (player != null && this.canEntityBeSeen(player)) {
            return player;
        }
        List<?> squids = this.worldObj
            .getEntitiesWithinAABB(EntitySquid.class, this.boundingBox.expand(14.0D, 8.0D, 14.0D));
        for (Object obj : squids) {
            EntitySquid squid = (EntitySquid) obj;
            if (squid.isEntityAlive() && this.canEntityBeSeen(squid)) {
                return squid;
            }
        }
        return null;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (this.isInWater()) {
            this.moveFlying(strafe, forward, 0.1F);
            this.moveEntity(this.motionX, this.motionY, this.motionZ);
            this.motionX *= 0.9D;
            this.motionY *= 0.9D;
            this.motionZ *= 0.9D;
        } else {
            super.moveEntityWithHeading(strafe, forward);
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (!this.isRetractedSpikes() && !source.isMagicDamage()
            && source.getSourceOfDamage() instanceof EntityLivingBase) {
            EntityLivingBase attacker = (EntityLivingBase) source.getSourceOfDamage();
            if (!source.isExplosion()) {
                attacker.attackEntityFrom(DamageSource.causeThornsDamage(this), 2.0F);
            }
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        int shards = this.rand.nextInt(3) + this.rand.nextInt(looting + 1);
        if (shards > 0 && ModItems.PRISMARINE_SHARD.isEnabled()) {
            this.dropItem(ModItems.PRISMARINE_SHARD.get(), shards);
        }
        if (this.rand.nextInt(3 + looting) > 1 && ModItems.PRISMARINE_CRYSTALS.isEnabled()) {
            this.dropItem(ModItems.PRISMARINE_CRYSTALS.get(), 1 + this.rand.nextInt(1 + looting));
        }
        if (this.rand.nextInt(3) == 0) {
            this.entityDropItem(new ItemStack(Items.fish, 1, 0), 0.0F);
        }
        if (this.isElder() && ModBlocks.SPONGE.isEnabled()) {
            this.entityDropItem(ModBlocks.SPONGE.newItemStack(1, 1), 0.0F);
        }
    }

    @Override
    protected String getLivingSound() {
        return !this.isInWater() ? "nemaria:entity.guardian.ambient_land"
            : (this.isElder() ? "nemaria:entity.elder_guardian.ambient" : "nemaria:entity.guardian.ambient");
    }

    @Override
    protected String getHurtSound() {
        return !this.isInWater() ? "nemaria:entity.guardian.hurt_land"
            : (this.isElder() ? "nemaria:entity.elder_guardian.hurt" : "nemaria:entity.guardian.hurt");
    }

    @Override
    protected String getDeathSound() {
        return !this.isInWater() ? "nemaria:entity.guardian.death_land"
            : (this.isElder() ? "nemaria:entity.elder_guardian.death" : "nemaria:entity.guardian.death");
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("Elder", this.isElder());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setElder(tag.getBoolean("Elder"));
    }
}
