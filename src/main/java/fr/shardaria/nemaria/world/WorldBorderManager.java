package fr.shardaria.nemaria.world;

import fr.shardaria.nemaria.network.PacketWorldBorder;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.api.spectator.SpectatorUtils;
import fr.shardaria.nemaria.network.PacketWorldBorder;

public class WorldBorderManager {

    public static boolean enableWorldBorder = true;

    private static WorldBorderData clientBorder = new WorldBorderData();

    @SideOnly(Side.CLIENT)
    public static WorldBorderData getClientBorder() {
        return clientBorder;
    }

    public static void applyClientSync(PacketWorldBorder msg) {
        clientBorder.centerX = msg.centerX;
        clientBorder.centerZ = msg.centerZ;
        clientBorder.startSize = msg.startSize;
        clientBorder.endSize = msg.endSize;
        clientBorder.startTime = msg.startTime;
        clientBorder.endTime = msg.endTime;
        clientBorder.warningTime = msg.warningTime;
        clientBorder.warningBlocks = msg.warningBlocks;
    }

    public static void syncToAll(World world) {
        if (world.isRemote) {
            return;
        }
        WorldBorderData data = WorldBorderData.get(world);
        Nemaria.networkWrapper.sendToAll(
            new PacketWorldBorder(
                data.centerX,
                data.centerZ,
                data.startSize,
                data.endSize,
                data.startTime,
                data.endTime,
                data.warningTime,
                data.warningBlocks));
    }

    public static void syncToPlayer(EntityPlayerMP player) {
        WorldBorderData data = WorldBorderData.get(player.worldObj);
        Nemaria.networkWrapper.sendTo(
            new PacketWorldBorder(
                data.centerX,
                data.centerZ,
                data.startSize,
                data.endSize,
                data.startTime,
                data.endTime,
                data.warningTime,
                data.warningBlocks),
            player);
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerLoggedInEvent event) {
        if (enableWorldBorder && event.player instanceof EntityPlayerMP) {
            syncToPlayer((EntityPlayerMP) event.player);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent event) {
        if (!enableWorldBorder || event.phase != PlayerTickEvent.Phase.END) {
            return;
        }
        EntityPlayer player = event.player;
        if (player.worldObj.provider.dimensionId != 0) {
            return;
        }
        WorldBorderData border = player.worldObj.isRemote ? clientBorder : WorldBorderData.get(player.worldObj);
        long now = System.currentTimeMillis();
        double minX = border.minX(now);
        double maxX = border.maxX(now);
        double minZ = border.minZ(now);
        double maxZ = border.maxZ(now);

        double dist = border.getDistanceFromBorder(player.posX, player.posZ, now);
        if (dist < 0.0D) {
            double clampedX = MathHelper.clamp_double(player.posX, minX + 0.3D, maxX - 0.3D);
            double clampedZ = MathHelper.clamp_double(player.posZ, minZ + 0.3D, maxZ - 0.3D);
            if (!player.worldObj.isRemote && -dist > border.damageBuffer
                && border.damageAmount > 0.0D
                && !player.capabilities.isCreativeMode
                && !SpectatorUtils.isSpectator(player)) {
                double dmg = Math.max(0.0D, (-dist - border.damageBuffer) * border.damageAmount);
                if (dmg > 0.0D && player.ticksExisted % 20 == 0) {
                    player.attackEntityFrom(DamageSource.inWall, (float) dmg);
                }
            }
            if (Math.abs(dist) < 5.0D && player instanceof EntityPlayerMP) {
                ((EntityPlayerMP) player).playerNetServerHandler
                    .setPlayerLocation(clampedX, player.posY, clampedZ, player.rotationYaw, player.rotationPitch);
            } else if (player.worldObj.isRemote) {
                player.setPosition(clampedX, player.posY, clampedZ);
            }
        }
    }
}
