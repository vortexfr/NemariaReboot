package fr.shardaria.nemaria.lib.gtnhcompat;

public final class DripstoneNoise {

    private DripstoneNoise() {}

    public interface NoiseSampler {

        double sample(double x, double y, double z);
    }

    public static class StdLCG {

        private long seed;

        public void setSeed(long seed) {
            this.seed = seed ^ 0x5DEECE66DL;
        }

        public int nextInt(int bound) {
            seed = (seed * 0x5DEECE66DL + 0xBL) & ((1L << 48) - 1);
            return (int) ((seed >>> 17) % bound);
        }

        public double nextDouble() {
            seed = (seed * 0x5DEECE66DL + 0xBL) & ((1L << 48) - 1);
            return (seed >>> 24) / (double) (1 << 24);
        }
    }

    public static class OctavesSampler implements NoiseSampler {

        private final int[] perm = new int[512];
        private final double[] xOff;
        private final double[] yOff;
        private final double[] zOff;
        private final int octaves;

        public OctavesSampler(StdLCG rng, int octaves) {
            this.octaves = octaves;
            this.xOff = new double[octaves];
            this.yOff = new double[octaves];
            this.zOff = new double[octaves];
            int[] p = new int[256];
            for (int i = 0; i < 256; i++) {
                p[i] = i;
            }
            for (int i = 255; i > 0; i--) {
                int j = rng.nextInt(i + 1);
                int tmp = p[i];
                p[i] = p[j];
                p[j] = tmp;
            }
            for (int i = 0; i < 512; i++) {
                perm[i] = p[i & 255];
            }
            for (int i = 0; i < octaves; i++) {
                xOff[i] = rng.nextDouble() * 256.0;
                yOff[i] = rng.nextDouble() * 256.0;
                zOff[i] = rng.nextDouble() * 256.0;
            }
        }

        @Override
        public double sample(double x, double y, double z) {
            double total = 0.0;
            double amp = 1.0;
            double freq = 1.0;
            for (int i = 0; i < octaves; i++) {
                total += perlin(x * freq + xOff[i], y * freq + yOff[i], z * freq + zOff[i]) * amp;
                freq *= 2.0;
                amp *= 0.5;
            }
            return total;
        }

        private double perlin(double x, double y, double z) {
            int X = (int) Math.floor(x) & 255;
            int Y = (int) Math.floor(y) & 255;
            int Z = (int) Math.floor(z) & 255;
            x -= Math.floor(x);
            y -= Math.floor(y);
            z -= Math.floor(z);
            double u = fade(x);
            double v = fade(y);
            double w = fade(z);
            int A = perm[X] + Y;
            int AA = perm[A] + Z;
            int AB = perm[A + 1] + Z;
            int B = perm[X + 1] + Y;
            int BA = perm[B] + Z;
            int BB = perm[B + 1] + Z;
            return lerp(
                w,
                lerp(
                    v,
                    lerp(u, grad(perm[AA], x, y, z), grad(perm[BA], x - 1, y, z)),
                    lerp(u, grad(perm[AB], x, y - 1, z), grad(perm[BB], x - 1, y - 1, z))),
                lerp(
                    v,
                    lerp(u, grad(perm[AA + 1], x, y, z - 1), grad(perm[BA + 1], x - 1, y, z - 1)),
                    lerp(u, grad(perm[AB + 1], x, y - 1, z - 1), grad(perm[BB + 1], x - 1, y - 1, z - 1))));
        }

        private static double fade(double t) {
            return t * t * t * (t * (t * 6 - 15) + 10);
        }

        private static double lerp(double t, double a, double b) {
            return a + t * (b - a);
        }

        private static double grad(int hash, double x, double y, double z) {
            int h = hash & 15;
            double u = h < 8 ? x : y;
            double v = h < 4 ? y : (h == 12 || h == 14 ? x : z);
            return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
        }
    }

    public static class NormalizedSampler implements NoiseSampler {

        private final NoiseSampler delegate;

        public NormalizedSampler(NoiseSampler delegate) {
            this.delegate = delegate;
        }

        @Override
        public double sample(double x, double y, double z) {
            return (delegate.sample(x, y, z) + 1.0) * 0.5;
        }
    }

    public static class ScaledSampler implements NoiseSampler {

        private final NoiseSampler delegate;
        private final double scale;

        public ScaledSampler(NoiseSampler delegate, double scale) {
            this.delegate = delegate;
            this.scale = scale;
        }

        @Override
        public double sample(double x, double y, double z) {
            return delegate.sample(x * scale, y * scale, z * scale);
        }
    }
}
