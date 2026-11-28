package fr.shardaria.nemaria.client.renderer;

import fr.shardaria.nemaria.world.WorldBorderData;
import fr.shardaria.nemaria.world.WorldBorderManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderWorldLastEvent;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.world.WorldBorderData;
import fr.shardaria.nemaria.world.WorldBorderManager;

public class RenderWorldBorder {

    private static final ResourceLocation FORCEFIELD = new ResourceLocation(
        Nemaria.MODID,
        "textures/misc/forcefield.png");

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (!WorldBorderManager.enableWorldBorder) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityClientPlayerMP player = mc.thePlayer;
        if (player == null || player.worldObj.provider.dimensionId != 0) {
            return;
        }

        WorldBorderData border = WorldBorderManager.getClientBorder();
        long now = System.currentTimeMillis();
        double currentSize = border.getCurrentSize(now);
        if (currentSize <= 0.0D || currentSize >= 59999968.0D) {
            return;
        }
        double renderDist = mc.gameSettings.renderDistanceChunks * 16.0D;
        double distFromEdge = border.getDistanceFromBorder(player.posX, player.posZ, now);
        if (distFromEdge > renderDist) {
            return;
        }

        double minX = border.minX(now);
        double maxX = border.maxX(now);
        double minZ = border.minZ(now);
        double maxZ = border.maxZ(now);

        double px = player.lastTickPosX + (player.posX - player.lastTickPosX) * event.partialTicks;
        double py = player.lastTickPosY + (player.posY - player.lastTickPosY) * event.partialTicks;
        double pz = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * event.partialTicks;

        float alpha = (float) Math.max(0.0D, Math.min(1.0D, 1.0D - distFromEdge / renderDist)) * 0.65F;
        if (alpha <= 0.01F) {
            return;
        }

        boolean shrinking = border.endSize < border.startSize && now < border.endTime;
        boolean growing = border.endSize > border.startSize && now < border.endTime;
        float r = shrinking ? 1.0F : (growing ? 0.25F : 0.12F);
        float g = shrinking ? 0.18F : (growing ? 1.0F : 0.65F);
        float b = shrinking ? 0.18F : (growing ? 0.43F : 1.0F);

        float scroll = (float) (Minecraft.getSystemTime() % 3000L) / 3000.0F;

        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDepthMask(false);
        mc.getTextureManager()
            .bindTexture(FORCEFIELD);
        GL11.glColor4f(r, g, b, alpha);

        Tessellator tess = Tessellator.instance;
        tess.setTranslation(-px, -py, -pz);
        tess.startDrawingQuads();

        double y0 = 0.0D;
        double y1 = 256.0D;

        if (px > maxX - renderDist) {
            double zStart = Math.max(pz - renderDist, minZ);
            double zEnd = Math.min(pz + renderDist, maxZ);
            if (zStart < zEnd) {
                addWall(tess, maxX, y0, zStart, maxX, y1, zEnd, scroll);
            }
        }
        if (px < minX + renderDist) {
            double zStart = Math.max(pz - renderDist, minZ);
            double zEnd = Math.min(pz + renderDist, maxZ);
            if (zStart < zEnd) {
                addWall(tess, minX, y0, zStart, minX, y1, zEnd, scroll);
            }
        }
        if (pz > maxZ - renderDist) {
            double xStart = Math.max(px - renderDist, minX);
            double xEnd = Math.min(px + renderDist, maxX);
            if (xStart < xEnd) {
                addWall(tess, xStart, y0, maxZ, xEnd, y1, maxZ, scroll);
            }
        }
        if (pz < minZ + renderDist) {
            double xStart = Math.max(px - renderDist, minX);
            double xEnd = Math.min(px + renderDist, maxX);
            if (xStart < xEnd) {
                addWall(tess, xStart, y0, minZ, xEnd, y1, minZ, scroll);
            }
        }

        tess.draw();
        tess.setTranslation(0.0D, 0.0D, 0.0D);

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix();
    }

    private static void addWall(Tessellator tess, double x0, double y0, double z0, double x1, double y1, double z1,
        float scroll) {
        float uSpan = (float) Math.max(Math.abs(x1 - x0), Math.abs(z1 - z0)) * 0.5F;
        float vSpan = (float) (y1 - y0) * 0.5F;
        tess.addVertexWithUV(x0, y1, z0, scroll, scroll);
        tess.addVertexWithUV(x1, y1, z1, scroll + uSpan, scroll);
        tess.addVertexWithUV(x1, y0, z1, scroll + uSpan, scroll + vSpan);
        tess.addVertexWithUV(x0, y0, z0, scroll, scroll + vSpan);
    }
}
