package fr.shardaria.nemaria.mixins.early.ocean.client;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.MovementInput;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayerSP.class)
public abstract class MixinEntityPlayerSPSwim extends AbstractClientPlayer {

    @Shadow
    public MovementInput movementInput;

    public MixinEntityPlayerSPSwim(World world, GameProfile profile) {
        super(world, profile);
    }

    @Inject(method = "onLivingUpdate", at = @At("TAIL"))
    private void nemaria$allowUnderwaterSprint(CallbackInfo ci) {
        if (this.isInWater() && this.movementInput != null) {
            if (this.movementInput.moveForward >= 0.8F) {
                boolean sprintKey = Minecraft.getMinecraft().gameSettings.keyBindSprint.getIsKeyPressed();
                if (!this.isSprinting() && sprintKey && (this.getFoodStats().getFoodLevel() > 6 || this.capabilities.allowFlying)) {
                    this.setSprinting(true);
                }
            } else if (this.isSprinting()) {
                this.setSprinting(false);
            }
        }
    }
}
