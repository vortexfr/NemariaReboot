package fr.shardaria.nemaria.mixins.early.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Iterator;

/**
 * Modernizes GuiOptions to match Minecraft 26.3:
 * Removes obsolete 1.7.10 Twitch Stream, Snooper, and Super Secret Settings buttons
 * and arranges the remaining modern options in a clean symmetrical 2-column grid.
 */
@Mixin(GuiOptions.class)
public abstract class MixinGuiOptionsModern extends GuiScreen {

    @Inject(method = "initGui", at = @At("TAIL"))
    private void nemaria$modernizeOptions(CallbackInfo ci) {
        Iterator<?> it = this.buttonList.iterator();
        while (it.hasNext()) {
            GuiButton btn = (GuiButton) it.next();
            if (btn.id == 104 || btn.id == 107 || btn.id == 8675309) {
                it.remove();
            }
        }

        int baseY = this.height / 6 + 36;
        for (Object obj : this.buttonList) {
            GuiButton btn = (GuiButton) obj;
            switch (btn.id) {
                case 106: // Music & Sounds
                    btn.xPosition = this.width / 2 - 155;
                    btn.yPosition = baseY;
                    btn.width = 150;
                    break;
                case 101: // Video Settings
                    btn.xPosition = this.width / 2 + 5;
                    btn.yPosition = baseY;
                    btn.width = 150;
                    break;
                case 100: // Controls
                    btn.xPosition = this.width / 2 - 155;
                    btn.yPosition = baseY + 24;
                    btn.width = 150;
                    break;
                case 102: // Language
                    btn.xPosition = this.width / 2 + 5;
                    btn.yPosition = baseY + 24;
                    btn.width = 150;
                    break;
                case 103: // Chat Settings
                    btn.xPosition = this.width / 2 - 155;
                    btn.yPosition = baseY + 48;
                    btn.width = 150;
                    break;
                case 105: // Resource Packs
                    btn.xPosition = this.width / 2 + 5;
                    btn.yPosition = baseY + 48;
                    btn.width = 150;
                    break;
                case 200: // Done
                    btn.xPosition = this.width / 2 - 100;
                    btn.yPosition = this.height - 28;
                    btn.width = 200;
                    btn.displayString = I18n.format("gui.done");
                    break;
            }
        }
    }
}
