package fr.shardaria.nemaria.world.biome;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.ModBlocks;
import fr.shardaria.nemaria.world.generate.decorate.WorldGenMangroveTrees;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

import java.util.Random;

/**
 * Minecraft 1.19+ Mangrove Swamp Biome.
 * Features mud ground, murky teal water, dense mangrove trees with aerial prop roots,
 * vines, lily pads, and swamp mobs.
 */
public class BiomeMangroveSwamp extends BiomeGenBase {

    private static final WorldGenMangroveTrees MANGROVE_TREE = new WorldGenMangroveTrees(false);

    @SuppressWarnings("unchecked")
    public BiomeMangroveSwamp(int id) {
        super(id);
        setBiomeName("Mangrove Swamp");
        setColor(0x0D7A5F);
        setTemperatureRainfall(0.8F, 0.9F);
        setHeight(new Height(-0.2F, 0.1F));
        this.waterColorMultiplier = 0x3A7A6A;

        this.topBlock = ModBlocks.MUD.isEnabled() ? ModBlocks.MUD.get() : Blocks.grass;
        this.fillerBlock = ModBlocks.MUD.isEnabled() ? ModBlocks.MUD.get() : Blocks.dirt;

        this.theBiomeDecorator.treesPerChunk = 10;
        this.theBiomeDecorator.flowersPerChunk = 0;
        this.theBiomeDecorator.deadBushPerChunk = 1;
        this.theBiomeDecorator.mushroomsPerChunk = 2;
        this.theBiomeDecorator.reedsPerChunk = 2;
        this.theBiomeDecorator.clayPerChunk = 2;
        this.theBiomeDecorator.waterlilyPerChunk = 5;
        this.theBiomeDecorator.grassPerChunk = 4;

        this.spawnableMonsterList.add(new SpawnListEntry(EntitySlime.class, 10, 1, 4));
        this.spawnableMonsterList.add(new SpawnListEntry(EntityWitch.class, 5, 1, 1));
    }

    @Override
    public WorldGenAbstractTree func_150567_a(Random rand) {
        return MANGROVE_TREE;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBiomeGrassColor(int x, int y, int z) {
        double noise = plantNoise.func_151601_a((double) x * 0.0225D, (double) z * 0.0225D);
        return noise < -0.1D ? 0x4C763C : 0x6A7039;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBiomeFoliageColor(int x, int y, int z) {
        return 0x8DB127;
    }

    @Override
    public void genTerrainBlocks(World world, Random rand, Block[] blocks, byte[] metas, int x, int z, double noiseVal) {
        Block mud = ModBlocks.MUD.isEnabled() ? ModBlocks.MUD.get() : Blocks.dirt;
        double d0 = plantNoise.func_151601_a((double) x * 0.25D, (double) z * 0.25D);
        if (d0 > 0.0D) {
            int lx = x & 15;
            int lz = z & 15;
            int colOffset = (lx << 12) | (lz << 8);
            for (int y = 255; y >= 0; y--) {
                if (blocks[colOffset + y] != null && blocks[colOffset + y].getMaterial() != Material.air) {
                    if (y == 62 && blocks[colOffset + y] != Blocks.water) {
                        blocks[colOffset + y] = Blocks.water;
                        if (d0 < 0.12D) {
                            blocks[colOffset + y + 1] = Blocks.waterlily;
                        }
                    }
                    break;
                }
            }
        }
        this.topBlock = mud;
        this.fillerBlock = mud;
        this.genBiomeTerrain(world, rand, blocks, metas, x, z, noiseVal);
    }
}
