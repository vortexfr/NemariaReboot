package fr.shardaria.nemaria.mixins.early.ocean.client;

import fr.shardaria.nemaria.core.ducks.ISwimPlayer;
import fr.shardaria.nemaria.core.elytra.IElytraPlayer;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderPlayer.class)
public class MixinRenderPlayerSwim {

    @Inject(
        method = "rotateCorpse(Lnet/minecraft/client/entity/AbstractClientPlayer;FFF)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;rotateCorpse(Lnet/minecraft/entity/EntityLivingBase;FFF)V",
            shift = At.Shift.AFTER
        )
    )
    private void nemaria$rotateForSwimming(AbstractClientPlayer player, float p_77043_2_, float p_77043_3_, float partialTicks, CallbackInfo ci) {
        if (player instanceof IElytraPlayer && ((IElytraPlayer) player).etfu$isElytraFlying()) {
            return;
        }
        if (player instanceof ISwimPlayer) {
            float swim = ((ISwimPlayer) player).nemaria$getSwimAmount(partialTicks);
            if (swim > 0.0F) {
                float pitch = player.isInWater() ? -90.0F - player.rotationPitch : -90.0F;
                GL11.glRotatef(swim * pitch, 1.0F, 0.0F, 0.0F);
                GL11.glTranslatef(0.0F, 0.2F * swim, -0.2F * swim);
            }
        }
    }
}
