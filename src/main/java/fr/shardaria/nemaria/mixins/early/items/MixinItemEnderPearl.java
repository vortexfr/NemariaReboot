package fr.shardaria.nemaria.mixins.early.items;

import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

/**
 * Allows throwing Ender Pearls in Creative mode (like modern Minecraft 1.9+)
 * without consuming the item.
 */
@Mixin(ItemEnderPearl.class)
public class MixinItemEnderPearl {

    private static final Random NEMARIA_PEARL_RAND = new Random();

    @Inject(method = "onItemRightClick", at = @At("HEAD"), cancellable = true)
    private void nemaria$allowCreativeEnderPearl(ItemStack stack, World world, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
        if (!player.capabilities.isCreativeMode) {
            return;
        }
        world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (NEMARIA_PEARL_RAND.nextFloat() * 0.4F + 0.8F));
        if (!world.isRemote) {
            world.spawnEntityInWorld(new EntityEnderPearl(world, player));
        }
        cir.setReturnValue(stack);
    }
}
