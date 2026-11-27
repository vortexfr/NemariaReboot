package fr.shardaria.nemaria.client.renderer.entity;

import fr.shardaria.nemaria.client.model.ModelFish;
import fr.shardaria.nemaria.entities.EntityTropicalFish;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderFish extends RenderLiving {

    private static final ResourceLocation TEX_COD = new ResourceLocation("nemaria:textures/entity/fish/cod.png");
    private static final ResourceLocation TEX_SALMON = new ResourceLocation("nemaria:textures/entity/fish/salmon.png");
    private static final ResourceLocation TEX_PUFFER = new ResourceLocation("nemaria:textures/entity/fish/pufferfish.png");
    private static final ResourceLocation TEX_TROPICAL_A = new ResourceLocation("nemaria:textures/entity/fish/tropical_a.png");
    private static final ResourceLocation TEX_TROPICAL_B = new ResourceLocation("nemaria:textures/entity/fish/tropical_b.png");

    private final ModelFish.Kind kind;

    public RenderFish(ModelFish.Kind kind) {
        super(new ModelFish(kind), 0.2F);
        this.kind = kind;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        switch (this.kind) {
            case SALMON:
                return TEX_SALMON;
            case PUFFERFISH:
                return TEX_PUFFER;
            case TROPICAL:
                return (entity instanceof EntityTropicalFish && ((EntityTropicalFish) entity).getFishShape() == 1) ? TEX_TROPICAL_B : TEX_TROPICAL_A;
            case COD:
            default:
                return TEX_COD;
        }
    }

    @Override
    protected void rotateCorpse(EntityLivingBase entity, float ageInTicks, float yaw, float partialTicks) {
        super.rotateCorpse(entity, ageInTicks, yaw, partialTicks);
        float flop = 4.3F * MathHelper.sin(0.6F * ageInTicks);
        GL11.glRotatef(flop, 0.0F, 1.0F, 0.0F);
        if (!entity.isInWater()) {
            GL11.glTranslatef(0.1F, 0.1F, -0.1F);
            GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
        }
    }
}
