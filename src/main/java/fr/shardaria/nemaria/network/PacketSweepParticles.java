package fr.shardaria.nemaria.network;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;

public class PacketSweepParticles implements IMessage {

    private double x;
    private double y;
    private double z;
    private float yaw;

    public PacketSweepParticles() {}

    public PacketSweepParticles(double x, double y, double z, float yaw) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.x = buf.readDouble();
        this.y = buf.readDouble();
        this.z = buf.readDouble();
        this.yaw = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeDouble(this.x);
        buf.writeDouble(this.y);
        buf.writeDouble(this.z);
        buf.writeFloat(this.yaw);
    }

    public static class Handler implements IMessageHandler<PacketSweepParticles, IMessage> {

        @Override
        @SideOnly(Side.CLIENT)
        public IMessage onMessage(PacketSweepParticles message, MessageContext ctx) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.theWorld != null) {
                float rad = message.yaw * ((float) Math.PI / 180.0F);
                double dx = -MathHelper.sin(rad);
                double dz = MathHelper.cos(rad);
                for (int i = -3; i <= 3; i++) {
                    double angle = rad + i * 0.22D;
                    double px = message.x - MathHelper.sin((float) angle) * 1.4D + dx * 0.4D;
                    double pz = message.z + MathHelper.cos((float) angle) * 1.4D + dz * 0.4D;
                    mc.theWorld.spawnParticle("crit", px, message.y + 1.0D, pz, 0.0D, 0.02D, 0.0D);
                }
            }
            return null;
        }
    }
}
