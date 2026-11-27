package fr.shardaria.nemaria.core.handlers;

import fr.shardaria.nemaria.network.PacketSweepParticles;

import java.util.List;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.Tags;
import fr.shardaria.nemaria.api.spectator.SpectatorUtils;
import fr.shardaria.nemaria.network.PacketSweepParticles;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.player.AttackEntityEvent;

public class SweepAttackHandler {

    public static final SweepAttackHandler INSTANCE = new SweepAttackHandler();

    @SubscribeEvent
    public void onAttackEntity(AttackEntityEvent event) {
        if (event.entityPlayer.worldObj.isRemote) {
            return;
        }
        EntityPlayer player = event.entityPlayer;
        if (SpectatorUtils.isSpectator(player) || !(event.target instanceof EntityLivingBase)) {
            return;
        }
        ItemStack held = player.getHeldItem();
        if (held != null && held.getItem() instanceof ItemSword
            && player.onGround
            && !player.isSprinting()
            && player.fallDistance <= 0.0F
            && !player.isRiding()) {
            List<?> nearby = player.worldObj
                .getEntitiesWithinAABB(EntityLivingBase.class, event.target.boundingBox.expand(1.0D, 0.25D, 1.0D));
            for (Object obj : nearby) {
                EntityLivingBase living = (EntityLivingBase) obj;
                if (living != player && living != event.target
                    && !player.isOnSameTeam(living)
                    && player.getDistanceSqToEntity(living) < 9.0D) {
                    living.knockBack(
                        player,
                        0.4F,
                        MathHelper.sin(player.rotationYaw * (float) Math.PI / 180.0F),
                        -MathHelper.cos(player.rotationYaw * (float) Math.PI / 180.0F));
                    living.attackEntityFrom(DamageSource.causePlayerDamage(player), 1.0F);
                }
            }
            player.worldObj.playSoundAtEntity(player, Tags.MC_ASSET_VER + ":entity.player.attack.sweep", 1.0F, 1.0F);
            Nemaria.networkWrapper.sendToAllAround(
                new PacketSweepParticles(player.posX, player.posY, player.posZ, player.rotationYaw),
                new NetworkRegistry.TargetPoint(player.dimension, player.posX, player.posY, player.posZ, 32.0D));
        }
    }
}
