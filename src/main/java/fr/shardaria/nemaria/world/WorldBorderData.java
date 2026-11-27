package fr.shardaria.nemaria.world;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

public class WorldBorderData extends WorldSavedData {

    public static final String DATA_NAME = "NemariaWorldBorder";
    public static final double DEFAULT_SIZE = 60000000.0D;

    public double centerX = 0.0D;
    public double centerZ = 0.0D;
    public double startSize = DEFAULT_SIZE;
    public double endSize = DEFAULT_SIZE;
    public long startTime = 0L;
    public long endTime = 0L;
    public double damageAmount = 0.2D;
    public double damageBuffer = 5.0D;
    public int warningTime = 15;
    public int warningBlocks = 5;

    public WorldBorderData() {
        super(DATA_NAME);
    }

    public WorldBorderData(String name) {
        super(name);
    }

    public static WorldBorderData get(World world) {
        if (world == null || world.mapStorage == null) {
            return new WorldBorderData();
        }
        WorldBorderData data = (WorldBorderData) world.mapStorage.loadData(WorldBorderData.class, DATA_NAME);
        if (data == null) {
            data = new WorldBorderData();
            world.mapStorage.setData(DATA_NAME, data);
        }
        return data;
    }

    public double getCurrentSize(long currentTimeMs) {
        if (this.startSize == this.endSize || currentTimeMs >= this.endTime) {
            return this.endSize;
        }
        if (currentTimeMs <= this.startTime || this.endTime <= this.startTime) {
            return this.startSize;
        }
        double t = (double) (currentTimeMs - this.startTime) / (double) (this.endTime - this.startTime);
        return this.startSize + (this.endSize - this.startSize) * t;
    }

    public void setTransition(double size) {
        this.startSize = size;
        this.endSize = size;
        long now = System.currentTimeMillis();
        this.startTime = now;
        this.endTime = now;
        this.markDirty();
    }

    public void setTransition(double oldSize, double newSize, long durationMs) {
        this.startSize = oldSize;
        this.endSize = newSize;
        this.startTime = System.currentTimeMillis();
        this.endTime = this.startTime + Math.max(0L, durationMs);
        this.markDirty();
    }

    public double minX(long now) {
        return this.centerX - getCurrentSize(now) / 2.0D;
    }

    public double maxX(long now) {
        return this.centerX + getCurrentSize(now) / 2.0D;
    }

    public double minZ(long now) {
        return this.centerZ - getCurrentSize(now) / 2.0D;
    }

    public double maxZ(long now) {
        return this.centerZ + getCurrentSize(now) / 2.0D;
    }

    public double getDistanceFromBorder(double x, double z, long now) {
        double dx1 = x - minX(now);
        double dx2 = maxX(now) - x;
        double dz1 = z - minZ(now);
        double dz2 = maxZ(now) - z;
        return Math.min(Math.min(dx1, dx2), Math.min(dz1, dz2));
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        this.centerX = tag.getDouble("CenterX");
        this.centerZ = tag.getDouble("CenterZ");
        this.startSize = tag.hasKey("StartSize") ? tag.getDouble("StartSize") : DEFAULT_SIZE;
        this.endSize = tag.hasKey("EndSize") ? tag.getDouble("EndSize") : DEFAULT_SIZE;
        this.startTime = tag.getLong("StartTime");
        this.endTime = tag.getLong("EndTime");
        this.damageAmount = tag.hasKey("DamageAmount") ? tag.getDouble("DamageAmount") : 0.2D;
        this.damageBuffer = tag.hasKey("DamageBuffer") ? tag.getDouble("DamageBuffer") : 5.0D;
        this.warningTime = tag.hasKey("WarningTime") ? tag.getInteger("WarningTime") : 15;
        this.warningBlocks = tag.hasKey("WarningBlocks") ? tag.getInteger("WarningBlocks") : 5;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        tag.setDouble("CenterX", this.centerX);
        tag.setDouble("CenterZ", this.centerZ);
        tag.setDouble("StartSize", this.startSize);
        tag.setDouble("EndSize", this.endSize);
        tag.setLong("StartTime", this.startTime);
        tag.setLong("EndTime", this.endTime);
        tag.setDouble("DamageAmount", this.damageAmount);
        tag.setDouble("DamageBuffer", this.damageBuffer);
        tag.setInteger("WarningTime", this.warningTime);
        tag.setInteger("WarningBlocks", this.warningBlocks);
    }
}
