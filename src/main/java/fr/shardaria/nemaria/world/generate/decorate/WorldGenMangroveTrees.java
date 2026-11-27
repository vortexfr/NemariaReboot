package fr.shardaria.nemaria.world.generate.decorate;

import fr.shardaria.nemaria.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

import java.util.Random;

/**
 * Generates Minecraft 1.19+ Mangrove Trees with aerial prop roots, muddy roots,
 * twisting canopy, vines, and hanging mangrove propagules.
 */
public class WorldGenMangroveTrees extends WorldGenAbstractTree {

    public WorldGenMangroveTrees(boolean doBlockNotify) {
        super(doBlockNotify);
    }

    @Override
    public boolean generate(World world, Random rand, int x, int y, int z) {
        if (y < 2 || y > 220) {
            return false;
        }

        Block ground = world.getBlock(x, y - 1, z);
        if (!isValidGround(ground) && ground != Blocks.water) {
            return false;
        }

        int rootHeight = 2 + rand.nextInt(4); // Trunk starts 2..5 blocks above ground
        int trunkHeight = 5 + rand.nextInt(5); // Trunk length 5..9
        int trunkBaseY = y + rootHeight;
        int topY = trunkBaseY + trunkHeight;

        if (topY + 4 >= 255) {
            return false;
        }

        Block logBlock = ModBlocks.MANGROVE_LOG.isEnabled() ? ModBlocks.MANGROVE_LOG.get() : Blocks.log;
        Block leavesBlock = ModBlocks.LEAVES.isEnabled() ? ModBlocks.LEAVES.get() : Blocks.leaves;
        int leavesMeta = ModBlocks.LEAVES.isEnabled() ? 0 : 3;
        Block rootsBlock = ModBlocks.MANGROVE_ROOTS.isEnabled() ? ModBlocks.MANGROVE_ROOTS.get() : Blocks.log;
        Block muddyRootsBlock = ModBlocks.MUDDY_MANGROVE_ROOTS.isEnabled() ? ModBlocks.MUDDY_MANGROVE_ROOTS.get() : rootsBlock;
        Block mudBlock = ModBlocks.MUD.isEnabled() ? ModBlocks.MUD.get() : Blocks.dirt;

        // 1. Place aerial prop roots in 4..6 directions
        int rootCount = 4 + rand.nextInt(3);
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}, {1, -1}, {-1, 1}};
        for (int r = 0; r < rootCount; r++) {
            int[] dir = dirs[rand.nextInt(dirs.length)];
            int rx = x;
            int rz = z;
            int ry = trunkBaseY - rand.nextInt(2);
            int outSteps = 1 + rand.nextInt(3);

            // Step outward near the top of the root
            for (int s = 0; s < outSteps; s++) {
                rx += dir[0];
                rz += dir[1];
                if (rand.nextInt(3) == 0 && ry > y) {
                    ry--;
                }
                placeRootBlock(world, rx, ry, rz, rootsBlock, muddyRootsBlock, mudBlock);
            }

            // Drop downward into the ground/mud/water
            int maxDrop = 10;
            for (int d = 0; d < maxDrop && ry > 2; d++) {
                ry--;
                Block cur = world.getBlock(rx, ry, rz);
                if (cur == mudBlock || cur == Blocks.dirt || cur == Blocks.grass || cur == Blocks.clay) {
                    this.setBlockAndNotifyAdequately(world, rx, ry, rz, muddyRootsBlock, 0);
                    // One more muddy root below if shallow
                    Block below = world.getBlock(rx, ry - 1, rz);
                    if (below == mudBlock || below == Blocks.dirt) {
                        this.setBlockAndNotifyAdequately(world, rx, ry - 1, rz, muddyRootsBlock, 0);
                    }
                    break;
                } else if (cur.getMaterial() == Material.air || cur == Blocks.water || cur == Blocks.flowing_water || cur == Blocks.vine || cur == leavesBlock) {
                    this.setBlockAndNotifyAdequately(world, rx, ry, rz, rootsBlock, 0);
                } else {
                    break;
                }
            }
        }

        // 2. Main trunk
        for (int ty = trunkBaseY; ty <= topY; ty++) {
            placeLog(world, x, ty, z, logBlock);
        }

        // 3. Canopy branches & wide mangrove crown
        int branchCount = 3 + rand.nextInt(3);
        for (int b = 0; b < branchCount; b++) {
            int bx = x;
            int bz = z;
            int by = trunkBaseY + trunkHeight - 2 + rand.nextInt(3);
            int dx = rand.nextInt(3) - 1;
            int dz = rand.nextInt(3) - 1;
            if (dx == 0 && dz == 0) {
                dx = 1;
            }
            int len = 2 + rand.nextInt(3);
            for (int s = 0; s < len; s++) {
                bx += dx;
                bz += dz;
                if (rand.nextBoolean()) {
                    by++;
                }
                placeLog(world, bx, by, bz, logBlock);
            }
            placeCanopyCluster(world, rand, bx, by, bz, 2 + rand.nextInt(2), leavesBlock, leavesMeta);
        }

        // Top crown cluster
        placeCanopyCluster(world, rand, x, topY, z, 3, leavesBlock, leavesMeta);

        return true;
    }

    private void placeCanopyCluster(World world, Random rand, int cx, int cy, int cz, int radius, Block leavesBlock, int leavesMeta) {
        for (int dy = -1; dy <= 2; dy++) {
            int r = (dy == 2 || dy == -1) ? Math.max(1, radius - 1) : radius;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dz * dz <= r * r + 1) {
                        if (Math.abs(dx) == r && Math.abs(dz) == r && rand.nextBoolean()) {
                            continue;
                        }
                        int lx = cx + dx;
                        int ly = cy + dy;
                        int lz = cz + dz;
                        Block existing = world.getBlock(lx, ly, lz);
                        if (existing.getMaterial() == Material.air || existing == Blocks.vine) {
                            this.setBlockAndNotifyAdequately(world, lx, ly, lz, leavesBlock, leavesMeta);

                            // Hanging propagules or vines below outer leaves
                            if (dy <= 0 && world.isAirBlock(lx, ly - 1, lz)) {
                                if (ModBlocks.SAPLING.isEnabled() && rand.nextInt(14) == 0) {
                                    this.setBlockAndNotifyAdequately(world, lx, ly - 1, lz, ModBlocks.SAPLING.get(), 0);
                                } else if (rand.nextInt(6) == 0) {
                                    int vineLen = 1 + rand.nextInt(3);
                                    for (int v = 1; v <= vineLen; v++) {
                                        if (world.isAirBlock(lx, ly - v, lz)) {
                                            this.setBlockAndNotifyAdequately(world, lx, ly - v, lz, Blocks.vine, 0);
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
        }
    }

    private void placeRootBlock(World world, int x, int y, int z, Block rootsBlock, Block muddyRootsBlock, Block mudBlock) {
        Block cur = world.getBlock(x, y, z);
        if (cur == mudBlock || cur == Blocks.dirt || cur == Blocks.grass) {
            this.setBlockAndNotifyAdequately(world, x, y, z, muddyRootsBlock, 0);
        } else if (cur.getMaterial() == Material.air || cur == Blocks.water || cur == Blocks.flowing_water || cur == Blocks.vine) {
            this.setBlockAndNotifyAdequately(world, x, y, z, rootsBlock, 0);
        }
    }

    private void placeLog(World world, int x, int y, int z, Block logBlock) {
        Block cur = world.getBlock(x, y, z);
        if (cur.getMaterial() == Material.air || cur.isLeaves(world, x, y, z) || cur == Blocks.vine || cur == Blocks.water) {
            this.setBlockAndNotifyAdequately(world, x, y, z, logBlock, 0);
        }
    }

    private static boolean isValidGround(Block b) {
        return b == Blocks.grass || b == Blocks.dirt || b == Blocks.clay || b == Blocks.sand
                || (ModBlocks.MUD.isEnabled() && b == ModBlocks.MUD.get())
                || (ModBlocks.MUDDY_MANGROVE_ROOTS.isEnabled() && b == ModBlocks.MUDDY_MANGROVE_ROOTS.get());
    }
}
