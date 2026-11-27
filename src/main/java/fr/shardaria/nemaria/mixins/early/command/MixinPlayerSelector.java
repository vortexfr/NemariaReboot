package fr.shardaria.nemaria.mixins.early.command;

import net.minecraft.command.ICommandSender;
import net.minecraft.command.PlayerSelector;
import net.minecraft.entity.player.EntityPlayerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerSelector.class)
public class MixinPlayerSelector {

    @Inject(method = "matchPlayers", at = @At("HEAD"), cancellable = true)
    private static void nemaria$supportSelfSelector(ICommandSender sender, String token, CallbackInfoReturnable<EntityPlayerMP[]> cir) {
        if (token != null && (token.equals("@s") || token.startsWith("@s["))) {
            if (sender instanceof EntityPlayerMP) {
                cir.setReturnValue(new EntityPlayerMP[]{(EntityPlayerMP) sender});
            } else {
                cir.setReturnValue(new EntityPlayerMP[0]);
            }
        }
    }

    @Inject(method = "hasArguments", at = @At("HEAD"), cancellable = true)
    private static void nemaria$hasArgumentsSelf(String token, CallbackInfoReturnable<Boolean> cir) {
        if (token != null && (token.equals("@s") || token.startsWith("@s["))) {
            cir.setReturnValue(true);
        }
    }
}
