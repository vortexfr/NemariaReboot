package fr.shardaria.nemaria.client.renderer.tileentity;

import fr.shardaria.nemaria.tileentities.TileEntityLectern;
import net.minecraft.client.model.ModelBook;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TileEntityLecternRenderer extends TileEntitySpecialRenderer {

    private static final ResourceLocation BOOK_TEXTURE = new ResourceLocation("textures/entity/enchanting_table_book.png");
    private final ModelBook modelBook = new ModelBook();

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
        if (!(te instanceof TileEntityLectern)) {
            return;
        }
        TileEntityLectern lectern = (TileEntityLectern) te;
        if (lectern.getBook() == null) {
            return;
        }

        int meta = (te.getWorldObj() != null) ? (te.getBlockMetadata() & 3) : 0;
        float yaw;
        switch (meta) {
            case 0: yaw = 180.0F; break;
            case 1: yaw = 90.0F; break;
            case 3: yaw = -90.0F; break;
            default: yaw = 0.0F; break;
        }

        GL11.glPushMatrix();
        GL11.glTranslatef((float) x + 0.5F, (float) y + 1.0625F, (float) z + 0.5F);
        GL11.glRotatef(yaw, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(67.5F, 0.0F, 0.0F, 1.0F);
        GL11.glTranslatef(0.0F, -0.125F, 0.0F);
        this.bindTexture(BOOK_TEXTURE);
        GL11.glEnable(GL11.GL_CULL_FACE);
        this.modelBook.render(null, 0.0F, 0.1F, 0.9F, 1.2F, 0.0F, 0.0625F);
        GL11.glPopMatrix();
    }
}
