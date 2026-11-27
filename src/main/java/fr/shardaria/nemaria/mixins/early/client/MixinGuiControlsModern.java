package fr.shardaria.nemaria.mixins.early.client;

import fr.shardaria.nemaria.client.gui.GuiMouseSettings;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Iterator;

/**
 * Modernizes GuiControls to match Minecraft 1.18+ / 26.3:
 * Replaces inline Sensitivity/Invert/Touchscreen clutter at the top with a dedicated
 * "Mouse Settings..." button and a clean header.
 */
@Mixin(GuiControls.class)
public abstract class MixinGuiControlsModern extends GuiScreen {

    @Shadow
    private GameSettings options;

    @SuppressWarnings("unchecked")
    @Inject(method = "initGui", at = @At("TAIL"))
    private void nemaria$modernizeControls(CallbackInfo ci) {
        // Remove the inline mouse sliders/toggles from the top bar (IDs < 100)
        Iterator<?> it = this.buttonList.iterator();
        while (it.hasNext()) {
            GuiButton btn = (GuiButton) it.next();
            if (btn.id < 100) {
                it.remove();
            }
        }
        // Add clean "Mouse Settings..." button at the top
        this.buttonList.add(new GuiButton(202, this.width / 2 - 155, 18, 150, 20, "Mouse Settings..."));
    }

    @Inject(method = "actionPerformed", at = @At("HEAD"), cancellable = true)
    private void nemaria$onMouseSettingsClick(GuiButton button, CallbackInfo ci) {
        if (button.id == 202) {
            this.mc.displayGuiScreen(new GuiMouseSettings(this, this.options));
            ci.cancel();
        }
    }
}
