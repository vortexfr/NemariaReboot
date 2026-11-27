package fr.shardaria.nemaria.client.gui;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.network.PacketTitle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.lwjgl.opengl.GL11;

/**
 * Renders Minecraft-style Title, Subtitle (center screen) and Action Bar (above hotbar).
 */
@SideOnly(Side.CLIENT)
public class TitleOverlayHandler {

    public static final TitleOverlayHandler INSTANCE = new TitleOverlayHandler();

    private String displayedTitle = "";
    private String displayedSubTitle = "";
    private int titlesTimer = 0;
    private int titleFadeIn = 10;
    private int titleDisplayTime = 70;
    private int titleFadeOut = 20;

    private String overlayMessage = "";
    private int overlayTimer = 0;

    public void handlePacket(PacketTitle msg) {
        switch (msg.type) {
            case TITLE:
                this.displayedTitle = msg.text != null ? msg.text : "";
                this.titlesTimer = this.titleFadeIn + this.titleDisplayTime + this.titleFadeOut;
                break;
            case SUBTITLE:
                this.displayedSubTitle = msg.text != null ? msg.text : "";
                break;
            case ACTIONBAR:
                this.overlayMessage = msg.text != null ? msg.text : "";
                this.overlayTimer = 60;
                break;
            case TIMES:
                this.titleFadeIn = Math.max(0, msg.fadeIn);
                this.titleDisplayTime = Math.max(0, msg.stay);
                this.titleFadeOut = Math.max(0, msg.fadeOut);
                if (this.titlesTimer > 0) {
                    this.titlesTimer = this.titleFadeIn + this.titleDisplayTime + this.titleFadeOut;
                }
                break;
            case CLEAR:
                this.displayedTitle = "";
                this.displayedSubTitle = "";
                this.titlesTimer = 0;
                break;
            case RESET:
                this.displayedTitle = "";
                this.displayedSubTitle = "";
                this.titlesTimer = 0;
                this.titleFadeIn = 10;
                this.titleDisplayTime = 70;
                this.titleFadeOut = 20;
                break;
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.isGamePaused()) {
            return;
        }
        if (this.titlesTimer > 0) {
            this.titlesTimer--;
            if (this.titlesTimer <= 0) {
                this.displayedTitle = "";
                this.displayedSubTitle = "";
            }
        }
        if (this.overlayTimer > 0) {
            this.overlayTimer--;
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.TEXT) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.gameSettings.hideGUI) {
            return;
        }

        ScaledResolution sr = event.resolution;
        int width = sr.getScaledWidth();
        int height = sr.getScaledHeight();
        FontRenderer font = mc.fontRenderer;
        float partialTicks = event.partialTicks;

        // 1. Action Bar (above hotbar)
        if (this.overlayTimer > 0 && !this.overlayMessage.isEmpty()) {
            float f = (float) this.overlayTimer - partialTicks;
            int alpha = (int) (f * 255.0F / 20.0F);
            alpha = MathHelper.clamp_int(alpha, 0, 255);
            if (alpha > 8) {
                GL11.glPushMatrix();
                GL11.glTranslatef((float) (width / 2), (float) (height - 68), 0.0F);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                int color = 0xFFFFFF | (alpha << 24);
                int strW = font.getStringWidth(this.overlayMessage);
                font.drawStringWithShadow(this.overlayMessage, -strW / 2, -4, color);
                GL11.glDisable(GL11.GL_BLEND);
                GL11.glPopMatrix();
            }
        }

        // 2. Title & Subtitle (middle of the screen)
        if (this.titlesTimer > 0 && (!this.displayedTitle.isEmpty() || !this.displayedSubTitle.isEmpty())) {
            float timeLeft = (float) this.titlesTimer - partialTicks;
            int alpha = 255;
            if (this.titlesTimer > this.titleFadeOut + this.titleDisplayTime) {
                float elapsed = (float) (this.titleFadeIn + this.titleDisplayTime + this.titleFadeOut) - timeLeft;
                alpha = (int) (elapsed * 255.0F / (float) Math.max(1, this.titleFadeIn));
            } else if (this.titlesTimer <= this.titleFadeOut) {
                alpha = (int) (timeLeft * 255.0F / (float) Math.max(1, this.titleFadeOut));
            }
            alpha = MathHelper.clamp_int(alpha, 0, 255);

            if (alpha > 8) {
                GL11.glPushMatrix();
                GL11.glTranslatef((float) (width / 2), (float) (height / 2), 0.0F);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                int color = 0xFFFFFF | (alpha << 24);

                if (!this.displayedTitle.isEmpty()) {
                    GL11.glPushMatrix();
                    GL11.glScalef(4.0F, 4.0F, 4.0F);
                    int titleW = font.getStringWidth(this.displayedTitle);
                    font.drawStringWithShadow(this.displayedTitle, -titleW / 2, -10, color);
                    GL11.glPopMatrix();
                }

                if (!this.displayedSubTitle.isEmpty()) {
                    GL11.glPushMatrix();
                    GL11.glScalef(2.0F, 2.0F, 2.0F);
                    int subW = font.getStringWidth(this.displayedSubTitle);
                    font.drawStringWithShadow(this.displayedSubTitle, -subW / 2, 5, color);
                    GL11.glPopMatrix();
                }

                GL11.glDisable(GL11.GL_BLEND);
                GL11.glPopMatrix();
            }
        }
    }
}
