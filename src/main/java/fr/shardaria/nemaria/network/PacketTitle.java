package fr.shardaria.nemaria.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.client.gui.TitleOverlayHandler;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/**
 * Packet matching modern Minecraft's Title / Subtitle / ActionBar packets (S45PacketTitle).
 */
public class PacketTitle implements IMessage {

    public enum Type {
        TITLE,
        SUBTITLE,
        ACTIONBAR,
        TIMES,
        CLEAR,
        RESET
    }

    public Type type;
    public String text;
    public int fadeIn;
    public int stay;
    public int fadeOut;

    public PacketTitle() {
    }

    public PacketTitle(Type type, String text) {
        this.type = type;
        this.text = text == null ? "" : text;
    }

    public PacketTitle(int fadeIn, int stay, int fadeOut) {
        this.type = Type.TIMES;
        this.fadeIn = fadeIn;
        this.stay = stay;
        this.fadeOut = fadeOut;
    }

    public PacketTitle(Type type) {
        this.type = type;
        this.text = "";
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        int ordinal = buf.readByte() & 0xFF;
        Type[] values = Type.values();
        this.type = (ordinal < values.length) ? values[ordinal] : Type.CLEAR;
        if (this.type == Type.TITLE || this.type == Type.SUBTITLE || this.type == Type.ACTIONBAR) {
            this.text = ByteBufUtils.readUTF8String(buf);
        } else if (this.type == Type.TIMES) {
            this.fadeIn = buf.readInt();
            this.stay = buf.readInt();
            this.fadeOut = buf.readInt();
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(this.type.ordinal());
        if (this.type == Type.TITLE || this.type == Type.SUBTITLE || this.type == Type.ACTIONBAR) {
            ByteBufUtils.writeUTF8String(buf, this.text == null ? "" : this.text);
        } else if (this.type == Type.TIMES) {
            buf.writeInt(this.fadeIn);
            buf.writeInt(this.stay);
            buf.writeInt(this.fadeOut);
        }
    }

    public static void sendTitle(EntityPlayerMP player, String title) {
        Nemaria.networkWrapper.sendTo(new PacketTitle(Type.TITLE, title), player);
    }

    public static void sendSubtitle(EntityPlayerMP player, String subtitle) {
        Nemaria.networkWrapper.sendTo(new PacketTitle(Type.SUBTITLE, subtitle), player);
    }

    public static void sendActionBar(EntityPlayerMP player, String text) {
        Nemaria.networkWrapper.sendTo(new PacketTitle(Type.ACTIONBAR, text), player);
    }

    public static void sendTimes(EntityPlayerMP player, int fadeIn, int stay, int fadeOut) {
        Nemaria.networkWrapper.sendTo(new PacketTitle(fadeIn, stay, fadeOut), player);
    }

    public static void clear(EntityPlayerMP player) {
        Nemaria.networkWrapper.sendTo(new PacketTitle(Type.CLEAR), player);
    }

    public static void reset(EntityPlayerMP player) {
        Nemaria.networkWrapper.sendTo(new PacketTitle(Type.RESET), player);
    }

    public static class Handler implements IMessageHandler<PacketTitle, IMessage> {

        @Override
        @SideOnly(Side.CLIENT)
        public IMessage onMessage(PacketTitle msg, MessageContext ctx) {
            TitleOverlayHandler.INSTANCE.handlePacket(msg);
            return null;
        }
    }
}
