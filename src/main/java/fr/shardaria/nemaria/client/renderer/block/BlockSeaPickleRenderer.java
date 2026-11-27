package fr.shardaria.nemaria.client.renderer.block;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

public class BlockSeaPickleRenderer implements ISimpleBlockRenderingHandler {

    private final int renderId;

    public BlockSeaPickleRenderer(int renderId) {
        this.renderId = renderId;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
        int count = (world.getBlockMetadata(x, y, z) & 3) + 1;
        switch (count) {
            case 1:
                renderPickle(renderer, block, x, y, z, 0.375F, 0.375F, 0.625F, 0.375F, 0.625F);
                break;
            case 2:
                renderPickle(renderer, block, x, y, z, 0.1875F, 0.1875F, 0.4375F, 0.4375F, 0.4375F);
                renderPickle(renderer, block, x, y, z, 0.5625F, 0.5625F, 0.375F, 0.8125F, 0.8125F);
                break;
            case 3:
                renderPickle(renderer, block, x, y, z, 0.125F, 0.125F, 0.375F, 0.375F, 0.375F);
                renderPickle(renderer, block, x, y, z, 0.5625F, 0.25F, 0.4375F, 0.8125F, 0.5F);
                renderPickle(renderer, block, x, y, z, 0.3125F, 0.5625F, 0.3125F, 0.5625F, 0.8125F);
                break;
            default:
                renderPickle(renderer, block, x, y, z, 0.125F, 0.125F, 0.4375F, 0.375F, 0.375F);
                renderPickle(renderer, block, x, y, z, 0.625F, 0.125F, 0.3125F, 0.875F, 0.375F);
                renderPickle(renderer, block, x, y, z, 0.125F, 0.625F, 0.375F, 0.375F, 0.875F);
                renderPickle(renderer, block, x, y, z, 0.625F, 0.625F, 0.4375F, 0.875F, 0.875F);
                break;
        }
        return true;
    }

    private void renderPickle(RenderBlocks renderer, Block block, int x, int y, int z, float minX, float minZ, float maxY, float maxX, float maxZ) {
        renderer.setRenderBounds(minX, 0.0F, minZ, maxX, maxY, maxZ);
        renderer.renderStandardBlock(block, x, y, z);
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return false;
    }

    @Override
    public int getRenderId() {
        return this.renderId;
    }
}
