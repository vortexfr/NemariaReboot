package fr.shardaria.nemaria.client.renderer.tileentity;

import fr.shardaria.nemaria.tileentities.TileEntityCampfire;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class TileEntityCampfireRenderer extends TileEntitySpecialRenderer {

    private static final double[][] OFFSETS = {
        {0.25D, 0.45D, 0.25D},
        {0.75D, 0.45D, 0.25D},
        {0.75D, 0.45D, 0.75D},
        {0.25D, 0.45D, 0.75D}
    };

    private final EntityItem dummyItem = new EntityItem(null);

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
        TileEntityCampfire camp = (TileEntityCampfire) te;
        for (int i = 0; i < 4; i++) {
            ItemStack stack = camp.items[i];
            if (stack != null) {
                GL11.glPushMatrix();
                GL11.glTranslated(x + OFFSETS[i][0], y + OFFSETS[i][1], z + OFFSETS[i][2]);
                GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glScalef(0.65F, 0.65F, 0.65F);

                this.dummyItem.setEntityItemStack(stack);
                this.dummyItem.hoverStart = 0.0F;
                RenderItem.renderInFrame = true;
                RenderManager.instance.renderEntityWithPosYaw(this.dummyItem, 0.0D, 0.0D, 0.0D, 0.0F, 0.0F);
                RenderItem.renderInFrame = false;
                GL11.glPopMatrix();
            }
        }
    }
}
