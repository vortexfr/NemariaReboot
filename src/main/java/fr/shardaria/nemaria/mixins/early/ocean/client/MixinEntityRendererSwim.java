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
        // Eye height is already smoothly interpolated via MixinEntityPlayerSwim.getEyeHeight
    }
}
