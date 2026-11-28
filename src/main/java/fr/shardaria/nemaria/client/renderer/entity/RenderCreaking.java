package fr.shardaria.nemaria.client.renderer.entity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.client.model.ModelCreaking;
import fr.shardaria.nemaria.entities.EntityCreaking;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderCreaking extends RenderLiving {

    private static final ResourceLocation CREAKING_TEXTURE = new ResourceLocation("nemaria:textures/entity/creaking/creaking.png");
    private static final ResourceLocation CREAKING_EYES_TEXTURE = new ResourceLocation("nemaria:textures/entity/creaking/creaking_eyes.png");

    public RenderCreaking() {
        super(new ModelCreaking(), 0.5F);
        this.setRenderPassModel(new ModelCreaking());
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return CREAKING_TEXTURE;
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        if (pass != 0) {
            return -1;
        }
        this.bindTexture(CREAKING_EYES_TEXTURE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
        GL11.glDepthMask(true);
        int c0 = 61680;
        int j = c0 % 65536;
        int k = c0 / 65536;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float) j, (float) k);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        return 1;
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        if (entity instanceof EntityCreaking) {
            GL11.glScalef(1.0F, 1.0F, 1.0F);
        }
    }
}
