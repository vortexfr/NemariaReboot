package fr.shardaria.nemaria.mixins.early.spectator;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fr.shardaria.nemaria.api.spectator.SpectatorUtils;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Slot.class)
public class MixinSlot {
	@WrapMethod(method = "canTakeStack")
	private boolean cancelTake(EntityPlayer p_82869_1_, Operation<Boolean> original) {
        return !SpectatorUtils.isSpectator(p_82869_1_) && original.call(p_82869_1_);
	}
}
