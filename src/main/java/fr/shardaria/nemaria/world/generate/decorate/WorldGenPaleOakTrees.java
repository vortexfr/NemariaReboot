package fr.shardaria.nemaria.world.generate.decorate;

import fr.shardaria.nemaria.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

import java.util.Random;

/**
 * Generates Pale Oak Trees (2x2 thick trunks, wide canopy, hanging pale moss,
 * and occasional embedded Creaking Hearts).
 */
public class WorldGenPaleOakTrees extends WorldGenAbstractTree {

    public WorldGenPaleOakTrees(boolean doBlockNotify) {
        super(doBlockNotify);
    }

    @Override
    public boolean generate(World world, Random rand, int x, int y, int z) {
        if (y < 2 || y > 220) {
            return false;
        }
        Block ground = world.getBlock(x, y - 1, z);
        if (ground != Blocks.grass && ground != Blocks.dirt && (!ModBlocks.PALE_MOSS_BLOCK.isEnabled() || ground != ModBlocks.PALE_MOSS_BLOCK.get())) {
            return false;
        }

        int height = 6 + rand.nextInt(4);
        Block log = ModBlocks.PALE_OAK_LOG.isEnabled() ? ModBlocks.PALE_OAK_LOG.get() : Blocks.log2;
        Block leaves = ModBlocks.PALE_OAK_LEAVES.isEnabled() ? ModBlocks.PALE_OAK_LEAVES.get() : Blocks.leaves2;
        int leavesMeta = ModBlocks.PALE_OAK_LEAVES.isEnabled() ? 0 : 1;

        // 2x2 trunk
        int heartY = y + 2 + rand.nextInt(Math.max(1, height - 3));
        boolean placeHeart = ModBlocks.CREAKING_HEART.isEnabled() && rand.nextInt(4) == 0;
        int heartCorner = rand.nextInt(4);

        for (int dy = 0; dy < height; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    int cornerIdx = (dx << 1) | dz;
                    if (placeHeart && (y + dy) == heartY && cornerIdx == heartCorner) {
                        this.setBlockAndNotifyAdequately(world, x + dx, y + dy, z + dz, ModBlocks.CREAKING_HEART.get(), 0);
                    } else {
                        placeLog(world, x + dx, y + dy, z + dz, log);
                    }
                }
            }
        }

        // Dense wide canopy
        int canopyBase = y + height - 2;
        for (int dy = 0; dy <= 3; dy++) {
            int radius = (dy == 0 || dy == 3) ? 2 : 3;
            for (int dx = -radius; dx <= radius + 1; dx++) {
                for (int dz = -radius; dz <= radius + 1; dz++) {
                    if (dx * dx + dz * dz <= (radius + 1) * (radius + 1) + 1) {
                        if (Math.abs(dx) == radius && Math.abs(dz) == radius && rand.nextBoolean()) {
                            continue;
                        }
                        int lx = x + dx;
                        int ly = canopyBase + dy;
                        int lz = z + dz;
                        Block cur = world.getBlock(lx, ly, lz);
                        if (cur.getMaterial() == Material.air || cur == Blocks.vine) {
                            this.setBlockAndNotifyAdequately(world, lx, ly, lz, leaves, leavesMeta);

                            // Drape Pale Hanging Moss below outer leaves
                            if (dy == 0 && ModBlocks.PALE_HANGING_MOSS.isEnabled() && rand.nextInt(5) == 0) {
                                int mossLen = 1 + rand.nextInt(3);
                                for (int m = 1; m <= mossLen; m++) {
                                    if (world.isAirBlock(lx, ly - m, lz)) {
                                        this.setBlockAndNotifyAdequately(world, lx, ly - m, lz, ModBlocks.PALE_HANGING_MOSS.get(), 0);
                                    } else {
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return true;
    }

    private void placeLog(World world, int x, int y, int z, Block log) {
        Block cur = world.getBlock(x, y, z);
        if (cur.getMaterial() == Material.air || cur.isLeaves(world, x, y, z) || cur == Blocks.vine) {
            this.setBlockAndNotifyAdequately(world, x, y, z, log, 0);
        }
    }
}
