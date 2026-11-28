package fr.shardaria.nemaria.mixins.early.client;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.WorldType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the 1.7.10 Create World screen with the modern Minecraft 1.20+ / 26.3
 * 3-tab Create World UI (Game | World | More) including Difficulty selector.
 */
@Mixin(GuiCreateWorld.class)
public abstract class MixinGuiCreateWorldModern extends GuiScreen {

    @Shadow private GuiTextField field_146333_g; // worldNameField
    @Shadow private GuiTextField field_146335_h; // seedField
    @Shadow private String field_146336_i;       // folderName
    @Shadow private String field_146342_r;       // gameMode
    @Shadow private boolean field_146341_s;      // mapFeatures
    @Shadow private boolean field_146340_t;      // allowCommands
    @Shadow private boolean field_146338_v;      // bonusChest
    @Shadow private boolean field_146337_w;      // hardcore
    @Shadow private boolean field_146344_y;      // inMoreWorldOptionsDisplay
    @Shadow private GuiButton field_146343_z;    // btnGameMode
    @Shadow private GuiButton field_146324_A;    // btnMoreOptions
    @Shadow private GuiButton field_146325_B;    // btnMapFeatures
    @Shadow private GuiButton field_146326_C;    // btnBonusItems
    @Shadow private GuiButton field_146320_D;    // btnMapType
    @Shadow private GuiButton field_146321_E;    // btnAllowCommands
    @Shadow private GuiButton field_146322_F;    // btnCustomizeType
    @Shadow private int field_146331_K;          // selectedIndex (world type)

    @Unique private int nemaria$activeTab = 0; // 0=Game, 1=World, 2=More
    @Unique private GuiButton nemaria$tabGame;
    @Unique private GuiButton nemaria$tabWorld;
    @Unique private GuiButton nemaria$tabMore;
    @Unique private GuiButton nemaria$btnDifficulty;

    @SuppressWarnings("unchecked")
    @Inject(method = "initGui", at = @At("TAIL"))
    private void nemaria$initModernCreateWorld(CallbackInfo ci) {
        // Hide legacy "More World Options..." button
        if (this.field_146324_A != null) {
            this.field_146324_A.visible = false;
        }

        int tabY = 6;
        this.nemaria$tabGame = new GuiButton(100, this.width / 2 - 148, tabY, 96, 20, "Game");
        this.nemaria$tabWorld = new GuiButton(101, this.width / 2 - 48, tabY, 96, 20, "World");
        this.nemaria$tabMore = new GuiButton(102, this.width / 2 + 52, tabY, 96, 20, "More");
        this.buttonList.add(this.nemaria$tabGame);
        this.buttonList.add(this.nemaria$tabWorld);
        this.buttonList.add(this.nemaria$tabMore);

        this.nemaria$btnDifficulty = new GuiButton(103, this.width / 2 - 104, 132, 208, 20, getDifficultyLabel());
        this.buttonList.add(this.nemaria$btnDifficulty);

        // Position fields cleanly for 26.3 layout
        this.field_146333_g.xPosition = this.width / 2 - 104;
        this.field_146333_g.yPosition = 64;
        this.field_146333_g.width = 208;

        this.field_146335_h.xPosition = this.width / 2 - 104;
        this.field_146335_h.yPosition = 104;
        this.field_146335_h.width = 208;

        nemaria$applyTabVisibility();
    }

    @Unique
    private void nemaria$applyTabVisibility() {
        // Keep vanilla field_146344_y synced so keyTyped/mouseClicked route to the visible text box
        this.field_146344_y = (this.nemaria$activeTab == 1);

        boolean isGame = (this.nemaria$activeTab == 0);
        boolean isWorld = (this.nemaria$activeTab == 1);
        boolean isMore = (this.nemaria$activeTab == 2);

        this.field_146333_g.setVisible(isGame);
        this.field_146333_g.setFocused(isGame);
        this.field_146343_z.visible = isGame;
        this.field_146343_z.xPosition = this.width / 2 - 104;
        this.field_146343_z.yPosition = 104;
        this.field_146343_z.width = 208;

        this.nemaria$btnDifficulty.visible = isGame;
        this.nemaria$btnDifficulty.enabled = !this.field_146337_w;
        this.nemaria$btnDifficulty.displayString = getDifficultyLabel();

        this.field_146321_E.visible = isGame || isMore;
        this.field_146321_E.xPosition = this.width / 2 - 104;
        this.field_146321_E.yPosition = isGame ? 160 : 88;
        this.field_146321_E.width = 208;

        this.field_146320_D.visible = isWorld;
        this.field_146320_D.xPosition = this.width / 2 - 104;
        this.field_146320_D.yPosition = 58;
        boolean hasCustomize = WorldType.worldTypes[this.field_146331_K] != null && WorldType.worldTypes[this.field_146331_K].isCustomizable();
        this.field_146320_D.width = hasCustomize ? 138 : 208;

        this.field_146322_F.visible = isWorld && hasCustomize;
        this.field_146322_F.xPosition = this.width / 2 + 38;
        this.field_146322_F.yPosition = 58;
        this.field_146322_F.width = 66;

        this.field_146335_h.setVisible(isWorld);
        this.field_146335_h.setFocused(isWorld);

        this.field_146325_B.visible = isWorld;
        this.field_146325_B.xPosition = this.width / 2 - 104;
        this.field_146325_B.yPosition = 140;
        this.field_146325_B.width = 208;

        this.field_146326_C.visible = isWorld || isMore;
        this.field_146326_C.xPosition = this.width / 2 - 104;
        this.field_146326_C.yPosition = isWorld ? 168 : 116;
        this.field_146326_C.width = 208;
    }

    @Unique
    private String getDifficultyLabel() {
        EnumDifficulty diff = this.field_146337_w ? EnumDifficulty.HARD : this.mc.gameSettings.difficulty;
        return I18n.format("options.difficulty") + ": " + I18n.format(diff.getDifficultyResourceKey());
    }

    @Inject(method = "actionPerformed", at = @At("HEAD"), cancellable = true)
    private void nemaria$onAction(GuiButton button, CallbackInfo ci) {
        if (!button.enabled) return;
        if (button.id == 100) {
            this.nemaria$activeTab = 0;
            nemaria$applyTabVisibility();
            ci.cancel();
        } else if (button.id == 101) {
            this.nemaria$activeTab = 1;
            nemaria$applyTabVisibility();
            ci.cancel();
        } else if (button.id == 102) {
            this.nemaria$activeTab = 2;
            nemaria$applyTabVisibility();
            ci.cancel();
        } else if (button.id == 103) {
            int next = (this.mc.gameSettings.difficulty.getDifficultyId() + 1) % 4;
            this.mc.gameSettings.difficulty = EnumDifficulty.getDifficultyEnum(next);
            this.mc.gameSettings.saveOptions();
            this.nemaria$btnDifficulty.displayString = getDifficultyLabel();
            ci.cancel();
        }
    }

    @Inject(method = "actionPerformed", at = @At("TAIL"))
    private void nemaria$afterAction(GuiButton button, CallbackInfo ci) {
        if (button.id == 2 || button.id == 5 || button.id == 4 || button.id == 6 || button.id == 7) {
            nemaria$applyTabVisibility();
        }
    }

    @Inject(method = "drawScreen", at = @At("HEAD"), cancellable = true)
    private void nemaria$drawModernCreateWorld(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        this.drawDefaultBackground();

        // Modern 26.3 header & footer translucent bars
        Gui.drawRect(0, 0, this.width, 32, 0x80000000);
        Gui.drawRect(0, 32, this.width, 33, 0x60FFFFFF);
        Gui.drawRect(0, this.height - 36, this.width, this.height, 0x80000000);
        Gui.drawRect(0, this.height - 37, this.width, this.height - 36, 0x60FFFFFF);

        if (this.nemaria$activeTab == 0) {
            this.drawString(this.fontRendererObj, I18n.format("selectWorld.enterName"), this.width / 2 - 104, 51, 0xFFE0E0E0);
            this.drawString(this.fontRendererObj, I18n.format("selectWorld.resultFolder") + " " + this.field_146336_i, this.width / 2 - 104, 88, 0xFFA0A0A0);
            this.field_146333_g.drawTextBox();
        } else if (this.nemaria$activeTab == 1) {
            this.drawString(this.fontRendererObj, I18n.format("selectWorld.enterSeed"), this.width / 2 - 104, 91, 0xFFE0E0E0);
            this.drawString(this.fontRendererObj, I18n.format("selectWorld.seedInfo"), this.width / 2 - 104, 127, 0xFFA0A0A0);
            this.field_146335_h.drawTextBox();
        } else {
            this.drawCenteredString(this.fontRendererObj, "More World Options", this.width / 2, 56, 0xFFFFFFFF);
            this.drawCenteredString(this.fontRendererObj, "World: " + this.field_146333_g.getText().trim() + "  |  Mode: " + this.field_146342_r, this.width / 2, 70, 0xFFA0A0A0);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);

        // Active tab indicator underline
        GuiButton activeBtn = (this.nemaria$activeTab == 0) ? this.nemaria$tabGame : (this.nemaria$activeTab == 1 ? this.nemaria$tabWorld : this.nemaria$tabMore);
        if (activeBtn != null) {
            Gui.drawRect(activeBtn.xPosition, activeBtn.yPosition + 19, activeBtn.xPosition + activeBtn.width, activeBtn.yPosition + 21, 0xFFFFFFFF);
        }

        ci.cancel();
    }
}
