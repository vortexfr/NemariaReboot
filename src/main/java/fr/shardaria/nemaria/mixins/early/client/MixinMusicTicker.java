package fr.shardaria.nemaria.mixins.early.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

/**
 * Plays Minecraft 26.3 menu music (mc_modern:music.menu) on the Main Menu.
 */
@Mixin(MusicTicker.class)
public class MixinMusicTicker {

    @Shadow
    private Random field_147679_a;

    @Shadow
    private Minecraft field_147677_b;

    @Shadow
    private ISound field_147678_c;

    @Shadow
    private int field_147676_d;

    @Unique
    private static final ResourceLocation NEMARIA_MENU_MUSIC = new ResourceLocation("mc_modern:music.menu");

    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void nemaria$playModernMenuMusic(CallbackInfo ci) {
        MusicTicker.MusicType type = this.field_147677_b.func_147109_W();
        if (type != MusicTicker.MusicType.MENU) {
            return;
        }

        if (this.field_147678_c != null) {
            if (!NEMARIA_MENU_MUSIC.equals(this.field_147678_c.getPositionedSoundLocation())) {
                this.field_147677_b.getSoundHandler().stopSound(this.field_147678_c);
                this.field_147676_d = MathHelper.getRandomIntegerInRange(this.field_147679_a, 0, type.func_148634_b() / 2);
            }
            if (!this.field_147677_b.getSoundHandler().isSoundPlaying(this.field_147678_c)) {
                this.field_147678_c = null;
                this.field_147676_d = Math.min(MathHelper.getRandomIntegerInRange(this.field_147679_a, type.func_148634_b(), type.func_148633_c()), this.field_147676_d);
            }
        }

        if (this.field_147678_c == null && this.field_147676_d-- <= 0) {
            this.field_147678_c = PositionedSoundRecord.func_147673_a(NEMARIA_MENU_MUSIC);
            this.field_147677_b.getSoundHandler().playSound(this.field_147678_c);
            this.field_147676_d = Integer.MAX_VALUE;
        }
        ci.cancel();
    }
}
