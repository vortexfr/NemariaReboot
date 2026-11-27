package fr.shardaria.nemaria.mixins.early.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Session;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sets the game window title to "Nemaria - <username>".
 */
@Mixin(Minecraft.class)
public class MixinMinecraftTitle {

    @Shadow
    private Session session;

    @Inject(method = "startGame", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/Display;setTitle(Ljava/lang/String;)V", shift = At.Shift.AFTER, remap = false))
    private void nemaria$setWindowTitle(CallbackInfo ci) {
        String playerName = (this.session != null && this.session.getUsername() != null)
                ? this.session.getUsername()
                : "Player";
        Display.setTitle("Nemaria - " + playerName);
    }
}
