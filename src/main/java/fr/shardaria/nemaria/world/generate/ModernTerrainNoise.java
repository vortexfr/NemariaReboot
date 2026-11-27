package fr.shardaria.nemaria.world.generate;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * Authentic Minecraft 1.18+ / 26.3-style 3D Density Terrain Generator for 1.7.10 (Y = 0..255).
 * Uses:
 * - 4x8x4 cell grid with trilinear interpolation (cell_size_xz=4, cell_size_y=8)
 * - Blended 3D Perlin noise (old_blended_noise) for natural overhangs, cliffs, and organic shapes
 * - Multi-noise channels: continents, erosion, ridges, folded ridges (PV), jaggedness, factor, offset
 * - 3D cheese & spaghetti/noodle caves underground
 */
public class ModernTerrainNoise {

    private final int[] perm = new int[512];

    public ModernTerrainNoise(long seed) {
        int[] p = new int[256];
        for (int i = 0; i < 256; i++) {
            p[i] = i;
        }
        long s = seed ^ 0x5DEECE66DL;
        for (int i = 255; i > 0; i--) {
            s = (s * 6364136223846793005L + 1442695040888963407L);
            int j = (int) (((s >>> 16) & 0x7FFFFFFFL) % (i + 1));
            int tmp = p[i];
            p[i] = p[j];
            p[j] = tmp;
        }
        for (int i = 0; i < 512; i++) {
            perm[i] = p[i & 255];
        }
    }

    public void generateTerrain(World world, int chunkX, int chunkZ, Block[] blocks, BiomeGenBase[] biomes10x10) {
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;

        // Sample 29x29 biome neighborhood (0..16 + pad) for silky C2 biome transitions
        final int pad = 6;
        final int gridSize = 17 + pad * 2; // 29
        BiomeGenBase[] fullBiomes = world.getWorldChunkManager().loadBlockGeneratorData(null, baseX - pad, baseZ - pad, gridSize, gridSize);
        double[][] rawRoot = new double[gridSize][gridSize];
        double[][] rawVar = new double[gridSize][gridSize];
        for (int gx = 0; gx < gridSize; gx++) {
            for (int gz = 0; gz < gridSize; gz++) {
                BiomeGenBase b = fullBiomes[gx + gz * gridSize];
                if (b == null) b = BiomeGenBase.plains;
                rawRoot[gx][gz] = b.rootHeight;
                rawVar[gx][gz] = b.heightVariation;
            }
        }

        double[] kernel = new double[pad * 2 + 1];
        double kSum = 0.0D;
        for (int i = -pad; i <= pad; i++) {
            double w = Math.exp(-(i * i) / (2.0D * 3.0D * 3.0D));
            kernel[i + pad] = w;
            kSum += w;
        }
        for (int i = 0; i < kernel.length; i++) {
            kernel[i] /= kSum;
        }

        // We only need biome values at the 5x5 cell corners (0, 4, 8, 12, 16)
        double[][] horizRoot = new double[5][gridSize];
        double[][] horizVar = new double[5][gridSize];
        for (int cx = 0; cx < 5; cx++) {
            int lx = cx * 4;
            for (int gz = 0; gz < gridSize; gz++) {
                double sr = 0.0D, sv = 0.0D;
                for (int k = -pad; k <= pad; k++) {
                    double w = kernel[k + pad];
                    sr += rawRoot[lx + pad + k][gz] * w;
                    sv += rawVar[lx + pad + k][gz] * w;
                }
                horizRoot[cx][gz] = sr;
                horizVar[cx][gz] = sv;
            }
        }

        // Compute 2D multi-noise & spline parameters at 5x5 cell corners
        double[][] cellOffset = new double[5][5];
        double[][] cellFactor = new double[5][5];
        double[][] cellJagged = new double[5][5];
        double[][] cellBiomeRoot = new double[5][5];

        for (int cx = 0; cx < 5; cx++) {
            for (int cz = 0; cz < 5; cz++) {
                int lz = cz * 4;
                double biomeRoot = 0.0D;
                double biomeVar = 0.0D;
                for (int k = -pad; k <= pad; k++) {
                    double w = kernel[k + pad];
                    biomeRoot += horizRoot[cx][lz + pad + k] * w;
                    biomeVar += horizVar[cx][lz + pad + k] * w;
                }
                cellBiomeRoot[cx][cz] = biomeRoot;

                double wx = baseX + cx * 4;
                double wz = baseZ + cz * 4;

                // Domain warp (shift_x / shift_z like MC 1.18+)
                double shiftX = fbm2D(wx * 0.0025D + 11.3D, wz * 0.0025D - 7.1D, 2) * 32.0D;
                double shiftZ = fbm2D(wx * 0.0025D - 19.7D, wz * 0.0025D + 23.4D, 2) * 32.0D;
                double sx = wx + shiftX;
                double sz = wz + shiftZ;

                double continents = fbm2D(sx * 0.0011D, sz * 0.0011D, 4);
                double erosion = fbm2D(sx * 0.0018D + 100.0D, sz * 0.0018D - 100.0D, 4);
                double ridges = fbm2D(sx * 0.0028D - 200.0D, sz * 0.0028D + 200.0D, 4);
                // Exact MC 26.3 ridges_folded (PV): -3 * (||ridges| - 2/3| - 1/3)
                double pv = -3.0D * (Math.abs(Math.abs(ridges) - 0.6666667D) - 0.33333334D);

                // Base offset from biomeRoot (smooth spline across ocean -> beach -> plains -> hills)
                double baseOffset;
                if (biomeRoot < -0.5D) {
                    baseOffset = -0.07D + (biomeRoot + 0.5D) * 0.14D;
                } else if (biomeRoot < 0.0D) {
                    double t = smoothstep(-0.5D, 0.0D, biomeRoot);
                    baseOffset = -0.07D + t * 0.08D;
                } else {
                    baseOffset = 0.01D + biomeRoot * 0.11D;
                }

                // Multi-noise terrain shaping (landFactor = 0 in ocean, 1 inland)
                double landFactor = smoothstep(-0.15D, 0.20D, biomeRoot);
                double contUplift = Math.max(0.0D, continents + 0.15D) * 0.14D * smoothstep(0.6D, -0.5D, erosion);
                double ridgeHeight = Math.max(0.0D, pv + 0.35D) * 0.32D * (0.35D + biomeVar * 1.35D) * smoothstep(0.5D, -0.6D, erosion);
                if (biomeRoot >= 0.8D && biomeVar < 0.35D) {
                    ridgeHeight = Math.min(ridgeHeight, 0.25D);
                }

                cellOffset[cx][cz] = baseOffset + landFactor * (contUplift + ridgeHeight);

                // Factor: higher = flatter terrain, lower = more 3D overhangs & variation
                double flatFactor = 4.6D - landFactor * Math.min(2.6D, biomeVar * 2.2D + Math.max(0.0D, -erosion) * 1.2D);
                cellFactor[cx][cz] = MathHelper.clamp_double(flatFactor, 1.5D, 5.5D);

                // Jaggedness: sharp mountain peaks when PV is high & erosion is low
                double jagStrength = landFactor * smoothstep(0.25D, 0.85D, pv) * smoothstep(0.0D, -0.65D, erosion) * (0.2D + biomeVar);
                double jagNoise = fbm2D(wx * 0.045D, wz * 0.045D, 2);
                cellJagged[cx][cz] = jagStrength * halfNegative(jagNoise) * 0.18D;
            }
        }

        // Evaluate 3D density at 5 x 33 x 5 cell corners (cell_size_xz = 4, cell_size_y = 8)
        double[][][] densityGrid = new double[5][33][5];
        for (int cx = 0; cx < 5; cx++) {
            double wx = baseX + cx * 4;
            for (int cz = 0; cz < 5; cz++) {
                double wz = baseZ + cz * 4;
                double offset = cellOffset[cx][cz];
                double factor = cellFactor[cx][cz];
                double jagged = cellJagged[cx][cz];
                boolean isOcean = cellBiomeRoot[cx][cz] < -0.35D;

                for (int cy = 0; cy < 33; cy++) {
                    int y = cy * 8;
                    if (y > 248) {
                        densityGrid[cx][cy][cz] = -1.0D;
                        continue;
                    }

                    // y_clamped_gradient: +0.5 at y=0, 0.0 at y=64, -1.5 at y=256
                    double yGrad = (64.0D - y) / 128.0D;
                    double depth = yGrad + offset;

                    // sloped_cheese: 4 * quarter_negative((depth + jagged) * factor) + base_3d_noise
                    double baseDensity = 4.0D * quarterNegative((depth + jagged) * factor);
                    double noise3d = oldBlendedNoise(wx, y, wz);
                    double slopedCheese = baseDensity + noise3d * 0.65D;

                    // Top world fade-out above y=232
                    if (y > 232) {
                        double topT = (y - 232.0D) / 24.0D;
                        slopedCheese = slopedCheese * (1.0D - topT) - 0.5D * topT;
                    }

                    // Carve 3D cheese & spaghetti caves underground (only well below surface)
                    if (y >= 8 && slopedCheese > 0.45D && !(isOcean && y > 36)) {
                        double cheeseCave = noise3D(wx * 0.028D, y * 0.044D, wz * 0.028D);
                        double spag1 = noise3D((wx + 4100) * 0.040D, y * 0.055D, (wz - 4100) * 0.040D);
                        double spag2 = noise3D((wx - 8200) * 0.040D, (y + 120) * 0.055D, (wz + 8200) * 0.040D);
                        double noodle = spag1 * spag1 + spag2 * spag2;
                        if (cheeseCave > 0.48D || noodle < 0.012D) {
                            slopedCheese = -0.5D;
                        }
                    }

                    densityGrid[cx][cy][cz] = slopedCheese;
                }
            }
        }

        // Trilinearly interpolate 4x8x4 cells into chunk Block[65536]
        for (int cx = 0; cx < 4; cx++) {
            for (int cz = 0; cz < 4; cz++) {
                for (int cy = 0; cy < 32; cy++) {
                    double d000 = densityGrid[cx][cy][cz];
                    double d001 = densityGrid[cx][cy][cz + 1];
                    double d100 = densityGrid[cx + 1][cy][cz];
                    double d101 = densityGrid[cx + 1][cy][cz + 1];
                    double d010 = densityGrid[cx][cy + 1][cz];
                    double d011 = densityGrid[cx][cy + 1][cz + 1];
                    double d110 = densityGrid[cx + 1][cy + 1][cz];
                    double d111 = densityGrid[cx + 1][cy + 1][cz + 1];

                    for (int dy = 0; dy < 8; dy++) {
                        int y = (cy << 3) + dy;
                        double ty = dy * 0.125D;

                        double d00 = d000 + (d010 - d000) * ty;
                        double d01 = d001 + (d011 - d001) * ty;
                        double d10 = d100 + (d110 - d100) * ty;
                        double d11 = d101 + (d111 - d101) * ty;

                        for (int dx = 0; dx < 4; dx++) {
                            int lx = (cx << 2) + dx;
                            double tx = dx * 0.25D;

                            double d0 = d00 + (d10 - d00) * tx;
                            double d1 = d01 + (d11 - d01) * tx;

                            for (int dz = 0; dz < 4; dz++) {
                                int lz = (cz << 2) + dz;
                                double tz = dz * 0.25D;
                                double density = d0 + (d1 - d0) * tz;

                                int idx = (lx << 12) | (lz << 8) | y;
                                if (y == 0) {
                                    blocks[idx] = Blocks.bedrock;
                                } else if (density > 0.0D) {
                                    blocks[idx] = Blocks.stone;
                                } else if (y <= 62) {
                                    blocks[idx] = Blocks.water;
                                } else {
                                    blocks[idx] = null;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Minecraft's BlendedNoise (old_blended_noise):
     * Blends two 3D Perlin octaves using a low-frequency 3D selector noise.
     */
    private double oldBlendedNoise(double x, double y, double z) {
        double xzScale = 0.017D;
        double yScale = 0.024D;
        double sel = noise3D(x * 0.008D, y * 0.012D, z * 0.008D) * 0.5D + 0.5D;
        sel = MathHelper.clamp_double(sel, 0.0D, 1.0D);

        double low = fbm3D(x * xzScale, y * yScale, z * xzScale, 3);
        double high = fbm3D((x + 137.0D) * xzScale * 1.5D, (y - 71.0D) * yScale * 1.5D, (z + 293.0D) * xzScale * 1.5D, 3);
        return low + (high - low) * sel;
    }

    private static double quarterNegative(double v) {
        return (v < 0.0D) ? v * 0.25D : v;
    }

    private static double halfNegative(double v) {
        return (v < 0.0D) ? v * 0.5D : v;
    }

    private static double smoothstep(double edge0, double edge1, double x) {
        double t = MathHelper.clamp_double((x - edge0) / (edge1 - edge0), 0.0D, 1.0D);
        return t * t * (3.0D - 2.0D * t);
    }

    private double fbm2D(double x, double z, int octaves) {
        double total = 0.0D;
        double amp = 0.55D;
        double freq = 1.0D;
        double norm = 0.0D;
        for (int i = 0; i < octaves; i++) {
            total += noise2D(x * freq, z * freq) * amp;
            norm += amp;
            amp *= 0.5D;
            freq *= 2.02D;
        }
        return total / norm;
    }

    private double fbm3D(double x, double y, double z, int octaves) {
        double total = 0.0D;
        double amp = 0.55D;
        double freq = 1.0D;
        double norm = 0.0D;
        for (int i = 0; i < octaves; i++) {
            total += noise3D(x * freq, y * freq, z * freq) * amp;
            norm += amp;
            amp *= 0.5D;
            freq *= 2.02D;
        }
        return total / norm;
    }

    private double noise2D(double x, double y) {
        int X = MathHelper.floor_double(x) & 255;
        int Y = MathHelper.floor_double(y) & 255;
        x -= MathHelper.floor_double(x);
        y -= MathHelper.floor_double(y);
        double u = fade(x);
        double v = fade(y);
        int A = perm[X] + Y;
        int B = perm[X + 1] + Y;
        return lerp(v,
                lerp(u, grad2(perm[A], x, y), grad2(perm[B], x - 1.0D, y)),
                lerp(u, grad2(perm[A + 1], x, y - 1.0D), grad2(perm[B + 1], x - 1.0D, y - 1.0D)));
    }

    private double noise3D(double x, double y, double z) {
        int X = MathHelper.floor_double(x) & 255;
        int Y = MathHelper.floor_double(y) & 255;
        int Z = MathHelper.floor_double(z) & 255;
        x -= MathHelper.floor_double(x);
        y -= MathHelper.floor_double(y);
        z -= MathHelper.floor_double(z);
        double u = fade(x);
        double v = fade(y);
        double w = fade(z);
        int A = perm[X] + Y;
        int AA = perm[A] + Z;
        int AB = perm[A + 1] + Z;
        int B = perm[X + 1] + Y;
        int BA = perm[B] + Z;
        int BB = perm[B + 1] + Z;

        return lerp(w,
                lerp(v,
                        lerp(u, grad3(perm[AA], x, y, z), grad3(perm[BA], x - 1.0D, y, z)),
                        lerp(u, grad3(perm[AB], x, y - 1.0D, z), grad3(perm[BB], x - 1.0D, y - 1.0D, z))),
                lerp(v,
                        lerp(u, grad3(perm[AA + 1], x, y, z - 1.0D), grad3(perm[BA + 1], x - 1.0D, y, z - 1.0D)),
                        lerp(u, grad3(perm[AB + 1], x, y - 1.0D, z - 1.0D), grad3(perm[BB + 1], x - 1.0D, y - 1.0D, z - 1.0D))));
    }

    private static double fade(double t) {
        return t * t * t * (t * (t * 6.0D - 15.0D) + 10.0D);
    }

    private static double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }

    private static double grad2(int hash, double x, double y) {
        int h = hash & 7;
        double u = h < 4 ? x : y;
        double v = h < 4 ? y : x;
        return ((h & 1) != 0 ? -u : u) + ((h & 2) != 0 ? -2.0D * v : 2.0D * v) * 0.5D;
    }

    private static double grad3(int hash, double x, double y, double z) {
        int h = hash & 15;
        double u = h < 8 ? x : y;
        double v = h < 4 ? y : (h == 12 || h == 14 ? x : z);
        return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
    }
}
