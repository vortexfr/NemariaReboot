package fr.shardaria.nemaria.core.handlers.client;

import java.util.Map;
import java.util.WeakHashMap;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import fr.shardaria.nemaria.api.ArmorSoundsRegistry;
import fr.shardaria.nemaria.api.spectator.SpectatorUtils;
import fr.shardaria.nemaria.configuration.configs.ConfigSounds;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;

public class ArmorSoundEventHandler {

    public static final ArmorSoundEventHandler INSTANCE = new ArmorSoundEventHandler();
    private final Map<EntityLivingBase, ItemStack[]> prevArmorMap = new WeakHashMap<>();

    public static boolean condition() {
        ArmorSoundsRegistry.init();
        return ConfigSounds.armorEquip;
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!ConfigSounds.armorEquip || !event.entityLiving.worldObj.isRemote) {
            return;
        }
        EntityLivingBase entity = event.entityLiving;
        ItemStack[] prev = prevArmorMap.get(entity);
        if (prev == null) {
            prev = new ItemStack[4];
            for (int i = 0; i < 4; i++) {
                ItemStack s = entity.getEquipmentInSlot(i + 1);
                prev[i] = s == null ? null : s.copy();
            }
            prevArmorMap.put(entity, prev);
            return;
        }
        for (int i = 0; i < 4; i++) {
            ItemStack from = prev[i];
            ItemStack to = entity.getEquipmentInSlot(i + 1);
            if (((from == null && to != null) || (from != null && to != null && from.getItem() != to.getItem()))) {
                if (!SpectatorUtils.isSpectator(entity) && !SpectatorUtils.wasSpectator(entity)) {
                    String sound = ArmorSoundsRegistry.getEquipSound(to);
                    if (sound != null) {
                        entity.worldObj.playSoundAtEntity(entity, sound, 1, 1);
                    }
                }
            }
            prev[i] = to == null ? null : to.copy();
        }
    }
}
