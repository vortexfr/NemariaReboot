package fr.shardaria.nemaria.mixins.early.ocean.client;

import fr.shardaria.nemaria.core.ducks.ISwimPlayer;
import fr.shardaria.nemaria.core.elytra.IElytraPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBiped.class)
public class MixinModelBipedSwim {

    @Shadow public ModelRenderer bipedHead;
    @Shadow public ModelRenderer bipedHeadwear;
    @Shadow public ModelRenderer bipedRightArm;
    @Shadow public ModelRenderer bipedLeftArm;
    @Shadow public ModelRenderer bipedRightLeg;
    @Shadow public ModelRenderer bipedLeftLeg;

    @Inject(method = "setRotationAngles", at = @At("RETURN"))
    private void nemaria$setSwimAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn, CallbackInfo ci) {
        if (entityIn instanceof IElytraPlayer && ((IElytraPlayer) entityIn).etfu$isElytraFlying()) {
            return;
        }
        if (entityIn instanceof ISwimPlayer) {
            float swim = ((ISwimPlayer) entityIn).nemaria$getSwimAmount(0.0F);
            if (swim > 0.0F) {
                float f = limbSwing * 0.5F + ageInTicks * 0.15F;
                this.bipedHead.rotateAngleX = -((float) Math.PI / 4F) * swim + this.bipedHead.rotateAngleX * (1.0F - swim);
                this.bipedHeadwear.rotateAngleX = this.bipedHead.rotateAngleX;

                // Breaststroke / crawl sweep matching 1.13+
                float armSweep = MathHelper.sin(f);
                this.bipedRightArm.rotateAngleX = (-2.8F + armSweep * 0.65F) * swim + this.bipedRightArm.rotateAngleX * (1.0F - swim);
                this.bipedLeftArm.rotateAngleX = (-2.8F - armSweep * 0.65F) * swim + this.bipedLeftArm.rotateAngleX * (1.0F - swim);
                this.bipedRightArm.rotateAngleZ = (0.35F + MathHelper.cos(f) * 0.3F) * swim + this.bipedRightArm.rotateAngleZ * (1.0F - swim);
                this.bipedLeftArm.rotateAngleZ = (-0.35F - MathHelper.cos(f) * 0.3F) * swim + this.bipedLeftArm.rotateAngleZ * (1.0F - swim);

                this.bipedRightLeg.rotateAngleX = MathHelper.cos(f * 1.4F) * 0.45F * swim + this.bipedRightLeg.rotateAngleX * (1.0F - swim);
                this.bipedLeftLeg.rotateAngleX = -MathHelper.cos(f * 1.4F) * 0.45F * swim + this.bipedLeftLeg.rotateAngleX * (1.0F - swim);
            }
        }
    }
}
