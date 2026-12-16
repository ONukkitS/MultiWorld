package cn.xinyue_neko.multiworld.generator;

import cn.nukkit.block.Block;
import cn.nukkit.level.ChunkManager;
import cn.nukkit.level.Level;
import cn.nukkit.level.format.FullChunk;
import cn.nukkit.level.generator.Generator;
import cn.nukkit.level.generator.populator.Populator;
import cn.nukkit.math.NukkitRandom;
import cn.nukkit.math.Vector3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/** Shit Mountain */
@SuppressWarnings("deprecated")
public class SkyGenerator extends Generator {
    public static final String NAME = "sky";
    private static final int SEA_LEVEL = 62;

    private ChunkManager level;
    private NukkitRandom random;
    private NoiseGeneratorOctaves terrainNoise1Generator;
    private NoiseGeneratorOctaves terrainNoise2Generator;
    private NoiseGeneratorOctaves terrainNoise3Generator;
    private NoiseGeneratorOctaves sandAndGravelNoiseGenerator;
    private NoiseGeneratorOctaves stoneNoiseGenerator;
    private NoiseGeneratorOctaves terrainNoise4Generator;
    private NoiseGeneratorOctaves terrainNoise5Generator;
    private NoiseGeneratorOctaves treeCountNoise;

    private NoiseGeneratorOctaves2 e, f, g;

    private double[] terrainNoise, sandNoise, gravelNoise, stoneNoise;
    private double[] terrainNoise1, terrainNoise2, terrainNoise3, terrainNoise4, terrainNoise5;
    private double[] snowNoise;
    private double[] c = new double[0];

    protected List<Populator> populators = new ArrayList<>();
    protected List<Populator> generationPopulators = new ArrayList<>();

    public SkyGenerator() {
        this(new HashMap<>());
    }

    public SkyGenerator(Map<String, Object> options) {
    }

    @Override
    public void init(ChunkManager level, NukkitRandom random) {
        this.level = level;
        this.random = random;
        this.random.setSeed(level.getSeed());

        this.terrainNoise2Generator = new NoiseGeneratorOctaves(random, 16);
        this.terrainNoise3Generator = new NoiseGeneratorOctaves(random, 16);
        this.terrainNoise1Generator = new NoiseGeneratorOctaves(random, 8);
        this.sandAndGravelNoiseGenerator = new NoiseGeneratorOctaves(random, 4);
        this.stoneNoiseGenerator = new NoiseGeneratorOctaves(random, 4);
        this.terrainNoise4Generator = new NoiseGeneratorOctaves(random, 10);
        this.terrainNoise5Generator = new NoiseGeneratorOctaves(random, 16);
        this.treeCountNoise = new NoiseGeneratorOctaves(random, 8);

        long seed = level.getSeed();
        this.e = new NoiseGeneratorOctaves2(new NukkitRandom(seed * 9871L), 4);
        this.f = new NoiseGeneratorOctaves2(new NukkitRandom(seed * 39811L), 4);
        this.g = new NoiseGeneratorOctaves2(new NukkitRandom(seed * 543321L), 2);

        this.generationPopulators.add(new GroundCoverPopulator());
        this.populators.add(new Cave());
        this.populators.add(new OrePopulator());
        this.populators.add(new FlowerPopulator());
    }

    @Override
    public void generateChunk(int chunkX, int chunkZ) {
        this.random.setSeed(chunkX * 341873128712L + chunkZ * 132897987541L);

        FullChunk chunk = this.level.getChunk(chunkX, chunkZ);
        if (chunk == null) return;

        this.generateBareTerrain(chunkX, chunkZ, chunk);
        this.generateBiomeTerrain(chunkX, chunkZ, chunk);
    }

    private void generateBareTerrain(int chunkX, int chunkZ, FullChunk chunk) {
        int b0 = 2;
        int k = b0 + 1;
        int b1 = 33;
        int l = b0 + 1;

        this.terrainNoise = this.generateTerrainNoise(
                this.terrainNoise, chunkX * b0, 0, chunkZ * b0, k, b1, l
        );

        for (int i1 = 0; i1 < b0; ++i1) {
            for (int j1 = 0; j1 < b0; ++j1) {
                for (int k1 = 0; k1 < 32; ++k1) {
                    double d0 = 0.25;
                    double d1 = this.terrainNoise[((i1 + 0) * l + j1 + 0) * b1 + k1 + 0];
                    double d2 = this.terrainNoise[((i1 + 0) * l + j1 + 1) * b1 + k1 + 0];
                    double d3 = this.terrainNoise[((i1 + 1) * l + j1 + 0) * b1 + k1 + 0];
                    double d4 = this.terrainNoise[((i1 + 1) * l + j1 + 1) * b1 + k1 + 0];
                    double d5 = (this.terrainNoise[((i1 + 0) * l + j1 + 0) * b1 + k1 + 1] - d1) * d0;
                    double d6 = (this.terrainNoise[((i1 + 0) * l + j1 + 1) * b1 + k1 + 1] - d2) * d0;
                    double d7 = (this.terrainNoise[((i1 + 1) * l + j1 + 0) * b1 + k1 + 1] - d3) * d0;
                    double d8 = (this.terrainNoise[((i1 + 1) * l + j1 + 1) * b1 + k1 + 1] - d4) * d0;

                    for (int l1 = 0; l1 < 4; ++l1) {
                        double d9 = 0.125;
                        double d10 = d1;
                        double d11 = d2;
                        double d12 = (d3 - d1) * d9;
                        double d13 = (d4 - d2) * d9;

                        for (int i2 = 0; i2 < 8; ++i2) {
                            int j2 = i2 + i1 * 8;
                            int zBase = j1 * 8;
                            int yPos = k1 * 4 + l1;

                            double d14 = 0.125;
                            double d15 = d10;
                            double d16 = (d11 - d10) * d14;

                            for (int k2 = 0; k2 < 8; ++k2) {
                                int x = j2;
                                int z = zBase + k2;
                                int block = Block.AIR;

                                if (d15 > 0.0) {
                                    block = Block.STONE;
                                }

                                chunk.setBlockId(x, yPos, z, block);
                                d15 += d16;
                            }

                            d10 += d12;
                            d11 += d13;
                        }

                        d1 += d5;
                        d2 += d6;
                        d3 += d7;
                        d4 += d8;
                    }
                }
            }
        }
    }

    private void generateBiomeTerrain(int chunkX, int chunkZ, FullChunk chunk) {
        double d0 = 0.03125;

        this.sandNoise = this.sandAndGravelNoiseGenerator.generateNoise(
                this.sandNoise, chunkX * 16, chunkZ * 16,  0,
                16, 16, 1, d0, d0, 1
        );
        this.gravelNoise = this.sandAndGravelNoiseGenerator.generateNoise(
                this.gravelNoise, chunkX * 16, 109.0134, chunkZ * 16,
                16, 1, 16, d0, 1.0, d0
        );
        this.stoneNoise = this.stoneNoiseGenerator.generateNoise(
                this.stoneNoise, chunkX * 16, chunkZ * 16, 0,
                16, 16, 1, d0 * 2, d0 * 2, d0 * 2
        );

        for (int x = 0; x < 16; ++x) {
            for (int z = 0; z < 16; ++z) {
                int index = x + z * 16;
                int i1 = (int) ((this.stoneNoise[index] / 3.0 + 3.0 + this.random.nextFloat() * 0.25));

                int j1 = -1;
                int topBlock = Block.GRASS;
                int groundBlock = Block.DIRT;

                for (int y = 127; y >= 0; --y) {
                    int blockId = chunk.getBlockId(x, y, z);

                    if (blockId == Block.AIR) {
                        j1 = -1;
                    } else if (blockId == Block.STONE) {
                        if (j1 == -1) {
                            if (i1 <= 0) {
                                topBlock = Block.AIR;
                                groundBlock = Block.STONE;
                            }

                            j1 = i1;
                            if (y >= 0) {
                                chunk.setBlockId(x, y, z, topBlock);
                            } else {
                                chunk.setBlockId(x, y, z, groundBlock);
                            }
                        } else if (j1 > 0) {
                            --j1;
                            chunk.setBlockId(x, y, z, groundBlock);
                        }
                    }
                }

                chunk.setBiomeId(x, z, 1);
            }
        }
    }

    private double[] generateTerrainNoise(double[] noise,
                                          int fromX, int fromY, int fromZ,
                                          int xLen, int yLen, int zLen) {
        int size = xLen * yLen * zLen;
        if (noise == null || noise.length < size) {
            noise = new double[size];
        } else {
            Arrays.fill(noise, 0, size, 0.0);
        }

        double d0 = 684.412;
        double d1 = 684.412;

        this.terrainNoise4 = this.terrainNoise4Generator.generateNoise2(
                this.terrainNoise4, fromX, fromZ, xLen, zLen, 1.121, 1.121, 0.5
        );
        this.terrainNoise5 = this.terrainNoise5Generator.generateNoise2(
                this.terrainNoise5, fromX, fromZ, xLen, zLen, 200.0, 200.0, 0.5
        );

        d0 *= 2.0;
        this.terrainNoise1 = this.terrainNoise1Generator.generateNoise(
                this.terrainNoise1, fromX, fromY, fromZ,
                xLen, yLen, zLen, d0 / 80.0, d1 / 160.0, d0 / 80.0
        );
        this.terrainNoise2 = this.terrainNoise2Generator.generateNoise(
                this.terrainNoise2, fromX, fromY, fromZ,
                xLen, yLen, zLen, d0, d1, d0
        );
        this.terrainNoise3 = this.terrainNoise3Generator.generateNoise(
                this.terrainNoise3, fromX, fromY, fromZ,
                xLen, yLen, zLen, d0, d1, d0
        );

        int k1 = 0;
        int l1 = 0;
        double i2 = 16.0 / xLen;

        for (int j2 = 0; j2 < xLen; ++j2) {
            for (int l2 = 0; l2 < zLen; ++l2) {
                double d2 = 0.5;
                double d3 = 0.0 * d2;
                double d4 = 1.0 - d3;
                d4 *= d4;
                d4 *= d4;
                d4 = 1.0 - d4;
                double d5 = (this.terrainNoise4[l1] + 256.0) / 512.0;
                d5 *= d4;

                if (d5 > 1.0) d5 = 1.0;
                double d6 = this.terrainNoise5[l1] / 8000.0;

                if (d6 < 0.0) d6 = -d6 * 0.3;
                d6 = d6 * 3.0 - 2.0;
                if (d6 > 1.0) d6 = 1.0;
                d6 /= 8.0;
                d6 = 0.0;
                if (d5 < 0.0) d5 = 0.0;

                d5 += 0.5;
                d6 = d6 * yLen / 16.0;
                ++l1;
                double d7 = yLen / 2.0;

                for (int j3 = 0; j3 < yLen; ++j3) {
                    double d8 = 0.0;
                    double d9 = (j3 - d7) * 8.0 / d5;

                    if (d9 < 0.0) d9 *= -1.0;

                    double d10 = this.terrainNoise2[k1] / 512.0;
                    double d11 = this.terrainNoise3[k1] / 512.0;
                    double d12 = (this.terrainNoise1[k1] / 10.0 + 1.0) / 2.0;

                    if (d12 < 0.0) {
                        d8 = d10;
                    } else if (d12 > 1.0) {
                        d8 = d11;
                    } else {
                        d8 = d10 + (d11 - d10) * d12;
                    }

                    d8 -= 8.0;
                    int b0 = 32;
                    double d13 = 0.0;

                    if (j3 > yLen - b0) {
                        d13 = (double) ((float) (j3 - (yLen - b0)) / (float) (b0 - 1));
                        d8 = d8 * (1.0 - d13) + -30.0 * d13;
                    }

                    b0 = 8;
                    if (j3 < b0) {
                        d13 = (b0 - j3) / (double) (b0 - 1);
                        d8 = d8 * (1.0 - d13) + -30.0 * d13;
                    }

                    noise[k1] = d8;
                    ++k1;
                }
            }
        }

        return noise;
    }

    @Override
    public void populateChunk(int chunkX, int chunkZ) {
        int k = chunkX * 16;
        int l = chunkZ * 16;

        this.random.setSeed(this.level.getSeed());
        int i1 = this.random.nextInt() / 2 * 2 + 1;
        int j1 = this.random.nextInt() / 2 * 2 + 1;
        this.random.setSeed((((long) chunkX * i1) + ((long) chunkZ * j1)) ^ this.level.getSeed());

        if (this.random.nextBoundedInt(4) == 0) {
            int x = k + this.random.nextBoundedInt(16) + 8;
            int y = this.random.nextBoundedInt(128);
            int z = l + this.random.nextBoundedInt(16) + 8;
            new Lakes(Block.WATER).generate(this.level, this.random, x, y, z);
        }

        if (this.random.nextBoundedInt(8) == 0) {
            int x = k + this.random.nextBoundedInt(16) + 8;
            int y = this.random.nextBoundedInt(this.random.nextBoundedInt(120) + 8);
            int z = l + this.random.nextBoundedInt(16) + 8;
            if (y < 64 || this.random.nextBoundedInt(10) == 0) {
                new Lakes(Block.LAVA).generate(this.level, this.random, x, y, z);
            }
        }

        int treeCount = (int) ((this.treeCountNoise.generateNoiseForCoordinate(k * 0.5, l * 0.5) / 8.0
                + this.random.nextFloat() * 4.0 + 4.0) / 9.0);

        if (treeCount < 0) treeCount = 0;
        for (int i = 0; i < treeCount; ++i) {
            int tryCount = 0;
            int y = 0;
            int x = 0, z = 0;
            while (y == 0 && tryCount < 16) {
                x = nextRange(this.random, chunkX << 4, (chunkX << 4) + 15);
                z = nextRange(this.random, chunkZ << 4, (chunkZ << 4) + 15);
                y = this.getHighestBlockAt(x, z);
                tryCount++;
            }
            if (y == 0) continue;

            // TODO: 若核心带树生成器，这里可以替换成 ObjectOakTree
            // 老 Nukkit 常见写法：
            // ObjectOakTree tree = new ObjectOakTree();
            // tree.generate(this.level, this.random, new Vector3(x, y, z));
        }

        if (this.random.nextBoundedInt(32) == 0) {
            int x = k + this.random.nextBoundedInt(16) + 8;
            int y = this.random.nextBoundedInt(128);
            int z = l + this.random.nextBoundedInt(16) + 8;
            new Pumpkin().generate(this.level, this.random, x, y, z);
        }

        for (int i = 0; i < 50; ++i) {
            int x = k + this.random.nextBoundedInt(16) + 8;
            int y = this.random.nextBoundedInt(this.random.nextBoundedInt(120) + 8);
            int z = l + this.random.nextBoundedInt(16) + 8;
            new Liquids(Block.WATER).generate(this.level, this.random, x, y, z);
        }

        for (int i = 0; i < 20; ++i) {
            int x = k + this.random.nextBoundedInt(16) + 8;
            int inner = this.random.nextBoundedInt(112);
            if (inner == 0) inner = 1;
            int middle = this.random.nextBoundedInt(inner) + 8;
            int y = this.random.nextBoundedInt(middle);
            int z = l + this.random.nextBoundedInt(16) + 8;
            new Liquids(Block.LAVA).generate(this.level, this.random, x, y, z);
        }

        int globalStartX = chunkX * 16 + 8;
        int globalStartZ = chunkZ * 16 + 8;
        this.snowNoise = this.createNoise(this.snowNoise, globalStartX, globalStartZ, 16, 16);

        FullChunk chunk = this.level.getChunk(chunkX, chunkZ);
        if (chunk != null) {
            for (int x = 0; x < 16; ++x) {
                for (int z = 0; z < 16; ++z) {
                    int globalX = chunkX * 16 + x;
                    int globalZ = chunkZ * 16 + z;
                    int noiseIndex = x + z * 16;

                    int y = this.getHighestBlockAt(globalX, globalZ);
                    if (y == 0) continue;

                    double d1 = this.snowNoise[noiseIndex] - (y - 64) / 64.0 * 0.3;
                    if (d1 < 0.5 && y > 0 && y < 128) {
                        int aboveY = y + 1;
                        if (chunk.getBlockId(x, aboveY, z) == Block.AIR) {
                            int belowBlock = chunk.getBlockId(x, y, z);
                            boolean belowSolid = Block.get(belowBlock).isSolid();
                            boolean isIce = belowBlock == Block.ICE;

                            if (belowSolid && !isIce) {
                                chunk.setBlockId(x, aboveY, z, Block.SNOW_LAYER);
                            }
                        }
                    }
                }
            }
        }

        for (Populator populator : this.populators) {
            populator.populate(this.level, chunkX, chunkZ, this.random);
        }
    }

    private int getHighestBlockAt(int x, int z) {
        for (int y = 127; y >= 0; y--) {
            if (this.level.getBlockIdAt(x, y, z) != Block.AIR) {
                return y;
            }
        }
        return 0;
    }

    private double[] createNoise(double[] into, int startX, int startZ, int sizeX, int sizeZ) {
        if (into == null || into.length < sizeX * sizeZ) {
            into = new double[sizeX * sizeZ];
        } else {
            Arrays.fill(into, 0.0);
        }

        into = this.e.generateNoise(into, startX, startZ, sizeX, sizeZ, 0.025, 0.025, 0.25);
        this.c = this.g.generateNoise(this.c, startX, startZ, sizeX, sizeZ, 0.25, 0.25, 0.5882352941176471);

        int index = 0;
        for (int x = 0; x < sizeX; ++x) {
            for (int z = 0; z < sizeZ; ++z) {
                double d0 = this.c[index] * 1.1 + 0.5;
                double d1 = 0.01;
                double d2 = 1.0 - d1;
                double d3 = (into[index] * 0.15 + 0.7) * d2 + d0 * d1;

                d3 = 1.0 - (1.0 - d3) * (1.0 - d3);
                if (d3 < 0.0) d3 = 0.0;
                if (d3 > 1.0) d3 = 1.0;

                into[index] = d3;
                index++;
            }
        }

        return into;
    }

    private static int nextRange(NukkitRandom random, int min, int max) {
        return min + random.nextBoundedInt(max - min + 1);
    }

    @Override
    public int getId() {
        return Generator.TYPE_VOID;
    }

    @Override
    public ChunkManager getChunkManager() {
        return this.level;
    }

    @Override
    public Map<String, Object> getSettings() {
        return new HashMap<>();
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public Vector3 getSpawn() {
        return new Vector3(128, 64, 128);
    }

    // ================================================================
    // 下面是 SkyGenerator 的内部辅助类
    // ================================================================

    static abstract class NoiseGenerator {
    }

    static class NoiseGeneratorPerlin extends NoiseGenerator {
        private final int[] d = new int[512];
        public double a, b, c;

        public NoiseGeneratorPerlin(NukkitRandom random) {
            if (random == null) random = new NukkitRandom();
            this.a = random.nextFloat() * 256.0;
            this.b = random.nextFloat() * 256.0;
            this.c = random.nextFloat() * 256.0;

            for (int i = 0; i < 256; i++) this.d[i] = i;
            for (int i = 0; i < 256; i++) {
                int j = i + random.nextBoundedInt(256 - i);
                int tmp = this.d[i];
                this.d[i] = this.d[j];
                this.d[j] = tmp;
                this.d[i + 256] = this.d[i];
            }
        }

        public double a(double x, double y, double z) {
            double x1 = x + this.a;
            double y1 = y + this.b;
            double z1 = z + this.c;

            int xi = (int) x1;
            int yi = (int) y1;
            int zi = (int) z1;
            if (x1 < xi) --xi;
            if (y1 < yi) --yi;
            if (z1 < zi) --zi;

            int xb = xi & 255;
            int yb = yi & 255;
            int zb = zi & 255;

            x1 -= xi;
            y1 -= yi;
            z1 -= zi;

            double u = x1 * x1 * x1 * (x1 * (x1 * 6.0 - 15.0) + 10.0);
            double v = y1 * y1 * y1 * (y1 * (y1 * 6.0 - 15.0) + 10.0);
            double w = z1 * z1 * z1 * (z1 * (z1 * 6.0 - 15.0) + 10.0);

            int aa = this.d[xb] + yb;
            int ab = this.d[aa] + zb;
            int ac = this.d[aa + 1] + zb;
            int ba = this.d[xb + 1] + yb;
            int bb = this.d[ba] + zb;
            int bc = this.d[ba + 1] + zb;

            return lerp(w,
                    lerp(v,
                            lerp(u, grad3(this.d[ab], x1, y1, z1), grad3(this.d[bb], x1 - 1.0, y1, z1)),
                            lerp(u, grad3(this.d[ac], x1, y1 - 1.0, z1), grad3(this.d[bc], x1 - 1.0, y1 - 1.0, z1))
                    ),
                    lerp(v,
                            lerp(u, grad3(this.d[ab + 1], x1, y1, z1 - 1.0), grad3(this.d[bb + 1], x1 - 1.0, y1, z1 - 1.0)),
                            lerp(u, grad3(this.d[ac + 1], x1, y1 - 1.0, z1 - 1.0), grad3(this.d[bc + 1], x1 - 1.0, y1 - 1.0, z1 - 1.0))
                    )
            );
        }

        public double a(double x, double z) {
            return this.a(x, z, 0.0);
        }

        public double a2(double x, double z) {
            return this.a(x, z);
        }

        private double lerp(double t, double a, double b) {
            return a + t * (b - a);
        }

        private double grad(int hash, double x, double y) {
            int h = hash & 15;
            double u = (1 - ((h & 8) >> 3)) * x;
            double v = h < 4 ? 0 : ((h != 12 && h != 14) ? y : x);
            return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
        }

        private double grad3(int hash, double x, double y, double z) {
            int h = hash & 15;
            double u = h < 8 ? x : y;
            double v = (h < 4) ? y : ((h != 12 && h != 14) ? z : x);
            return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
        }

        public void fill(double[] arr, int xOff, double yOff, int zOff,
                         int xSize, int ySize, int zSize,
                         double scaleX, double scaleY, double scaleZ, double amplitude) {
            if (ySize == 1) {
                int idx = 0;
                double amp = 1.0 / amplitude;

                for (int dx = 0; dx < xSize; ++dx) {
                    double px = (xOff + dx) * scaleX + this.a;
                    int pxInt = (int) px;
                    if (px < pxInt) --pxInt;
                    int pxMask = pxInt & 255;
                    px -= pxInt;
                    double fx = px * px * px * (px * (px * 6.0 - 15.0) + 10.0);

                    for (int dz = 0; dz < zSize; ++dz) {
                        double pz = (zOff + dz) * scaleZ + this.c;
                        int pzInt = (int) pz;
                        if (pz < pzInt) --pzInt;
                        int pzMask = pzInt & 255;
                        pz -= pzInt;
                        double fz = pz * pz * pz * (pz * (pz * 6.0 - 15.0) + 10.0);

                        int h1 = this.d[pxMask];
                        int h2 = this.d[h1] + pzMask;
                        int h3 = this.d[pxMask + 1];
                        int h4 = this.d[h3] + pzMask;

                        double v1 = lerp(fx,
                                grad(this.d[h2], px, pz),
                                grad3(this.d[h4], px - 1.0, 0.0, pz));
                        double v2 = lerp(fx,
                                grad3(this.d[h2 + 1], px, 0.0, pz - 1.0),
                                grad3(this.d[h4 + 1], px - 1.0, 0.0, pz - 1.0));
                        arr[idx++] += lerp(fz, v1, v2) * amp;
                    }
                }
            } else {
                int idx = 0;
                double amp = 1.0 / amplitude;
                int lastY = -1;
                double d1 = 0, d2 = 0, d3 = 0, d4 = 0;

                for (int dx = 0; dx < xSize; ++dx) {
                    double px = (xOff + dx) * scaleX + this.a;
                    int pxInt = (int) px;
                    if (px < pxInt) --pxInt;
                    int pxMask = pxInt & 255;
                    px -= pxInt;
                    double fx = px * px * px * (px * (px * 6.0 - 15.0) + 10.0);

                    for (int dz = 0; dz < zSize; ++dz) {
                        double pz = (zOff + dz) * scaleZ + this.c;
                        int pzInt = (int) pz;
                        if (pz < pzInt) --pzInt;
                        int pzMask = pzInt & 255;
                        pz -= pzInt;
                        double fz = pz * pz * pz * (pz * (pz * 6.0 - 15.0) + 10.0);

                        for (int dy = 0; dy < ySize; ++dy) {
                            double py = (yOff + dy) * scaleY + this.b;
                            int pyInt = (int) py;
                            if (py < pyInt) --pyInt;
                            int pyMask = pyInt & 255;
                            py -= pyInt;
                            double fy = py * py * py * (py * (py * 6.0 - 15.0) + 10.0);

                            if (dy == 0 || pyMask != lastY) {
                                lastY = pyMask;
                                int h1 = this.d[pxMask] + pyMask;
                                int h2 = this.d[h1] + pzMask;
                                int h3 = this.d[h1 + 1] + pzMask;
                                int h4 = this.d[pxMask + 1] + pyMask;
                                int h5 = this.d[h4] + pzMask;
                                int h6 = this.d[h4 + 1] + pzMask;

                                d1 = lerp(fx,
                                        grad3(this.d[h2], px, py, pz),
                                        grad3(this.d[h5], px - 1.0, py, pz));
                                d2 = lerp(fx,
                                        grad3(this.d[h3], px, py - 1.0, pz),
                                        grad3(this.d[h6], px - 1.0, py - 1.0, pz));
                                d3 = lerp(fx,
                                        grad3(this.d[h2 + 1], px, py, pz - 1.0),
                                        grad3(this.d[h5 + 1], px - 1.0, py, pz - 1.0));
                                d4 = lerp(fx,
                                        grad3(this.d[h3 + 1], px, py - 1.0, pz - 1.0),
                                        grad3(this.d[h6 + 1], px - 1.0, py - 1.0, pz - 1.0));
                            }

                            double v1 = lerp(fy, d1, d2);
                            double v2 = lerp(fy, d3, d4);
                            arr[idx++] += lerp(fz, v1, v2) * amp;
                        }
                    }
                }
            }
        }
    }

    static class NoiseGenerator2 extends NoiseGenerator {
        private static final int[][] D = {
                {1, 1, 0}, {-1, 1, 0}, {1, -1, 0}, {-1, -1, 0},
                {1, 0, 1}, {-1, 0, 1}, {1, 0, -1}, {-1, 0, -1},
                {0, 1, 1}, {0, -1, 1}, {0, 1, -1}, {0, -1, -1}
        };
        private final int[] e = new int[512];
        public double a, b, c;

        public NoiseGenerator2(NukkitRandom random) {
            if (random == null) random = new NukkitRandom();
            this.a = random.nextFloat() * 256.0;
            this.b = random.nextFloat() * 256.0;
            this.c = random.nextFloat() * 256.0;
            for (int i = 0; i < 256; i++) this.e[i] = i;
            for (int i = 0; i < 256; i++) {
                int j = i + random.nextBoundedInt(256 - i);
                int k = this.e[i];
                this.e[i] = this.e[j];
                this.e[j] = k;
                this.e[i + 256] = this.e[i];
            }
        }

        private static int floor(double d0) {
            return d0 > 0.0 ? (int) d0 : (int) d0 - 1;
        }

        private static double dot(int[] grad, double x, double y) {
            return grad[0] * x + grad[1] * y;
        }

        public void generateNoise(double[] arr, int startX, int startZ, int xSize, int zSize,
                                  double scaleX, double scaleZ, double amplitude) {
            int idx = 0;
            double f = 0.5 * (Math.sqrt(3.0) - 1.0);
            double g = (3.0 - Math.sqrt(3.0)) / 6.0;

            for (int x = 0; x < xSize; ++x) {
                double px = (startX + x) * scaleX + this.a;
                for (int z = 0; z < zSize; ++z) {
                    double pz = (startZ + z) * scaleZ + this.b;
                    double s = (px + pz) * f;
                    int i = floor(px + s);
                    int j = floor(pz + s);
                    double t = (i + j) * g;
                    double d9 = i - t;
                    double d10 = j - t;
                    double d11 = px - d9;
                    double d12 = pz - d10;
                    int b0, b1;
                    if (d11 > d12) { b0 = 1; b1 = 0; } else { b0 = 0; b1 = 1; }
                    double d13 = d11 - b0 + g;
                    double d14 = d12 - b1 + g;
                    double d15 = d11 - 1.0 + 2.0 * g;
                    double d16 = d12 - 1.0 + 2.0 * g;
                    int l1 = i & 255;
                    int i2 = j & 255;
                    int j2 = this.e[l1 + this.e[i2]] % 12;
                    int k2 = this.e[l1 + b0 + this.e[i2 + b1]] % 12;
                    int l2 = this.e[l1 + 1 + this.e[i2 + 1]] % 12;

                    double d17 = 0.5 - d11 * d11 - d12 * d12;
                    double d18 = d17 < 0.0 ? 0.0 : (d17 *= d17) * d17 * dot(D[j2], d11, d12);

                    double d19 = 0.5 - d13 * d13 - d14 * d14;
                    double d20 = d19 < 0.0 ? 0.0 : (d19 *= d19) * d19 * dot(D[k2], d13, d14);

                    double d21 = 0.5 - d15 * d15 - d16 * d16;
                    double d22 = d21 < 0.0 ? 0.0 : (d21 *= d21) * d21 * dot(D[l2], d15, d16);

                    arr[idx++] += 70.0 * (d18 + d20 + d22) * amplitude;
                }
            }
        }
    }

    static class NoiseGeneratorOctaves extends NoiseGenerator {
        private final NoiseGeneratorPerlin[] noiseGenerators;
        private final int totalNoiseGenerators;

        public NoiseGeneratorOctaves(NukkitRandom random, int octaves) {
            this.totalNoiseGenerators = octaves;
            this.noiseGenerators = new NoiseGeneratorPerlin[octaves];
            for (int i = 0; i < octaves; ++i) {
                this.noiseGenerators[i] = new NoiseGeneratorPerlin(random);
            }
        }

        public double generateNoiseForCoordinate(double x, double z) {
            double sum = 0.0;
            double scale = 1.0;
            for (int i = 0; i < totalNoiseGenerators; ++i) {
                sum += this.noiseGenerators[i].a(x * scale, z * scale) / scale;
                scale /= 2.0;
            }
            return sum;
        }

        public double[] generateNoise(double[] arr, int xOff, double yOff, int zOff,
                                      int xSize, int ySize, int zSize,
                                      double scaleX, double scaleY, double scaleZ) {
            int size = xSize * ySize * zSize;
            if (arr == null || arr.length < size) {
                arr = new double[size];
            } else {
                Arrays.fill(arr, 0, size, 0.0);
            }

            double amp = 1.0;
            for (int i = 0; i < totalNoiseGenerators; ++i) {
                this.noiseGenerators[i].fill(arr, xOff, yOff, zOff,
                        xSize, ySize, zSize,
                        scaleX * amp, scaleY * amp, scaleZ * amp, amp);
                amp /= 2.0;
            }
            return arr;
        }

        public double[] generateNoise2(double[] arr, int fromX, int fromZ,
                                       int xLen, int zLen,
                                       double scaleX, double scaleZ, double unused) {
            return generateNoise(arr, fromX, 10.0, fromZ, xLen, 1, zLen, scaleX, 1.0, scaleZ);
        }
    }

    static class NoiseGeneratorOctaves2 extends NoiseGenerator {
        private final NoiseGenerator2[] a;
        private final int b;

        public NoiseGeneratorOctaves2(NukkitRandom random, int octaves) {
            this.b = octaves;
            this.a = new NoiseGenerator2[octaves];
            for (int i = 0; i < octaves; ++i) {
                this.a[i] = new NoiseGenerator2(random);
            }
        }

        public double[] generateNoise(double[] arr, int x, int z, int xSize, int zSize,
                                      double scaleX, double scaleZ, double octaveScale) {
            return a(arr, x, z, xSize, zSize, scaleX, scaleZ, octaveScale, 0.5);
        }

        public double[] a(double[] arr, int x, int z, int xSize, int zSize,
                          double scaleX, double scaleZ, double octaveScale, double amplitudeMod) {
            double scX = scaleX / 1.5;
            double scZ = scaleZ / 1.5;

            if (arr == null || arr.length < xSize * zSize) {
                arr = new double[xSize * zSize];
            } else {
                Arrays.fill(arr, 0.0);
            }

            double d6 = 1.0;
            double d7 = 1.0;
            for (int i = 0; i < this.b; ++i) {
                this.a[i].generateNoise(arr, x, z, xSize, zSize,
                        scX * d7, scZ * d7, 0.55 / d6);
                d7 *= octaveScale;
                d6 *= amplitudeMod;
            }
            return arr;
        }
    }

    static class Cave extends Populator {
        @Override
        public void populate(ChunkManager level, int chunkX, int chunkZ, NukkitRandom random) {
            int overLap = 8;
            int firstSeed = random.nextInt();
            int secondSeed = random.nextInt();

            for (int cxx = 0; cxx < 1; cxx++) {
                for (int czz = 0; czz < 1; czz++) {
                    int dcx = chunkX + cxx;
                    int dcz = chunkZ + czz;
                    for (int cxxx = -overLap; cxxx <= overLap; cxxx++) {
                        for (int czzz = -overLap; czzz <= overLap; czzz++) {
                            int dcxx = dcx + cxxx;
                            int dczz = dcz + czzz;
                            long seed = ((long) dcxx * firstSeed) ^ ((long) dczz * secondSeed) ^ Long.MAX_VALUE;
                            this.pop(level, dcxx, dczz, dcx, dcz, new NukkitRandom(seed));
                        }
                    }
                }
            }
        }

        private void pop(ChunkManager level, int x, int z, int chunkX, int chunkZ, NukkitRandom random) {
            FullChunk c = level.getChunk(x, z);
            FullChunk oC = level.getChunk(chunkX, chunkZ);
            if (c == null || oC == null || !c.isGenerated() || !oC.isGenerated()) {
                return;
            }

            Vector3 chunk = new Vector3(x << 4, 0, z << 4);
            Vector3 originChunk = new Vector3(chunkX << 4, 0, chunkZ << 4);

            if (random.nextBoundedInt(15) != 0) return;

            int numberOfCaves = random.nextBoundedInt(random.nextBoundedInt(random.nextBoundedInt(40) + 1) + 1);

            for (int caveCount = 0; caveCount < numberOfCaves; caveCount++) {
                Vector3 target = new Vector3(
                        chunk.getFloorX() + random.nextBoundedInt(16),
                        random.nextBoundedInt(random.nextBoundedInt(120) + 8),
                        chunk.getFloorZ() + random.nextBoundedInt(16)
                );

                int numberOfSmallCaves = 1;
                if (random.nextBoundedInt(4) == 0) {
                    this.generateLargeCaveBranch(level, originChunk, target, new NukkitRandom(random.nextInt()));
                    numberOfSmallCaves += random.nextBoundedInt(4);
                }

                for (int count = 0; count < numberOfSmallCaves; count++) {
                    double randomHorizontalAngle = random.nextFloat() * Math.PI * 2;
                    double randomVerticalAngle = ((random.nextFloat() - 0.5) * 2) / 8;
                    double horizontalScale = random.nextFloat() * 2 + random.nextFloat();

                    if (random.nextBoundedInt(10) == 0) {
                        horizontalScale *= random.nextFloat() * random.nextFloat() * 3 + 1;
                    }

                    this.generateCaveBranch(level, originChunk, target,
                            horizontalScale, 1, randomHorizontalAngle, randomVerticalAngle,
                            0, 0, new NukkitRandom(random.nextInt()));
                }
            }
        }

        private void generateCaveBranch(ChunkManager level, Vector3 chunk, Vector3 target,
                                        double horizontalScale, double verticalScale,
                                        double horizontalAngle, double verticalAngle,
                                        int startingNode, int nodeAmount, NukkitRandom random) {
            Vector3 middle = new Vector3(chunk.getFloorX() + 8, 0, chunk.getFloorZ() + 8);
            double horizontalOffset = 0;
            double verticalOffset = 0;

            if (nodeAmount <= 0) {
                int size = 7 * 16;
                nodeAmount = size - random.nextBoundedInt(size / 4);
            }

            int intersectionMode = random.nextBoundedInt(nodeAmount / 2) + nodeAmount / 4;
            boolean extraVerticalScale = random.nextBoundedInt(6) == 0;

            boolean lastNode;
            if (startingNode == -1) {
                startingNode = nodeAmount / 2;
                lastNode = true;
            } else {
                lastNode = false;
            }

            for (; startingNode < nodeAmount; startingNode++) {
                double horizontalSize = 1.5 + Math.sin(startingNode * Math.PI / nodeAmount) * horizontalScale;
                double verticalSize = horizontalSize * verticalScale;
                target = target.add(getDirection3D(horizontalAngle, verticalAngle));

                if (extraVerticalScale) {
                    verticalAngle *= 0.92;
                } else {
                    verticalScale *= 0.7;
                }

                verticalAngle += verticalOffset * 0.1;
                horizontalAngle += horizontalOffset * 0.1;
                verticalOffset *= 0.9;
                horizontalOffset *= 0.75;
                verticalOffset += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2;
                horizontalOffset += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4;

                if (!lastNode) {
                    if (startingNode == intersectionMode && horizontalScale > 1 && nodeAmount > 0) {
                        this.generateCaveBranch(level, chunk, target,
                                random.nextFloat() * 0.5 + 0.5, 1,
                                horizontalAngle - Math.PI / 2, verticalAngle / 3,
                                startingNode, nodeAmount, new NukkitRandom(random.nextInt()));
                        this.generateCaveBranch(level, chunk, target,
                                random.nextFloat() * 0.5 + 0.5, 1,
                                horizontalAngle - Math.PI / 2, verticalAngle / 3,
                                startingNode, nodeAmount, new NukkitRandom(random.nextInt()));
                        return;
                    }
                    if (random.nextBoundedInt(4) == 0) continue;
                }

                double xOffset = target.getX() - middle.getX();
                double zOffset = target.getZ() - middle.getZ();
                int nodesLeft = nodeAmount - startingNode;
                double offsetHorizontalScale = horizontalScale + 18;

                if (((xOffset * xOffset + zOffset * zOffset) - nodesLeft * nodesLeft)
                        > (offsetHorizontalScale * offsetHorizontalScale)) {
                    return;
                }

                if (target.getX() < (middle.getX() - 16 - horizontalSize * 2)
                        || target.getZ() < (middle.getZ() - 16 - horizontalSize * 2)
                        || target.getX() > (middle.getX() + 16 + horizontalSize * 2)
                        || target.getZ() > (middle.getZ() + 16 + horizontalSize * 2)) {
                    continue;
                }

                Vector3 start = new Vector3(
                        Math.floor(target.getX() - horizontalSize) - chunk.getX() - 1,
                        Math.floor(target.getY() - verticalSize) - 1,
                        Math.floor(target.getZ() - horizontalSize) - chunk.getZ() - 1
                );
                Vector3 end = new Vector3(
                        Math.floor(target.getX() + horizontalSize) - chunk.getX() + 1,
                        Math.floor(target.getY() + verticalSize) + 1,
                        Math.floor(target.getZ() + horizontalSize) - chunk.getZ() + 1
                );

                CaveNode node = new CaveNode(level, chunk, start, end, target, verticalSize, horizontalSize);
                if (node.canPlace()) node.place();

                if (lastNode) break;
            }
        }

        private void generateLargeCaveBranch(ChunkManager level, Vector3 chunk, Vector3 target, NukkitRandom random) {
            this.generateCaveBranch(level, chunk, target,
                    random.nextFloat() * 6 + 1, 0.5, 0, 0, -1, -1, random);
        }

        public static Vector3 getDirection3D(double azimuth, double inclination) {
            double yFact = Math.cos(inclination);
            return new Vector3(yFact * Math.cos(azimuth), Math.sin(inclination), yFact * Math.sin(azimuth));
        }
    }

    static class CaveNode {
        private final ChunkManager level;
        private final Vector3 chunk;
        private final Vector3 start, end, target;
        private final double verticalSize, horizontalSize;

        public CaveNode(ChunkManager level, Vector3 chunk, Vector3 start, Vector3 end,
                        Vector3 target, double verticalSize, double horizontalSize) {
            this.level = level;
            this.chunk = chunk;
            this.start = clamp(start);
            this.end = clamp(end);
            this.target = target;
            this.verticalSize = verticalSize;
            this.horizontalSize = horizontalSize;
        }

        private Vector3 clamp(Vector3 pos) {
            return new Vector3(
                    clampInt(pos.getFloorX(), 0, 16),
                    clampInt(pos.getFloorY(), 1, 120),
                    clampInt(pos.getFloorZ(), 0, 16)
            );
        }

        private static int clampInt(int value, int low, int high) {
            return Math.min(high, Math.max(low, value));
        }

        public boolean canPlace() {
            for (int x = start.getFloorX(); x < end.getFloorX(); x++) {
                for (int z = start.getFloorZ(); z < end.getFloorZ(); z++) {
                    for (int y = end.getFloorY() + 1; y >= start.getFloorY() - 1; y--) {
                        int blockId = level.getBlockIdAt(chunk.getFloorX() + x, y, chunk.getFloorZ() + z);
                        if (blockId == Block.WATER || blockId == Block.STILL_WATER) return false;
                        if (y != (start.getFloorY() - 1)
                                && x != start.getFloorX()
                                && x != (end.getFloorX() - 1)
                                && z != start.getFloorZ()
                                && z != (end.getFloorZ() - 1)) {
                            y = start.getFloorY();
                        }
                    }
                }
            }
            return true;
        }

        public void place() {
            for (int x = start.getFloorX(); x < end.getFloorX(); x++) {
                double xOffset = (chunk.getX() + x + 0.5 - target.getX()) / horizontalSize;
                for (int z = start.getFloorZ(); z < end.getFloorZ(); z++) {
                    double zOffset = (chunk.getZ() + z + 0.5 - target.getZ()) / horizontalSize;
                    if ((xOffset * xOffset + zOffset * zOffset) >= 1) continue;

                    for (int y = end.getFloorY() - 1; y >= start.getFloorY(); y--) {
                        double yOffset = (y + 0.5 - target.getY()) / verticalSize;
                        if (yOffset > -0.7
                                && (xOffset * xOffset + yOffset * yOffset + zOffset * zOffset) < 1) {
                            int xx = chunk.getFloorX() + x;
                            int zz = chunk.getFloorZ() + z;
                            int blockId = level.getBlockIdAt(xx, y, zz);
                            if (blockId == Block.STONE || blockId == Block.DIRT || blockId == Block.GRASS) {
                                if (y < 10) {
                                    level.setBlockIdAt(xx, y, zz, Block.STILL_LAVA);
                                } else {
                                    if (blockId == Block.GRASS
                                            && level.getBlockIdAt(xx, y - 1, zz) == Block.DIRT) {
                                        level.setBlockIdAt(xx, y - 1, zz, Block.GRASS);
                                    }
                                    level.setBlockIdAt(xx, y, zz, Block.AIR);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    static class Lakes {
        private final int liquidId;

        public Lakes(int liquidId) {
            this.liquidId = liquidId;
        }

        public boolean generate(ChunkManager level, NukkitRandom random,
                                int centerX, int centerY, int centerZ) {
            centerX -= 8;
            centerZ -= 8;

            while (centerY > 0 && level.getBlockIdAt(centerX, centerY, centerZ) == Block.AIR) {
                centerY--;
            }
            centerY -= 4;

            boolean[] lakeMask = new boolean[2048];

            int count = random.nextBoundedInt(4) + 4;
            for (int i = 0; i < count; i++) {
                int xRadius = random.nextBoundedInt(6) + 3;
                int yRadius = random.nextBoundedInt(4) + 2;
                int zRadius = random.nextBoundedInt(6) + 3;

                int xRange = 16 - xRadius - 2;
                int yRange = 8 - yRadius - 4;
                int zRange = 16 - zRadius - 2;

                if (xRange <= 0 || yRange <= 0 || zRange <= 0) continue;

                int xOffset = random.nextBoundedInt(xRange) + 1 + xRadius / 2;
                int yOffset = random.nextBoundedInt(yRange) + 2 + yRadius / 2;
                int zOffset = random.nextBoundedInt(zRange) + 1 + zRadius / 2;

                for (int dx = 1; dx < 15; dx++) {
                    for (int dz = 1; dz < 15; dz++) {
                        for (int dy = 1; dy < 7; dy++) {
                            double nx = (dx - xOffset) / (xRadius / 2.0);
                            double ny = (dy - yOffset) / (yRadius / 2.0);
                            double nz = (dz - zOffset) / (zRadius / 2.0);

                            if (nx * nx + ny * ny + nz * nz <= 1) {
                                lakeMask[(dx * 16 + dz) * 8 + dy] = true;
                            }
                        }
                    }
                }
            }

            for (int dx = 0; dx < 16; dx++) {
                for (int dz = 0; dz < 16; dz++) {
                    for (int dy = 0; dy < 8; dy++) {
                        if (!lakeMask[(dx * 16 + dz) * 8 + dy]) continue;

                        int blockX = centerX + dx;
                        int blockY = centerY + dy;
                        int blockZ = centerZ + dz;

                        if (dy >= 4 && level.getBlockIdAt(blockX, blockY, blockZ) == this.liquidId) {
                            return false;
                        }
                        int id = level.getBlockIdAt(blockX, blockY, blockZ);
                        if (dy < 4 && !isBuildable(id) && id != this.liquidId) {
                            return false;
                        }
                    }
                }
            }

            for (int dx = 0; dx < 16; dx++) {
                for (int dz = 0; dz < 16; dz++) {
                    for (int dy = 0; dy < 8; dy++) {
                        if (lakeMask[(dx * 16 + dz) * 8 + dy]) {
                            int blockX = centerX + dx;
                            int blockY = centerY + dy;
                            int blockZ = centerZ + dz;
                            level.setBlockIdAt(blockX, blockY, blockZ,
                                    dy >= 4 ? Block.AIR : this.liquidId);
                        }
                    }
                }
            }

            for (int dx = 0; dx < 16; dx++) {
                for (int dz = 0; dz < 16; dz++) {
                    for (int dy = 4; dy < 8; dy++) {
                        if (lakeMask[(dx * 16 + dz) * 8 + dy]
                                && level.getBlockIdAt(centerX + dx, centerY + dy - 1, centerZ + dz) == Block.DIRT) {
                            level.setBlockIdAt(centerX + dx, centerY + dy - 1, centerZ + dz, Block.GRASS);
                        }
                    }
                }
            }

            if (this.liquidId == Block.LAVA) {
                for (int dx = 0; dx < 16; dx++) {
                    for (int dz = 0; dz < 16; dz++) {
                        for (int dy = 0; dy < 8; dy++) {
                            if (!lakeMask[(dx * 16 + dz) * 8 + dy]
                                    && (dy < 4 || random.nextBoundedInt(2) != 0)
                                    && isBuildable(level.getBlockIdAt(centerX + dx, centerY + dy, centerZ + dz))) {
                                level.setBlockIdAt(centerX + dx, centerY + dy, centerZ + dz, Block.STONE);
                            }
                        }
                    }
                }
            }

            return true;
        }

        private boolean isBuildable(int id) {
            return id == Block.STONE || id == Block.DIRT || id == Block.GRASS;
        }
    }

    static class Liquids {
        private final int liquidId;

        public Liquids(int liquidId) {
            this.liquidId = liquidId;
        }

        public boolean generate(ChunkManager level, NukkitRandom random,
                                int centerX, int centerY, int centerZ) {
            int above = level.getBlockIdAt(centerX, centerY + 1, centerZ);
            int below = level.getBlockIdAt(centerX, centerY - 1, centerZ);
            int current = level.getBlockIdAt(centerX, centerY, centerZ);

            if (above != Block.STONE) return false;
            if (below != Block.STONE) return false;
            if (current != Block.AIR && current != Block.STONE) return false;

            int solidSides = 0;
            if (level.getBlockIdAt(centerX - 1, centerY, centerZ) == Block.STONE) solidSides++;
            if (level.getBlockIdAt(centerX + 1, centerY, centerZ) == Block.STONE) solidSides++;
            if (level.getBlockIdAt(centerX, centerY, centerZ - 1) == Block.STONE) solidSides++;
            if (level.getBlockIdAt(centerX, centerY, centerZ + 1) == Block.STONE) solidSides++;

            int airSides = 0;
            if (level.getBlockIdAt(centerX - 1, centerY, centerZ) == Block.AIR) airSides++;
            if (level.getBlockIdAt(centerX + 1, centerY, centerZ) == Block.AIR) airSides++;
            if (level.getBlockIdAt(centerX, centerY, centerZ - 1) == Block.AIR) airSides++;
            if (level.getBlockIdAt(centerX, centerY, centerZ + 1) == Block.AIR) airSides++;

            if (solidSides == 3 && airSides == 1) {
                level.setBlockIdAt(centerX, centerY, centerZ, this.liquidId);
                return true;
            }
            return false;
        }
    }

    static class Pumpkin {
        public boolean generate(ChunkManager level, NukkitRandom random,
                                int centerX, int centerY, int centerZ) {
            for (int i = 0; i < 64; i++) {
                int x = centerX + random.nextBoundedInt(8) - random.nextBoundedInt(8);
                int y = centerY + random.nextBoundedInt(4) - random.nextBoundedInt(4);
                int z = centerZ + random.nextBoundedInt(8) - random.nextBoundedInt(8);

                if (level.getBlockIdAt(x, y, z) != Block.AIR) continue;
                if (level.getBlockIdAt(x, y - 1, z) != Block.GRASS) continue;

                level.setBlockIdAt(x, y, z, Block.PUMPKIN);
                level.setBlockDataAt(x, y, z, random.nextBoundedInt(4));
            }
            return true;
        }
    }

    // 三个简化版内部 Populator，统一实现 type.Populator，避免和老核心两套 Populator 接口冲突
    static class OrePopulator extends Populator {
        @Override
        public void populate(ChunkManager level, int chunkX, int chunkZ, NukkitRandom random) {
            int baseX = chunkX << 4;
            int baseZ = chunkZ << 4;

            // 煤炭
            for (int i = 0; i < 20; i++) {
                generateVein(level, random, baseX + random.nextBoundedInt(16), random.nextBoundedInt(128), baseZ + random.nextBoundedInt(16), Block.COAL_ORE, 16);
            }
            // 铁
            for (int i = 0; i < 20; i++) {
                generateVein(level, random, baseX + random.nextBoundedInt(16), random.nextBoundedInt(64), baseZ + random.nextBoundedInt(16), Block.IRON_ORE, 8);
            }
            // 红石
            for (int i = 0; i < 8; i++) {
                generateVein(level, random, baseX + random.nextBoundedInt(16), random.nextBoundedInt(16), baseZ + random.nextBoundedInt(16), Block.REDSTONE_ORE, 7);
            }
            // 青金石
            for (int i = 0; i < 1; i++) {
                generateVein(level, random, baseX + random.nextBoundedInt(16), random.nextBoundedInt(32), baseZ + random.nextBoundedInt(16), Block.LAPIS_ORE, 6);
            }
            // 金
            for (int i = 0; i < 2; i++) {
                generateVein(level, random, baseX + random.nextBoundedInt(16), random.nextBoundedInt(32), baseZ + random.nextBoundedInt(16), Block.GOLD_ORE, 8);
            }
            // 钻石
            for (int i = 0; i < 1; i++) {
                generateVein(level, random, baseX + random.nextBoundedInt(16), random.nextBoundedInt(16), baseZ + random.nextBoundedInt(16), Block.DIAMOND_ORE, 7);
            }
            // 泥土
            for (int i = 0; i < 20; i++) {
                generateVein(level, random, baseX + random.nextBoundedInt(16), random.nextBoundedInt(128), baseZ + random.nextBoundedInt(16), Block.DIRT, 32);
            }
            // 沙砾
            for (int i = 0; i < 10; i++) {
                generateVein(level, random, baseX + random.nextBoundedInt(16), random.nextBoundedInt(128), baseZ + random.nextBoundedInt(16), Block.GRAVEL, 16);
            }
        }

        private void generateVein(ChunkManager level, NukkitRandom random, int x, int y, int z, int blockId, int size) {
            int cx = x, cy = y, cz = z;
            for (int i = 0; i < size; i++) {
                if (level.getBlockIdAt(cx, cy, cz) == Block.STONE) {
                    level.setBlockIdAt(cx, cy, cz, blockId);
                }
                switch (random.nextBoundedInt(6)) {
                    case 0: cx++; break;
                    case 1: cx--; break;
                    case 2: cy++; break;
                    case 3: cy--; break;
                    case 4: cz++; break;
                    case 5: cz--; break;
                }
            }
        }
    }

    static class FlowerPopulator extends Populator {
        @Override
        public void populate(ChunkManager level, int chunkX, int chunkZ, NukkitRandom random) {
            int baseX = chunkX << 4;
            int baseZ = chunkZ << 4;
            for (int i = 0; i < 2; i++) {
                int x = baseX + random.nextBoundedInt(16);
                int z = baseZ + random.nextBoundedInt(16);
                int y = ((Level) level).getHighestBlockAt(x, z);
                if (level.getBlockIdAt(x, y, z) == Block.GRASS && level.getBlockIdAt(x, y + 1, z) == Block.AIR) {
                    level.setBlockIdAt(x, y + 1, z, Block.DANDELION);
                }
            }
        }
    }

    static class GroundCoverPopulator extends Populator {
        @Override
        public void populate(ChunkManager level, int chunkX, int chunkZ, NukkitRandom random) {
            // 简单覆盖，可按需补充草/花
        }
    }
}