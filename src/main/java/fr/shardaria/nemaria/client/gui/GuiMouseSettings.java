package fr.shardaria.nemaria.client.gui;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiOptionSlider;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;

/**
 * Modern Minecraft Mouse Settings sub-screen (opened from Controls).
 */
@SideOnly(Side.CLIENT)
public class GuiMouseSettings extends GuiScreen {

    private final GuiScreen parentScreen;
    private final GameSettings options;

    private static final GameSettings.Options[] MOUSE_OPTIONS = new GameSettings.Options[]{
            GameSettings.Options.SENSITIVITY,
            GameSettings.Options.INVERT_MOUSE,
            GameSettings.Options.TOUCHSCREEN
    };

    public GuiMouseSettings(GuiScreen parent, GameSettings options) {
        this.parentScreen = parent;
        this.options = options;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        this.buttonList.clear();
        int i = 0;
        for (GameSettings.Options opt : MOUSE_OPTIONS) {
            int x = this.width / 2 - 155 + (i % 2) * 160;
            int y = this.height / 6 + 24 * (i >> 1);
            if (opt.getEnumFloat()) {
                this.buttonList.add(new GuiOptionSlider(opt.returnEnumOrdinal(), x, y, opt));
            } else {
                this.buttonList.add(new GuiOptionButton(opt.returnEnumOrdinal(), x, y, opt, this.options.getKeyBinding(opt)));
            }
            i++;
        }
        this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height - 28, I18n.format("gui.done")));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (!button.enabled) return;
        if (button.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.parentScreen);
        } else if (button.id < 100 && button instanceof GuiOptionButton) {
            this.options.setOptionValue(((GuiOptionButton) button).returnEnumOptions(), 1);
            button.displayString = this.options.getKeyBinding(GameSettings.Options.getEnumOptions(button.id));
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRendererObj, "Mouse Settings", this.width / 2, 15, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
