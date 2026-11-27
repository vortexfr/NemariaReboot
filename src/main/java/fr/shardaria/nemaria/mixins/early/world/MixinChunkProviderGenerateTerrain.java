package fr.shardaria.nemaria.mixins.early.world;

import fr.shardaria.nemaria.world.generate.ModernTerrainNoise;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.ChunkProviderGenerate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkProviderGenerate.class)
public class MixinChunkProviderGenerateTerrain {

    @Shadow
    private World worldObj;

    @Shadow
    private BiomeGenBase[] biomesForGeneration;

    @Unique
    private ModernTerrainNoise nemaria$terrainNoise;

    @Inject(method = "func_147424_a", at = @At("HEAD"), cancellable = true)
    private void nemaria$generateModernTerrain(int chunkX, int chunkZ, Block[] blocks, CallbackInfo ci) {
        if (this.worldObj == null || this.worldObj.provider.dimensionId != 0) {
            return;
        }
        if (this.nemaria$terrainNoise == null) {
            this.nemaria$terrainNoise = new ModernTerrainNoise(this.worldObj.getSeed());
        }
        this.nemaria$terrainNoise.generateTerrain(this.worldObj, chunkX, chunkZ, blocks, this.biomesForGeneration);
        ci.cancel();
    }

    @Inject(method = "replaceBlocksForBiome", at = @At("TAIL"))
    private void nemaria$polishMountainPeaks(int chunkX, int chunkZ, Block[] blocks, byte[] metadata, BiomeGenBase[] biomes, CallbackInfo ci) {
        if (this.worldObj == null || this.worldObj.provider.dimensionId != 0) {
            return;
        }
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int col = (lx << 12) | (lz << 8);
                int topY = 250;
                while (topY > 64 && blocks[col + topY] == null) {
                    topY--;
                }
                if (topY >= 122) {
                    // Clean stony/snowy 1.18 mountain peaks
                    Block cap = (topY >= 145) ? Blocks.snow : Blocks.stone;
                    for (int dy = 0; dy <= 3 && topY - dy > 5; dy++) {
                        Block b = blocks[col + topY - dy];
                        if (b == Blocks.grass || b == Blocks.dirt) {
                            blocks[col + topY - dy] = (dy == 0) ? cap : Blocks.stone;
                        }
                    }
                }
            }
        }
    }
}
