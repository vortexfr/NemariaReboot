package fr.shardaria.nemaria.client.renderer.tileentity;

import fr.shardaria.nemaria.tileentities.TileEntityBell;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TileEntityBellRenderer extends TileEntitySpecialRenderer {

    private static final ResourceLocation BELL_TEX = new ResourceLocation("nemaria:textures/entity/bell/bell_body.png");
    private static final ResourceLocation FRAME_TEX = new ResourceLocation("minecraft:textures/blocks/planks_oak.png");
    private static final ResourceLocation POST_TEX = new ResourceLocation("minecraft:textures/blocks/cobblestone.png");

    private static final class BellModel extends ModelBase {
        final ModelRenderer bellBody;
        final ModelRenderer bellRim;
        final ModelRenderer crossbar;
        final ModelRenderer postLeft;
        final ModelRenderer postRight;

        BellModel() {
            this.textureWidth = 32;
            this.textureHeight = 32;

            this.bellBody = new ModelRenderer(this, 0, 0);
            this.bellBody.addBox(-3.0F, 0.0F, -3.0F, 6, 7, 6);
            this.bellBody.setRotationPoint(0.0F, 3.0F, 0.0F);

            this.bellRim = new ModelRenderer(this, 0, 13);
            this.bellRim.addBox(-4.0F, 7.0F, -4.0F, 8, 2, 8);
            this.bellBody.addChild(this.bellRim);

            this.crossbar = new ModelRenderer(this, 0, 0);
            this.crossbar.setTextureSize(16, 16);
            this.crossbar.addBox(-6.0F, 1.5F, -1.0F, 12, 2, 2);

            this.postLeft = new ModelRenderer(this, 0, 0);
            this.postLeft.setTextureSize(16, 16);
            this.postLeft.addBox(-8.0F, 0.0F, -2.0F, 2, 16, 4);

            this.postRight = new ModelRenderer(this, 0, 0);
            this.postRight.setTextureSize(16, 16);
            this.postRight.addBox(6.0F, 0.0F, -2.0F, 2, 16, 4);
        }
    }

    private final BellModel model = new BellModel();

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
        TileEntityBell bell = (TileEntityBell) te;
        int meta = te.getBlockMetadata() & 3;

        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y + 1.0D, z + 0.5D);
        GL11.glScalef(1.0F, -1.0F, -1.0F);
        GL11.glRotatef(meta * 90.0F, 0.0F, 1.0F, 0.0F);

        float swing = 0.0F;
        if (bell.isRinging) {
            float t = bell.ringingTicks + partialTicks;
            swing = MathHelper.sin(t * 0.45F) / (1.0F + t * 0.12F) * 0.45F;
        }
        this.model.bellBody.rotateAngleX = swing;

        this.bindTexture(POST_TEX);
        this.model.postLeft.render(0.0625F);
        this.model.postRight.render(0.0625F);

        this.bindTexture(FRAME_TEX);
        this.model.crossbar.render(0.0625F);

        this.bindTexture(BELL_TEX);
        this.model.bellBody.render(0.0625F);

        GL11.glPopMatrix();
    }
}
