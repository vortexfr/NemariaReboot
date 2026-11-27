package fr.shardaria.nemaria.client.renderer.block;

import fr.shardaria.nemaria.blocks.BlockGrindstone;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

public class BlockGrindstoneRenderer extends BlockModelBase {

    public BlockGrindstoneRenderer(int renderId) {
        super(renderId);
    }

    @Override
    protected void renderInventoryModel(Block block, int meta, int modelId, RenderBlocks renderer, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        renderGrindstone(null, 0, 0, 0, block, 0, true);
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
        int meta = world.getBlockMetadata(x, y, z);
        renderGrindstone(world, x, y, z, block, meta, false);
        return true;
    }

    private void renderGrindstone(IBlockAccess world, int x, int y, int z, Block block, int meta, boolean isInventory) {
        if (!(block instanceof BlockGrindstone)) {
            return;
        }
        BlockGrindstone gs = (BlockGrindstone) block;
        IIcon iconSide = gs.getIconSide();
        IIcon iconRound = gs.getIconRound();
        IIcon iconPivot = gs.getIconPivot();
        IIcon iconLeg = Blocks.log2.getIcon(2, 1);
        if (iconSide == null || iconRound == null || iconPivot == null) {
            return;
        }

        boolean rotated = (meta & 1) == 1;

        // 1. Stone wheel: [4, 4, 2] -> [12, 16, 14]
        drawBox(world, x, y, z, block, isInventory, rotated, 4, 4, 2, 12, 16, 14,
                iconRound, 0, 0, 8, 12,   // Y-
                iconRound, 0, 0, 8, 12,   // Y+
                iconRound, 0, 0, 8, 12,   // Z-
                iconRound, 0, 0, 8, 12,   // Z+
                iconSide, 0, 0, 12, 12,   // X-
                iconSide, 0, 0, 12, 12);  // X+

        // 2. Left & right pivots: [2, 6, 5] -> [4, 12, 11] and [12, 6, 5] -> [14, 12, 11]
        drawBox(world, x, y, z, block, isInventory, rotated, 2, 6, 5, 4, 12, 11,
                iconPivot, 0, 0, 2, 6,
                iconPivot, 0, 0, 2, 6,
                iconPivot, 0, 0, 2, 6,
                iconPivot, 0, 0, 2, 6,
                iconPivot, 4, 0, 10, 6,
                iconPivot, 4, 0, 10, 6);
        drawBox(world, x, y, z, block, isInventory, rotated, 12, 6, 5, 14, 12, 11,
                iconPivot, 0, 0, 2, 6,
                iconPivot, 0, 0, 2, 6,
                iconPivot, 0, 0, 2, 6,
                iconPivot, 0, 0, 2, 6,
                iconPivot, 4, 0, 10, 6,
                iconPivot, 4, 0, 10, 6);

        // 3. Left & right wooden legs: [2, 0, 6] -> [4, 6, 10] and [12, 0, 6] -> [14, 6, 10]
        drawBox(world, x, y, z, block, isInventory, rotated, 2, 0, 6, 4, 6, 10,
                iconLeg, 0, 0, 2, 4,
                iconLeg, 0, 0, 2, 4,
                iconLeg, 0, 0, 2, 6,
                iconLeg, 0, 0, 2, 6,
                iconLeg, 0, 0, 4, 6,
                iconLeg, 0, 0, 4, 6);
        drawBox(world, x, y, z, block, isInventory, rotated, 12, 0, 6, 14, 6, 10,
                iconLeg, 0, 0, 2, 4,
                iconLeg, 0, 0, 2, 4,
                iconLeg, 0, 0, 2, 6,
                iconLeg, 0, 0, 2, 6,
                iconLeg, 0, 0, 4, 6,
                iconLeg, 0, 0, 4, 6);
    }

    private void drawBox(IBlockAccess world, int bx, int by, int bz, Block block, boolean isInventory, boolean rotated,
                         double x1, double y1, double z1, double x2, double y2, double z2,
                         IIcon iYN, double uYN1, double vYN1, double uYN2, double vYN2,
                         IIcon iYP, double uYP1, double vYP1, double uYP2, double vYP2,
                         IIcon iZN, double uZN1, double vZN1, double uZN2, double vZN2,
                         IIcon iZP, double uZP1, double vZP1, double uZP2, double vZP2,
                         IIcon iXN, double uXN1, double vXN1, double uXN2, double vXN2,
                         IIcon iXP, double uXP1, double vXP1, double uXP2, double vXP2) {
        double minX = (rotated ? z1 : x1) / 16.0D;
        double maxX = (rotated ? z2 : x2) / 16.0D;
        double minY = y1 / 16.0D;
        double maxY = y2 / 16.0D;
        double minZ = (rotated ? x1 : z1) / 16.0D;
        double maxZ = (rotated ? x2 : z2) / 16.0D;

        if (!isInventory) {
            minX += bx; maxX += bx;
            minY += by; maxY += by;
            minZ += bz; maxZ += bz;
        }

        Tessellator t = Tessellator.instance;
        int brightness = isInventory ? 15728880 : block.getMixedBrightnessForBlock(world, bx, by, bz);

        // Y-
        t.setBrightness(brightness);
        if (isInventory) t.setNormal(0.0F, -1.0F, 0.0F);
        t.setColorOpaque_F(0.5F, 0.5F, 0.5F);
        addFaceYN(t, minX, minY, minZ, maxX, maxZ, iYN, uYN1, vYN1, uYN2, vYN2);

        // Y+
        t.setBrightness(brightness);
        if (isInventory) t.setNormal(0.0F, 1.0F, 0.0F);
        t.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        addFaceYP(t, minX, maxY, minZ, maxX, maxZ, iYP, uYP1, vYP1, uYP2, vYP2);

        if (rotated) {
            // ZN <-> XN, ZP <-> XP
            t.setBrightness(brightness);
            if (isInventory) t.setNormal(0.0F, 0.0F, -1.0F);
            t.setColorOpaque_F(0.8F, 0.8F, 0.8F);
            addFaceZN(t, minX, minY, minZ, maxX, maxY, iXN, uXN1, vXN1, uXN2, vXN2);

            t.setBrightness(brightness);
            if (isInventory) t.setNormal(0.0F, 0.0F, 1.0F);
            t.setColorOpaque_F(0.8F, 0.8F, 0.8F);
            addFaceZP(t, minX, minY, maxZ, maxX, maxY, iXP, uXP1, vXP1, uXP2, vXP2);

            t.setBrightness(brightness);
            if (isInventory) t.setNormal(-1.0F, 0.0F, 0.0F);
            t.setColorOpaque_F(0.6F, 0.6F, 0.6F);
            addFaceXN(t, minX, minY, minZ, maxY, maxZ, iZN, uZN1, vZN1, uZN2, vZN2);

            t.setBrightness(brightness);
            if (isInventory) t.setNormal(1.0F, 0.0F, 0.0F);
            t.setColorOpaque_F(0.6F, 0.6F, 0.6F);
            addFaceXP(t, maxX, minY, minZ, maxY, maxZ, iZP, uZP1, vZP1, uZP2, vZP2);
        } else {
            t.setBrightness(brightness);
            if (isInventory) t.setNormal(0.0F, 0.0F, -1.0F);
            t.setColorOpaque_F(0.8F, 0.8F, 0.8F);
            addFaceZN(t, minX, minY, minZ, maxX, maxY, iZN, uZN1, vZN1, uZN2, vZN2);

            t.setBrightness(brightness);
            if (isInventory) t.setNormal(0.0F, 0.0F, 1.0F);
            t.setColorOpaque_F(0.8F, 0.8F, 0.8F);
            addFaceZP(t, minX, minY, maxZ, maxX, maxY, iZP, uZP1, vZP1, uZP2, vZP2);

            t.setBrightness(brightness);
            if (isInventory) t.setNormal(-1.0F, 0.0F, 0.0F);
            t.setColorOpaque_F(0.6F, 0.6F, 0.6F);
            addFaceXN(t, minX, minY, minZ, maxY, maxZ, iXN, uXN1, vXN1, uXN2, vXN2);

            t.setBrightness(brightness);
            if (isInventory) t.setNormal(1.0F, 0.0F, 0.0F);
            t.setColorOpaque_F(0.6F, 0.6F, 0.6F);
            addFaceXP(t, maxX, minY, minZ, maxY, maxZ, iXP, uXP1, vXP1, uXP2, vXP2);
        }
    }

    private void addFaceYN(Tessellator t, double minX, double y, double minZ, double maxX, double maxZ, IIcon icon, double u1, double v1, double u2, double v2) {
        double iu1 = icon.getInterpolatedU(u1), iu2 = icon.getInterpolatedU(u2);
        double iv1 = icon.getInterpolatedV(v1), iv2 = icon.getInterpolatedV(v2);
        t.addVertexWithUV(minX, y, maxZ, iu1, iv2);
        t.addVertexWithUV(minX, y, minZ, iu1, iv1);
        t.addVertexWithUV(maxX, y, minZ, iu2, iv1);
        t.addVertexWithUV(maxX, y, maxZ, iu2, iv2);
    }

    private void addFaceYP(Tessellator t, double minX, double y, double minZ, double maxX, double maxZ, IIcon icon, double u1, double v1, double u2, double v2) {
        double iu1 = icon.getInterpolatedU(u1), iu2 = icon.getInterpolatedU(u2);
        double iv1 = icon.getInterpolatedV(v1), iv2 = icon.getInterpolatedV(v2);
        t.addVertexWithUV(maxX, y, maxZ, iu2, iv2);
        t.addVertexWithUV(maxX, y, minZ, iu2, iv1);
        t.addVertexWithUV(minX, y, minZ, iu1, iv1);
        t.addVertexWithUV(minX, y, maxZ, iu1, iv2);
    }

    private void addFaceZN(Tessellator t, double minX, double minY, double z, double maxX, double maxY, IIcon icon, double u1, double v1, double u2, double v2) {
        double iu1 = icon.getInterpolatedU(u1), iu2 = icon.getInterpolatedU(u2);
        double iv1 = icon.getInterpolatedV(v1), iv2 = icon.getInterpolatedV(v2);
        t.addVertexWithUV(maxX, maxY, z, iu1, iv1);
        t.addVertexWithUV(maxX, minY, z, iu1, iv2);
        t.addVertexWithUV(minX, minY, z, iu2, iv2);
        t.addVertexWithUV(minX, maxY, z, iu2, iv1);
    }

    private void addFaceZP(Tessellator t, double minX, double minY, double z, double maxX, double maxY, IIcon icon, double u1, double v1, double u2, double v2) {
        double iu1 = icon.getInterpolatedU(u1), iu2 = icon.getInterpolatedU(u2);
        double iv1 = icon.getInterpolatedV(v1), iv2 = icon.getInterpolatedV(v2);
        t.addVertexWithUV(minX, maxY, z, iu1, iv1);
        t.addVertexWithUV(minX, minY, z, iu1, iv2);
        t.addVertexWithUV(maxX, minY, z, iu2, iv2);
        t.addVertexWithUV(maxX, maxY, z, iu2, iv1);
    }

    private void addFaceXN(Tessellator t, double x, double minY, double minZ, double maxY, double maxZ, IIcon icon, double u1, double v1, double u2, double v2) {
        double iu1 = icon.getInterpolatedU(u1), iu2 = icon.getInterpolatedU(u2);
        double iv1 = icon.getInterpolatedV(v1), iv2 = icon.getInterpolatedV(v2);
        t.addVertexWithUV(x, maxY, minZ, iu1, iv1);
        t.addVertexWithUV(x, minY, minZ, iu1, iv2);
        t.addVertexWithUV(x, minY, maxZ, iu2, iv2);
        t.addVertexWithUV(x, maxY, maxZ, iu2, iv1);
    }

    private void addFaceXP(Tessellator t, double x, double minY, double minZ, double maxY, double maxZ, IIcon icon, double u1, double v1, double u2, double v2) {
        double iu1 = icon.getInterpolatedU(u1), iu2 = icon.getInterpolatedU(u2);
        double iv1 = icon.getInterpolatedV(v1), iv2 = icon.getInterpolatedV(v2);
        t.addVertexWithUV(x, maxY, maxZ, iu1, iv1);
        t.addVertexWithUV(x, minY, maxZ, iu1, iv2);
        t.addVertexWithUV(x, minY, minZ, iu2, iv2);
        t.addVertexWithUV(x, maxY, minZ, iu2, iv1);
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }
}
