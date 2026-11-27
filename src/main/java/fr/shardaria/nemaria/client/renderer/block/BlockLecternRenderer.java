package fr.shardaria.nemaria.client.renderer.block;

import fr.shardaria.nemaria.blocks.BlockLectern;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

public class BlockLecternRenderer extends BlockModelBase {

    public BlockLecternRenderer(int renderId) {
        super(renderId);
    }

    @Override
    protected void renderInventoryModel(Block block, int meta, int modelId, RenderBlocks renderer, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        renderLectern(null, 0, 0, 0, block, 2, true);
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
        int meta = world.getBlockMetadata(x, y, z) & 3;
        renderLectern(world, x, y, z, block, meta, false);
        return true;
    }

    private void renderLectern(IBlockAccess world, int bx, int by, int bz, Block block, int meta, boolean isInventory) {
        if (!(block instanceof BlockLectern)) {
            return;
        }
        BlockLectern lectern = (BlockLectern) block;
        IIcon iconTop = lectern.getIconTop();
        IIcon iconBase = lectern.getIconBase();
        IIcon iconFront = lectern.getIconFront();
        IIcon iconSides = lectern.getIconSides();
        if (iconTop == null || iconBase == null || iconFront == null || iconSides == null) {
            return;
        }

        Tessellator t = Tessellator.instance;
        int brightness = isInventory ? 15728880 : block.getMixedBrightnessForBlock(world, bx, by, bz);

        // Facing angle in Y: meta 0 -> South (+Z, 180), 1 -> West (-X, 90), 2 -> North (-Z, 0), 3 -> East (+X, 270)
        // We build the model facing North (-Z is front of player looking at it, or +Z)
        double yawRad;
        switch (meta & 3) {
            case 0: yawRad = Math.PI; break;           // facing North/South
            case 1: yawRad = Math.PI * 0.5D; break;    // facing West
            case 3: yawRad = -Math.PI * 0.5D; break;   // facing East
            default: yawRad = 0.0D; break;             // meta 2
        }

        // 1. Base: [0, 0, 0] -> [16, 2, 16]
        drawRotatedBox(t, bx, by, bz, isInventory, brightness, yawRad, 0.0D,
                0, 0, 0, 16, 2, 16,
                iconBase, iconBase, iconSides, iconSides, iconSides, iconSides);

        // 2. Post: [4, 2, 4] -> [12, 14, 12]
        drawRotatedBox(t, bx, by, bz, isInventory, brightness, yawRad, 0.0D,
                4, 2, 4, 12, 14, 12,
                iconBase, iconBase, iconFront, iconSides, iconSides, iconSides);

        // 3. Support collar under top: [0, 10, 0] -> [16, 13, 16] (or angled lectern top)
        // Vanilla 1.14 lectern top: [0, 12, 1] -> [16, 16, 15] rotated -22.5 deg around X at pivot (8, 13.5, 8)
        double tiltRad = Math.toRadians(-22.5D);
        drawRotatedBox(t, bx, by, bz, isInventory, brightness, yawRad, tiltRad,
                0, 12, 1, 16, 16, 15,
                iconBase, iconTop, iconSides, iconSides, iconSides, iconSides);
    }

    private void drawRotatedBox(Tessellator t, int bx, int by, int bz, boolean isInventory, int brightness,
                                double yawRad, double tiltRad,
                                double x1, double y1, double z1, double x2, double y2, double z2,
                                IIcon iYN, IIcon iYP, IIcon iZN, IIcon iZP, IIcon iXN, IIcon iXP) {
        double minX = x1 / 16.0D, maxX = x2 / 16.0D;
        double minY = y1 / 16.0D, maxY = y2 / 16.0D;
        double minZ = z1 / 16.0D, maxZ = z2 / 16.0D;

        // 6 faces in local space (0..1)
        emitQuad(t, bx, by, bz, isInventory, brightness, yawRad, tiltRad, 0.5F, iYN,
                minX, minY, maxZ, 0, 16,
                minX, minY, minZ, 0, 0,
                maxX, minY, minZ, 16, 0,
                maxX, minY, maxZ, 16, 16);

        emitQuad(t, bx, by, bz, isInventory, brightness, yawRad, tiltRad, 1.0F, iYP,
                maxX, maxY, maxZ, 16, 16,
                maxX, maxY, minZ, 16, 0,
                minX, maxY, minZ, 0, 0,
                minX, maxY, maxZ, 0, 16);

        emitQuad(t, bx, by, bz, isInventory, brightness, yawRad, tiltRad, 0.8F, iZN,
                maxX, maxY, minZ, 0, 0,
                maxX, minY, minZ, 0, 16,
                minX, minY, minZ, 16, 16,
                minX, maxY, minZ, 16, 0);

        emitQuad(t, bx, by, bz, isInventory, brightness, yawRad, tiltRad, 0.8F, iZP,
                minX, maxY, maxZ, 0, 0,
                minX, minY, maxZ, 0, 16,
                maxX, minY, maxZ, 16, 16,
                maxX, maxY, maxZ, 16, 0);

        emitQuad(t, bx, by, bz, isInventory, brightness, yawRad, tiltRad, 0.6F, iXN,
                minX, maxY, minZ, 0, 0,
                minX, minY, minZ, 0, 16,
                minX, minY, maxZ, 16, 16,
                minX, maxY, maxZ, 16, 0);

        emitQuad(t, bx, by, bz, isInventory, brightness, yawRad, tiltRad, 0.6F, iXP,
                maxX, maxY, maxZ, 0, 0,
                maxX, minY, maxZ, 0, 16,
                maxX, minY, minZ, 16, 16,
                maxX, maxY, minZ, 16, 0);
    }

    private void emitQuad(Tessellator t, int bx, int by, int bz, boolean isInventory, int brightness,
                          double yawRad, double tiltRad, float shade, IIcon icon,
                          double x1, double y1, double z1, double u1, double v1,
                          double x2, double y2, double z2, double u2, double v2,
                          double x3, double y3, double z3, double u3, double v3,
                          double x4, double y4, double z4, double u4, double v4) {
        t.setBrightness(brightness);
        t.setColorOpaque_F(shade, shade, shade);
        if (isInventory) {
            t.setNormal(0.0F, 1.0F, 0.0F);
        }
        addVertex(t, bx, by, bz, isInventory, yawRad, tiltRad, x1, y1, z1, icon.getInterpolatedU(u1), icon.getInterpolatedV(v1));
        addVertex(t, bx, by, bz, isInventory, yawRad, tiltRad, x2, y2, z2, icon.getInterpolatedU(u2), icon.getInterpolatedV(v2));
        addVertex(t, bx, by, bz, isInventory, yawRad, tiltRad, x3, y3, z3, icon.getInterpolatedU(u3), icon.getInterpolatedV(v3));
        addVertex(t, bx, by, bz, isInventory, yawRad, tiltRad, x4, y4, z4, icon.getInterpolatedU(u4), icon.getInterpolatedV(v4));
    }

    private void addVertex(Tessellator t, int bx, int by, int bz, boolean isInventory,
                           double yawRad, double tiltRad,
                           double x, double y, double z, double u, double v) {
        // 1. Apply X-tilt around pivot (0.5, 13.5/16, 0.5)
        if (tiltRad != 0.0D) {
            double py = 13.5D / 16.0D;
            double pz = 0.5D;
            double dy = y - py;
            double dz = z - pz;
            double cosT = Math.cos(tiltRad);
            double sinT = Math.sin(tiltRad);
            y = py + dy * cosT - dz * sinT;
            z = pz + dy * sinT + dz * cosT;
        }
        // 2. Apply Y-rotation around center (0.5, y, 0.5)
        if (yawRad != 0.0D) {
            double dx = x - 0.5D;
            double dz = z - 0.5D;
            double cosY = Math.cos(yawRad);
            double sinY = Math.sin(yawRad);
            x = 0.5D + dx * cosY - dz * sinY;
            z = 0.5D + dx * sinY + dz * cosY;
        }
        if (!isInventory) {
            x += bx;
            y += by;
            z += bz;
        }
        t.addVertexWithUV(x, y, z, u, v);
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }
}
