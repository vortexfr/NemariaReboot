package fr.shardaria.nemaria.mixins.early.ocean.client;

import fr.shardaria.nemaria.core.ducks.ISwimPlayer;
import fr.shardaria.nemaria.core.elytra.IElytraPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public class MixinEntityRendererSwim {

    @Shadow
    private Minecraft mc;

    @Inject(method = "orientCamera", at = @At("TAIL"))
    private void nemaria$adjustThirdPersonForSwim(float partialTicks, CallbackInfo ci) {
        if (this.mc.gameSettings.thirdPersonView > 0 && this.mc.renderViewEntity instanceof ISwimPlayer) {
            if (this.mc.renderViewEntity instanceof IElytraPlayer && ((IElytraPlayer) this.mc.renderViewEntity).etfu$isElytraFlying()) {
                return;
            }
            float swim = ((ISwimPlayer) this.mc.renderViewEntity).nemaria$getSwimAmount(partialTicks);
            if (swim > 0.0F) {
                GL11.glTranslatef(0.0F, 1.22F * swim, 0.0F);
            }
        }
    }
}
