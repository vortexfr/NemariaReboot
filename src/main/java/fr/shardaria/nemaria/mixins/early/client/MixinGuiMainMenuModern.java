package fr.shardaria.nemaria.mixins.early.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Modernizes GuiMainMenu layout & panorama to match Minecraft 26.3:
 * - 26.3 Panorama background (panorama_0..5)
 * - Full-width Mods button (removes dead 1.7.10 Realms button)
 */
@Mixin(GuiMainMenu.class)
public abstract class MixinGuiMainMenuModern extends GuiScreen {

    @Shadow
    @Final
    @Mutable
    private static ResourceLocation[] titlePanoramaPaths;

    @Inject(method = "initGui", at = @At("HEAD"))
    private void nemaria$apply263Panorama(CallbackInfo ci) {
        titlePanoramaPaths = new ResourceLocation[]{
                new ResourceLocation("nemaria:textures/gui/title/background/panorama_0.png"),
                new ResourceLocation("nemaria:textures/gui/title/background/panorama_1.png"),
                new ResourceLocation("nemaria:textures/gui/title/background/panorama_2.png"),
                new ResourceLocation("nemaria:textures/gui/title/background/panorama_3.png"),
                new ResourceLocation("nemaria:textures/gui/title/background/panorama_4.png"),
                new ResourceLocation("nemaria:textures/gui/title/background/panorama_5.png")
        };
    }

    @Inject(method = "initGui", at = @At("TAIL"))
    private void nemaria$modernizeMainMenu(CallbackInfo ci) {
        GuiButton realmsBtn = null;
        GuiButton modsBtn = null;
        for (Object obj : this.buttonList) {
            GuiButton btn = (GuiButton) obj;
            if (btn.id == 14) {
                realmsBtn = btn;
            } else if (btn.id == 6) {
                modsBtn = btn;
            }
        }
        if (realmsBtn != null) {
            this.buttonList.remove(realmsBtn);
        }
        if (modsBtn != null) {
            modsBtn.xPosition = this.width / 2 - 100;
            modsBtn.width = 200;
        }
    }

    @Inject(method = "drawScreen", at = @At("TAIL"))
    private void nemaria$drawModernVersionBadge(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        this.drawCenteredString(this.fontRendererObj, "Nemaria 26.3", this.width / 2, 95, 0xFFE0E0E0);
    }
}
