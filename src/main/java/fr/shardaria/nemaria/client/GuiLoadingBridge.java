package fr.shardaria.nemaria.client;

import fr.shardaria.nemaria.client.loading.LoadingScreenRenderer;
import fr.shardaria.nemaria.client.loading.LoadingScreenRenderManager;
import fr.shardaria.nemaria.client.loading.LoadingScreenStateTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

public class GuiLoadingBridge extends GuiScreen {

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        LoadingScreenRenderManager.getRenderer().render(Minecraft.getMinecraft(), width, height, LoadingScreenStateTracker.snapshot());
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
