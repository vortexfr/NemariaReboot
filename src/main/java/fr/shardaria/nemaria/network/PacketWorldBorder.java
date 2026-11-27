package fr.shardaria.nemaria.network;

import fr.shardaria.nemaria.world.WorldBorderData;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import fr.shardaria.nemaria.world.WorldBorderManager;
import io.netty.buffer.ByteBuf;

public class PacketWorldBorder implements IMessage {

    public double centerX;
    public double centerZ;
    public double startSize;
    public double endSize;
    public long startTime;
    public long endTime;
    public int warningTime;
    public int warningBlocks;

    public PacketWorldBorder() {}

    public PacketWorldBorder(double centerX, double centerZ, double startSize, double endSize, long startTime,
        long endTime, int warningTime, int warningBlocks) {
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.startSize = startSize;
        this.endSize = endSize;
        this.startTime = startTime;
        this.endTime = endTime;
        this.warningTime = warningTime;
        this.warningBlocks = warningBlocks;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.centerX = buf.readDouble();
        this.centerZ = buf.readDouble();
        this.startSize = buf.readDouble();
        this.endSize = buf.readDouble();
        this.startTime = buf.readLong();
        this.endTime = buf.readLong();
        this.warningTime = buf.readInt();
        this.warningBlocks = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeDouble(this.centerX);
        buf.writeDouble(this.centerZ);
        buf.writeDouble(this.startSize);
        buf.writeDouble(this.endSize);
        buf.writeLong(this.startTime);
        buf.writeLong(this.endTime);
        buf.writeInt(this.warningTime);
        buf.writeInt(this.warningBlocks);
    }

    public static class Handler implements IMessageHandler<PacketWorldBorder, IMessage> {

        @Override
        public IMessage onMessage(PacketWorldBorder msg, MessageContext ctx) {
            WorldBorderManager.applyClientSync(msg);
            return null;
        }
    }
}
