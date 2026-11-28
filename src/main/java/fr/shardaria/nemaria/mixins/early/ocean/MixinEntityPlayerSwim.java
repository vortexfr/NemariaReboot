package fr.shardaria.nemaria.mixins.early.ocean;

import fr.shardaria.nemaria.core.ducks.ISwimPlayer;
import fr.shardaria.nemaria.core.elytra.IElytraPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayerSwim extends EntityLivingBase implements ISwimPlayer {

    @Shadow
    public PlayerCapabilities capabilities;

    @Shadow
    public abstract boolean isPlayerSleeping();

    @Unique
    private float nemaria$swimAmount;
    @Unique
    private float nemaria$prevSwimAmount;
    @Unique
    private boolean nemaria$wasSwimming;

    public MixinEntityPlayerSwim(World world) {
        super(world);
    }

    @Override
    public boolean nemaria$isSwimming() {
        return this.isInWater() && this.isSprinting() && !this.isRiding() && !this.capabilities.isFlying;
    }

    @Override
    public float nemaria$getSwimAmount(float partialTicks) {
        return this.nemaria$prevSwimAmount + (this.nemaria$swimAmount - this.nemaria$prevSwimAmount) * partialTicks;
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void nemaria$updateSwimState(CallbackInfo ci) {
        this.nemaria$prevSwimAmount = this.nemaria$swimAmount;
        boolean swimming = this.nemaria$isSwimming();
        if (swimming) {
            this.nemaria$swimAmount = Math.min(1.0F, this.nemaria$swimAmount + 0.1F);
            this.setSize(0.6F, 0.6F);
            this.nemaria$wasSwimming = true;
        } else {
            this.nemaria$swimAmount = Math.max(0.0F, this.nemaria$swimAmount - 0.1F);
            if (this.nemaria$wasSwimming) {
                this.nemaria$wasSwimming = false;
                if (!this.isPlayerSleeping() && !(this instanceof IElytraPlayer && ((IElytraPlayer) this).etfu$isElytraFlying())) {
                    this.setSize(0.6F, 1.8F);
                }
            }
        }
    }

    @Inject(method = "getEyeHeight", at = @At("HEAD"), cancellable = true)
    private void nemaria$swimEyeHeight(CallbackInfoReturnable<Float> cir) {
        if (this.nemaria$swimAmount > 0.01F && !this.isPlayerSleeping()) {
            float defaultEye = 1.62F;
            cir.setReturnValue(defaultEye + (0.4F - defaultEye) * this.nemaria$swimAmount);
        }
    }

    @Inject(method = "moveEntityWithHeading", at = @At("HEAD"))
    private void nemaria$swimSpeedAndPitch(float strafe, float forward, CallbackInfo ci) {
        if (this.nemaria$isSwimming() && !this.capabilities.isFlying) {
            // Counteract 1.7.10 water gravity so the player swims cleanly along look pitch
            this.motionY += 0.02D;
            if (forward > 0.0F) {
                Vec3 look = this.getLookVec();
                double speedBoost = 0.028D;
                this.motionX += look.xCoord * speedBoost;
                this.motionY += look.yCoord * speedBoost;
                this.motionZ += look.zCoord * speedBoost;
            }
        }
    }
}
