package fr.shardaria.nemaria.client.renderer.item;

import fr.shardaria.nemaria.tileentities.TileEntityBell;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class ItemBellRenderer implements IItemRenderer {

    private final TileEntityBell dummyBell = new TileEntityBell();

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return true;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return true;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        GL11.glPushMatrix();
        if (type == ItemRenderType.ENTITY) {
            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        }
        TileEntityRendererDispatcher.instance.renderTileEntityAt(dummyBell, 0.0D, 0.0D, 0.0D, 0.0F);
        GL11.glPopMatrix();
    }
}
