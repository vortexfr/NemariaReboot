package fr.shardaria.nemaria.mixins.early.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.command.ICommand;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.ClientCommandHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Adds Minecraft 1.13+ Brigadier-style live command suggestions, syntax usage hints,
 * ghost completion, arrow-key navigation, and click-to-complete to GuiChat.
 */
@Mixin(GuiChat.class)
public abstract class MixinGuiChat extends GuiScreen {

    @Shadow
    protected GuiTextField inputField;

    @Shadow
    private List<String> field_146412_t;

    @Shadow
    private boolean field_146414_r;

    @Shadow
    public abstract void func_146405_a(String p_146405_1_, String p_146405_2_);

    @Unique
    private final List<String> nemaria$suggestions = new ArrayList<>();

    @Unique
    private String nemaria$usageHint = "";

    @Unique
    private String nemaria$lastText = "";

    @Unique
    private int nemaria$selectedIdx = 0;

    @Unique
    private int nemaria$scrollOffset = 0;

    @Unique
    private int nemaria$popupX = 4;

    @Unique
    private int nemaria$popupY = 0;

    @Unique
    private int nemaria$popupW = 0;

    @Unique
    private int nemaria$popupVisibleCount = 0;

    @Inject(method = "initGui", at = @At("TAIL"))
    private void nemaria$onInit(CallbackInfo ci) {
        this.nemaria$suggestions.clear();
        this.nemaria$usageHint = "";
        this.nemaria$lastText = "";
        this.nemaria$selectedIdx = 0;
        this.nemaria$scrollOffset = 0;
    }

    @Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
    private void nemaria$onKeyTypedHead(char typedChar, int keyCode, CallbackInfo ci) {
        String text = this.inputField.getText();
        if (text.startsWith("/") && !this.nemaria$suggestions.isEmpty()) {
            if (keyCode == 200) { // Up arrow
                this.nemaria$selectedIdx = (this.nemaria$selectedIdx - 1 + this.nemaria$suggestions.size()) % this.nemaria$suggestions.size();
                this.nemaria$ensureScrollVisible();
                ci.cancel();
                return;
            }
            if (keyCode == 208) { // Down arrow
                this.nemaria$selectedIdx = (this.nemaria$selectedIdx + 1) % this.nemaria$suggestions.size();
                this.nemaria$ensureScrollVisible();
                ci.cancel();
                return;
            }
            if (keyCode == 15) { // Tab
                this.nemaria$applySuggestion(this.nemaria$suggestions.get(this.nemaria$selectedIdx));
                ci.cancel();
                return;
            }
        }
    }

    @Inject(method = "keyTyped", at = @At("TAIL"))
    private void nemaria$onKeyTypedTail(char typedChar, int keyCode, CallbackInfo ci) {
        this.nemaria$refreshIfChanged();
    }

    @Inject(method = "func_146406_a", at = @At("TAIL"))
    private void nemaria$onServerTabComplete(String[] completions, CallbackInfo ci) {
        if (MinecraftServer.getServer() == null && this.inputField.getText().startsWith("/")) {
            this.nemaria$suggestions.clear();
            for (String s : this.field_146412_t) {
                this.nemaria$suggestions.add(EnumChatFormatting.getTextWithoutFormattingCodes(s));
            }
            this.nemaria$selectedIdx = 0;
            this.nemaria$scrollOffset = 0;
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void nemaria$onMouseClicked(int mouseX, int mouseY, int mouseButton, CallbackInfo ci) {
        if (mouseButton == 0 && !this.nemaria$suggestions.isEmpty() && this.nemaria$popupVisibleCount > 0) {
            int boxTop = this.nemaria$popupY;
            int boxBottom = boxTop + this.nemaria$popupVisibleCount * 12;
            if (mouseX >= this.nemaria$popupX && mouseX <= this.nemaria$popupX + this.nemaria$popupW
                    && mouseY >= boxTop && mouseY < boxBottom) {
                int row = (mouseY - boxTop) / 12;
                int idx = this.nemaria$scrollOffset + row;
                if (idx >= 0 && idx < this.nemaria$suggestions.size()) {
                    this.nemaria$applySuggestion(this.nemaria$suggestions.get(idx));
                    ci.cancel();
                }
            }
        }
    }

    @Inject(method = "drawScreen", at = @At("TAIL"))
    private void nemaria$onDrawScreen(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        this.nemaria$refreshIfChanged();
        String text = this.inputField.getText();
        if (!text.startsWith("/")) {
            return;
        }

        // 1. Inline ghost suggestion right after typed text
        if (!this.nemaria$suggestions.isEmpty() && this.inputField.getCursorPosition() == text.length()) {
            String currentToken = this.nemaria$getCurrentToken(text);
            String best = this.nemaria$suggestions.get(this.nemaria$selectedIdx);
            if (best.toLowerCase().startsWith(currentToken.toLowerCase()) && best.length() > currentToken.length()) {
                String remainder = best.substring(currentToken.length());
                int textX = 4 + this.fontRendererObj.getStringWidth(text);
                int textY = this.height - 12;
                this.fontRendererObj.drawStringWithShadow(remainder, textX, textY, 0xFF808080);
            }
        }

        // Compute X position of the current token for popup alignment
        int lastSpace = text.lastIndexOf(' ');
        String prefix = (lastSpace >= 0) ? text.substring(0, lastSpace + 1) : "/";
        int anchorX = Math.min(this.width - 140, 4 + this.fontRendererObj.getStringWidth(prefix));
        int baseY = this.height - 16;

        // 2. Syntax usage hint bar
        if (!this.nemaria$usageHint.isEmpty()) {
            int usageW = this.fontRendererObj.getStringWidth(this.nemaria$usageHint) + 6;
            int ux = Math.min(anchorX, this.width - usageW - 4);
            int uy = baseY - 12;
            Gui.drawRect(ux, uy, ux + usageW, uy + 12, 0xD0000000);
            this.fontRendererObj.drawStringWithShadow(this.nemaria$usageHint, ux + 3, uy + 2, 0xFFAAAAAA);
            baseY = uy - 1;
        }

        // 3. Floating suggestion popup (max 10 visible items)
        if (!this.nemaria$suggestions.isEmpty()) {
            int maxShow = Math.min(10, this.nemaria$suggestions.size());
            int maxW = 60;
            for (int i = 0; i < maxShow; i++) {
                String s = this.nemaria$suggestions.get(this.nemaria$scrollOffset + i);
                int w = this.fontRendererObj.getStringWidth(s) + 8;
                if (w > maxW) maxW = w;
            }
            int px = Math.min(anchorX, this.width - maxW - 4);
            int py = baseY - maxShow * 12;

            this.nemaria$popupX = px;
            this.nemaria$popupY = py;
            this.nemaria$popupW = maxW;
            this.nemaria$popupVisibleCount = maxShow;

            Gui.drawRect(px, py, px + maxW, py + maxShow * 12, 0xD0000000);
            for (int i = 0; i < maxShow; i++) {
                int idx = this.nemaria$scrollOffset + i;
                String s = this.nemaria$suggestions.get(idx);
                int rowY = py + i * 12;
                boolean selected = (idx == this.nemaria$selectedIdx);
                boolean hovered = mouseX >= px && mouseX <= px + maxW && mouseY >= rowY && mouseY < rowY + 12;
                if (selected || hovered) {
                    Gui.drawRect(px, rowY, px + maxW, rowY + 12, 0x40FFFFFF);
                }
                int color = selected ? 0xFFFFFF55 : 0xFFCCCCCC;
                this.fontRendererObj.drawStringWithShadow(s, px + 4, rowY + 2, color);
            }
        } else {
            this.nemaria$popupVisibleCount = 0;
        }
    }

    @Unique
    private void nemaria$refreshIfChanged() {
        String text = this.inputField.getText();
        if (text.equals(this.nemaria$lastText)) {
            return;
        }
        this.nemaria$lastText = text;
        this.nemaria$suggestions.clear();
        this.nemaria$usageHint = "";
        this.nemaria$selectedIdx = 0;
        this.nemaria$scrollOffset = 0;

        if (!text.startsWith("/")) {
            return;
        }

        MinecraftServer server = MinecraftServer.getServer();
        String withoutSlash = text.substring(1);
        int firstSpace = withoutSlash.indexOf(' ');

        if (firstSpace < 0) {
            // Typing command name
            String prefix = withoutSlash.toLowerCase();
            if (server != null) {
                @SuppressWarnings("unchecked")
                Map<String, ICommand> commands = server.getCommandManager().getCommands();
                List<String> names = new ArrayList<>();
                for (Map.Entry<String, ICommand> entry : commands.entrySet()) {
                    String cmdName = entry.getKey();
                    if (cmdName.toLowerCase().startsWith(prefix) && !names.contains(cmdName)) {
                        names.add(cmdName);
                    }
                }
                Collections.sort(names);
                this.nemaria$suggestions.addAll(names);
                if (!this.nemaria$suggestions.isEmpty()) {
                    ICommand firstCmd = commands.get(this.nemaria$suggestions.get(0));
                    if (firstCmd != null) {
                        String usage = firstCmd.getCommandUsage(Minecraft.getMinecraft().thePlayer);
                        if (usage != null) {
                            this.nemaria$usageHint = usage.startsWith("/") ? usage : "/" + usage;
                        }
                    }
                }
            } else {
                this.field_146414_r = false;
                this.func_146405_a(text, withoutSlash);
            }
        } else {
            // Typing command arguments
            String cmdName = withoutSlash.substring(0, firstSpace);
            String rest = withoutSlash.substring(firstSpace + 1);
            if (server != null) {
                @SuppressWarnings("unchecked")
                Map<String, ICommand> commands = server.getCommandManager().getCommands();
                ICommand cmd = commands.get(cmdName);
                if (cmd == null) {
                    cmd = ClientCommandHandler.instance.getCommands().get(cmdName);
                }
                if (cmd != null) {
                    String usage = cmd.getCommandUsage(Minecraft.getMinecraft().thePlayer);
                    if (usage != null) {
                        this.nemaria$usageHint = usage.startsWith("/") ? usage : "/" + usage;
                    }
                    String[] args = rest.split(" ", -1);
                    @SuppressWarnings("unchecked")
                    List<String> tab = cmd.addTabCompletionOptions(Minecraft.getMinecraft().thePlayer, args);
                    if (tab != null) {
                        for (String s : tab) {
                            String clean = EnumChatFormatting.getTextWithoutFormattingCodes(s);
                            if (!this.nemaria$suggestions.contains(clean)) {
                                this.nemaria$suggestions.add(clean);
                            }
                        }
                    }
                    // Add modern @s / @p / @a / @r / @e target selectors when player/target argument is expected
                    String currentToken = args[args.length - 1].toLowerCase();
                    if (usage != null && (usage.contains("<player>") || usage.contains("<target>") || cmd.isUsernameIndex(args, args.length - 1))) {
                        for (String sel : new String[]{"@s", "@p", "@a", "@r", "@e"}) {
                            if (sel.startsWith(currentToken) && !this.nemaria$suggestions.contains(sel)) {
                                this.nemaria$suggestions.add(sel);
                            }
                        }
                    }
                }
            } else {
                this.field_146414_r = false;
                this.func_146405_a(text, this.nemaria$getCurrentToken(text));
            }
        }
    }

    @Unique
    private void nemaria$applySuggestion(String suggestion) {
        String text = this.inputField.getText();
        int lastSpace = text.lastIndexOf(' ');
        String prefix = (lastSpace >= 0) ? text.substring(0, lastSpace + 1) : "/";
        String next = prefix + suggestion;
        this.inputField.setText(next);
        this.inputField.setCursorPositionEnd();
        this.nemaria$lastText = "";
        this.nemaria$refreshIfChanged();
    }

    @Unique
    private String nemaria$getCurrentToken(String text) {
        int lastSpace = text.lastIndexOf(' ');
        if (lastSpace >= 0) {
            return text.substring(lastSpace + 1);
        }
        return text.startsWith("/") ? text.substring(1) : text;
    }

    @Unique
    private void nemaria$ensureScrollVisible() {
        int maxShow = 10;
        if (this.nemaria$selectedIdx < this.nemaria$scrollOffset) {
            this.nemaria$scrollOffset = this.nemaria$selectedIdx;
        } else if (this.nemaria$selectedIdx >= this.nemaria$scrollOffset + maxShow) {
            this.nemaria$scrollOffset = this.nemaria$selectedIdx - maxShow + 1;
        }
    }
}
