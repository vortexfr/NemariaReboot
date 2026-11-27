package fr.shardaria.nemaria.client.renderer.entity;

import fr.shardaria.nemaria.client.model.ModelGuardian;
import fr.shardaria.nemaria.entities.EntityGuardian;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.entities.EntityGuardian;

public class RenderGuardian extends RenderLiving {

    private static final ResourceLocation GUARDIAN_TEX = new ResourceLocation(
        Nemaria.MODID,
        "textures/entity/guardian.png");
    private static final ResourceLocation ELDER_TEX = new ResourceLocation(
        Nemaria.MODID,
        "textures/entity/guardian_elder.png");
    private static final ResourceLocation BEAM_TEX = new ResourceLocation(
        Nemaria.MODID,
        "textures/entity/guardian_beam.png");

    public RenderGuardian() {
        super(new ModelGuardian(), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return entity instanceof EntityGuardian && ((EntityGuardian) entity).isElder() ? ELDER_TEX : GUARDIAN_TEX;
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        if (entity instanceof EntityGuardian && ((EntityGuardian) entity).isElder()) {
            GL11.glScalef(2.35F, 2.35F, 2.35F);
        }
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float entityYaw, float partialTicks) {
        super.doRender(entity, x, y, z, entityYaw, partialTicks);
        if (entity instanceof EntityGuardian) {
            renderBeam((EntityGuardian) entity, x, y, z, partialTicks);
        }
    }

    private void renderBeam(EntityGuardian guardian, double x, double y, double z, float partialTicks) {
        EntityLivingBase target = guardian.getTargetedEntity();
        if (target == null) {
            return;
        }
        float scale = guardian.getAttackAnimationScale(partialTicks);
        Tessellator tess = Tessellator.instance;
        this.bindTexture(BEAM_TEX);

        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);

        double gx = guardian.prevPosX + (guardian.posX - guardian.prevPosX) * partialTicks;
        double gy = guardian.prevPosY + (guardian.posY - guardian.prevPosY) * partialTicks + guardian.height * 0.5F;
        double gz = guardian.prevPosZ + (guardian.posZ - guardian.prevPosZ) * partialTicks;

        double tx = target.prevPosX + (target.posX - target.prevPosX) * partialTicks;
        double ty = target.prevPosY + (target.posY - target.prevPosY) * partialTicks + target.height * 0.5F;
        double tz = target.prevPosZ + (target.posZ - target.prevPosZ) * partialTicks;

        double dx = tx - gx;
        double dy = ty - gy;
        double dz = tz - gz;

        GL11.glTranslated(x, y + guardian.height * 0.5F, z);

        float r = 1.0F;
        float g = 0.25F + scale * 0.65F;
        float b = 0.25F + (1.0F - scale) * 0.5F;

        tess.startDrawing(GL11.GL_QUADS);
        tess.setColorRGBA_F(r, g, b, 0.9F);
        double w = 0.12D;
        tess.addVertexWithUV(-w, 0.0D, -w, 0.0D, 0.0D);
        tess.addVertexWithUV(w, 0.0D, w, 1.0D, 0.0D);
        tess.addVertexWithUV(dx + w, dy, dz + w, 1.0D, 4.0D);
        tess.addVertexWithUV(dx - w, dy, dz - w, 0.0D, 4.0D);

        tess.addVertexWithUV(-w, -w, 0.0D, 0.0D, 0.0D);
        tess.addVertexWithUV(w, w, 0.0D, 1.0D, 0.0D);
        tess.addVertexWithUV(dx + w, dy + w, dz, 1.0D, 4.0D);
        tess.addVertexWithUV(dx - w, dy - w, dz, 0.0D, 4.0D);
        tess.draw();

        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }
}
