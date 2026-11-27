package fr.shardaria.nemaria.client.renderer.block;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

public class BlockCampfireRenderer extends BlockModelBase {

    public BlockCampfireRenderer(int renderId) {
        super(renderId);
    }

    @Override
    protected void renderStandardInventoryCube(Block block, int meta, int modelID, RenderBlocks renderer, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        super.renderStandardInventoryCube(block, meta, modelID, renderer, 0.0D, 0.0D, 0.0625D, 1.0D, 0.25D, 0.3125D);
        super.renderStandardInventoryCube(block, meta, modelID, renderer, 0.0D, 0.0D, 0.6875D, 1.0D, 0.25D, 0.9375D);
        super.renderStandardInventoryCube(block, meta, modelID, renderer, 0.0625D, 0.1875D, 0.0D, 0.3125D, 0.4375D, 1.0D);
        super.renderStandardInventoryCube(block, meta, modelID, renderer, 0.6875D, 0.1875D, 0.0D, 0.9375D, 0.4375D, 1.0D);
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
        renderer.setRenderBounds(0.0F, 0.0F, 0.0625F, 1.0F, 0.25F, 0.3125F);
        renderer.renderStandardBlock(block, x, y, z);
        renderer.setRenderBounds(0.0F, 0.0F, 0.6875F, 1.0F, 0.25F, 0.9375F);
        renderer.renderStandardBlock(block, x, y, z);
        renderer.setRenderBounds(0.0625F, 0.1875F, 0.0F, 0.3125F, 0.4375F, 1.0F);
        renderer.renderStandardBlock(block, x, y, z);
        renderer.setRenderBounds(0.6875F, 0.1875F, 0.0F, 0.9375F, 0.4375F, 1.0F);
        renderer.renderStandardBlock(block, x, y, z);
        renderer.setRenderBounds(0.1875F, 0.0F, 0.1875F, 0.8125F, 0.125F, 0.8125F);
        renderer.renderStandardBlock(block, x, y, z);

        renderer.setOverrideBlockTexture(block.getIcon(1, 0));
        renderer.drawCrossedSquares(block.getIcon(1, 0), x, y + 0.125D, z, 0.9F);
        renderer.clearOverrideBlockTexture();
        return true;
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }
}
