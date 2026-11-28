package fr.shardaria.nemaria.world.biome;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.ModBlocks;
import fr.shardaria.nemaria.world.generate.decorate.WorldGenPaleOakTrees;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

import java.util.Random;

/**
 * Minecraft 1.21.4 / 26.3 Pale Garden Biome.
 * Desaturated gray-green forest with dense Pale Oak trees, Pale Moss,
 * Hanging Pale Moss, Eyeblossoms, and Creaking Hearts.
 */
public class BiomePaleGarden extends BiomeGenBase {

    private static final WorldGenPaleOakTrees PALE_OAK_TREE = new WorldGenPaleOakTrees(false);

    public BiomePaleGarden(int id) {
        super(id);
        setBiomeName("Pale Garden");
        setColor(0x696D68);
        setTemperatureRainfall(0.7F, 0.8F);
        setHeight(new Height(0.1F, 0.2F));
        this.waterColorMultiplier = 0x76889D;

        this.theBiomeDecorator.treesPerChunk = 12;
        this.theBiomeDecorator.grassPerChunk = 2;
        this.theBiomeDecorator.flowersPerChunk = 0;
        this.theBiomeDecorator.mushroomsPerChunk = 2;

        // Peaceful passive mobs do not naturally spawn in the eerie Pale Garden
        this.spawnableCreatureList.clear();
    }

    @Override
    public WorldGenAbstractTree func_150567_a(Random rand) {
        return PALE_OAK_TREE;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBiomeGrassColor(int x, int y, int z) {
        return 0x778272;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBiomeFoliageColor(int x, int y, int z) {
        return 0x878D76;
    }

    @Override
    public void decorate(World world, Random rand, int chunkX, int chunkZ) {
        super.decorate(world, rand, chunkX, chunkZ);

        // Scatter Pale Moss patches, Pale Moss Carpets, and Eyeblossoms
        for (int i = 0; i < 10; i++) {
            int x = chunkX + rand.nextInt(16) + 8;
            int z = chunkZ + rand.nextInt(16) + 8;
            int y = world.getTopSolidOrLiquidBlock(x, z);
            if (y <= 60 || y >= 240) continue;

            Block ground = world.getBlock(x, y - 1, z);
            if (ground == Blocks.grass || ground == Blocks.dirt) {
                if (ModBlocks.PALE_MOSS_BLOCK.isEnabled() && rand.nextInt(3) == 0) {
                    world.setBlock(x, y - 1, z, ModBlocks.PALE_MOSS_BLOCK.get(), 0, 2);
                }
                if (world.isAirBlock(x, y, z)) {
                    if (ModBlocks.EYEBLOSSOM.isEnabled() && rand.nextInt(6) == 0) {
                        world.setBlock(x, y, z, ModBlocks.EYEBLOSSOM.get(), world.isDaytime() ? 0 : 1, 2);
                    } else if (ModBlocks.PALE_MOSS_CARPET.isEnabled() && rand.nextInt(3) == 0) {
                        world.setBlock(x, y, z, ModBlocks.PALE_MOSS_CARPET.get(), 0, 2);
                    }
                }
            }
        }
    }
}
