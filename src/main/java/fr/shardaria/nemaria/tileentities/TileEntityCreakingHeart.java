package fr.shardaria.nemaria.tileentities;

import fr.shardaria.nemaria.ModBlocks;
import fr.shardaria.nemaria.entities.EntityCreaking;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

/**
 * Links a Creaking Heart block to its spawned EntityCreaking at night
 * when flanked by Pale Oak Logs on top and bottom.
 */
public class TileEntityCreakingHeart extends TileEntity {

    private int linkedCreakingId = -1;
    private int checkTimer = 0;

    @Override
    public void updateEntity() {
        if (this.worldObj == null || this.worldObj.isRemote) {
            return;
        }
        this.checkTimer++;
        if (this.checkTimer < 20) {
            return;
        }
        this.checkTimer = 0;

        boolean hasLogs = isPaleLog(this.worldObj.getBlock(this.xCoord, this.yCoord + 1, this.zCoord))
                && isPaleLog(this.worldObj.getBlock(this.xCoord, this.yCoord - 1, this.zCoord));
        boolean isNight = !this.worldObj.isDaytime();
        boolean shouldBeAwake = hasLogs && isNight;

        int meta = this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord);
        if (shouldBeAwake && (meta & 1) == 0) {
            this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, 1, 2);
        } else if (!shouldBeAwake && (meta & 1) == 1) {
            this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, 0, 2);
            despawnLinkedCreaking();
            return;
        }

        if (!shouldBeAwake) {
            return;
        }

        Entity linked = (this.linkedCreakingId != -1) ? this.worldObj.getEntityByID(this.linkedCreakingId) : null;
        if (linked instanceof EntityCreaking && !linked.isDead) {
            return;
        }
        this.linkedCreakingId = -1;

        EntityPlayer nearest = this.worldObj.getClosestPlayer(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D, 32.0D);
        if (nearest != null) {
            for (int attempt = 0; attempt < 8; attempt++) {
                double sx = this.xCoord + 0.5D + (this.worldObj.rand.nextDouble() - 0.5D) * 14.0D;
                double sz = this.zCoord + 0.5D + (this.worldObj.rand.nextDouble() - 0.5D) * 14.0D;
                int sy = this.worldObj.getTopSolidOrLiquidBlock((int) Math.floor(sx), (int) Math.floor(sz));
                if (this.worldObj.isAirBlock((int) Math.floor(sx), sy, (int) Math.floor(sz))
                        && this.worldObj.isAirBlock((int) Math.floor(sx), sy + 1, (int) Math.floor(sz))) {
                    EntityCreaking creaking = new EntityCreaking(this.worldObj);
                    creaking.setHomeHeart(this.xCoord, this.yCoord, this.zCoord);
                    creaking.setLocationAndAngles(sx, sy, sz, this.worldObj.rand.nextFloat() * 360.0F, 0.0F);
                    this.worldObj.spawnEntityInWorld(creaking);
                    this.linkedCreakingId = creaking.getEntityId();
                    this.worldObj.playSoundEffect(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D, "mc_modern:block.creaking_heart.spawn", 1.0F, 1.0F);
                    break;
                }
            }
        }
    }

    public void onHeartBroken() {
        despawnLinkedCreaking();
    }

    private void despawnLinkedCreaking() {
        if (this.worldObj != null && this.linkedCreakingId != -1) {
            Entity e = this.worldObj.getEntityByID(this.linkedCreakingId);
            if (e instanceof EntityCreaking && !e.isDead) {
                ((EntityCreaking) e).onHeartDestroyed();
            }
            this.linkedCreakingId = -1;
        }
    }

    private static boolean isPaleLog(Block b) {
        return ModBlocks.PALE_OAK_LOG.isEnabled() && b == ModBlocks.PALE_OAK_LOG.get();
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
    }
}
