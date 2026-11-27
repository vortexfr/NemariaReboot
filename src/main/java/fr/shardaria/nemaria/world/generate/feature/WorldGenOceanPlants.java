package fr.shardaria.nemaria.world.generate.feature;

import fr.shardaria.nemaria.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import java.util.Random;

public class WorldGenOceanPlants extends WorldGenerator {

    private final boolean allowCoral;

    public WorldGenOceanPlants(boolean allowCoral) {
        this.allowCoral = allowCoral;
    }

    @Override
    public boolean generate(World world, Random rand, int x, int y, int z) {
        int floorY = findOceanFloor(world, x, z);
        if (floorY <= 0) {
            return false;
        }

        int roll = rand.nextInt(10);
        if (roll < 5) {
            generateSeagrassPatch(world, rand, x, floorY, z);
        } else if (roll < 8) {
            generateKelpColumn(world, rand, x, floorY, z);
        } else if (this.allowCoral && floorY <= 57) {
            generateCoralAndPickles(world, rand, x, floorY, z);
        } else {
            generateSeagrassPatch(world, rand, x, floorY, z);
        }
        return true;
    }

    private int findOceanFloor(World world, int x, int z) {
        int y = 62;
        if (world.getBlock(x, y, z).getMaterial() != Material.water) {
            return -1;
        }
        while (y > 10 && world.getBlock(x, y - 1, z).getMaterial() == Material.water) {
            y--;
        }
        // Keep at least 1 water block above the plant so the water surface (y=62) never gets a hole
        if (y >= 62 || world.getBlock(x, y, z) != Blocks.water || world.getBlock(x, y + 1, z).getMaterial() != Material.water) {
            return -1;
        }
        Block floor = world.getBlock(x, y - 1, z);
        if (floor == Blocks.sand || floor == Blocks.gravel || floor == Blocks.dirt || floor == Blocks.clay) {
            return y;
        }
        return -1;
    }

    private void generateSeagrassPatch(World world, Random rand, int x, int y, int z) {
        if (!ModBlocks.SEAGRASS.isEnabled()) return;
        for (int i = 0; i < 8; i++) {
            int px = x + rand.nextInt(7) - 3;
            int pz = z + rand.nextInt(7) - 3;
            int py = findOceanFloor(world, px, pz);
            if (py > 0 && py < 62 && world.getBlock(px, py, pz) == Blocks.water && world.getBlock(px, py + 1, pz).getMaterial() == Material.water) {
                if (rand.nextInt(3) == 0 && py + 2 <= 62 && world.getBlock(px, py + 1, pz) == Blocks.water && world.getBlock(px, py + 2, pz).getMaterial() == Material.water) {
                    world.setBlock(px, py, pz, ModBlocks.SEAGRASS.get(), 1, 2);
                    world.setBlock(px, py + 1, pz, ModBlocks.SEAGRASS.get(), 2, 2);
                } else {
                    world.setBlock(px, py, pz, ModBlocks.SEAGRASS.get(), 0, 2);
                }
            }
        }
    }

    private void generateKelpColumn(World world, Random rand, int x, int y, int z) {
        if (!ModBlocks.KELP.isEnabled()) return;
        int height = 3 + rand.nextInt(10);
        int topPlaced = -1;
        for (int i = 0; i < height; i++) {
            int cy = y + i;
            if (cy < 61 && world.getBlock(x, cy, z) == Blocks.water && world.getBlock(x, cy + 1, z).getMaterial() == Material.water) {
                world.setBlock(x, cy, z, ModBlocks.KELP.get(), 1, 2);
                topPlaced = cy;
            } else {
                break;
            }
        }
        if (topPlaced > 0) {
            world.setBlockMetadataWithNotify(x, topPlaced, z, 0, 2);
        }
    }

    private void generateCoralAndPickles(World world, Random rand, int x, int y, int z) {
        if (!ModBlocks.CORAL_BLOCK.isEnabled()) return;
        int type = rand.nextInt(5);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (rand.nextInt(3) != 0) {
                    int px = x + dx;
                    int pz = z + dz;
                    int py = findOceanFloor(world, px, pz);
                    if (py > 0 && py <= 58) {
                        world.setBlock(px, py - 1, pz, ModBlocks.CORAL_BLOCK.get(), type, 2);
                        if (world.getBlock(px, py, pz) == Blocks.water && world.getBlock(px, py + 1, pz).getMaterial() == Material.water) {
                            if (ModBlocks.SEA_PICKLE.isEnabled() && rand.nextInt(5) == 0) {
                                world.setBlock(px, py, pz, ModBlocks.SEA_PICKLE.get(), rand.nextInt(4), 2);
                            } else if (ModBlocks.CORAL.isEnabled() && rand.nextInt(2) == 0) {
                                Block coral = (ModBlocks.CORAL_FAN.isEnabled() && rand.nextBoolean()) ? ModBlocks.CORAL_FAN.get() : ModBlocks.CORAL.get();
                                world.setBlock(px, py, pz, coral, type, 2);
                            }
                        }
                    }
                }
            }
        }
    }
}
