package cn.xinyue_neko.multiworld.generator;

import cn.nukkit.block.*;
import cn.nukkit.level.ChunkManager;
import cn.nukkit.level.format.FullChunk;
import cn.nukkit.level.generator.Generator;
import cn.nukkit.level.generator.noise.Simplex;
import cn.nukkit.level.generator.object.ore.OreType;
import cn.nukkit.level.generator.populator.PopulatorOre;
import cn.nukkit.level.generator.populator.PopulatorCaves;
import cn.nukkit.level.generator.populator.Populator;
import cn.nukkit.math.NukkitMath;
import cn.nukkit.math.NukkitRandom;
import cn.nukkit.math.Vector3;

import java.util.*;

public class Sea extends Generator {

    protected List<Populator> populators = new ArrayList<>();
    protected ChunkManager level;
    protected NukkitRandom random;

    private Simplex noiseDepth;
    private Simplex noiseMain;
    private Simplex noiseDetail;

    public Sea() {
        this(new HashMap<>());
    }

    public Sea(Map<String, Object> options) {
    }

    public int getWaterHeight() {
        return 65;
    }

    @Override
    public Map<String, Object> getSettings() {
        return Collections.emptyMap();
    }

    @Override
    public int getId() {
        return TYPE_INFINITE;
    }

    @Override
    public void init(ChunkManager chunkManager, NukkitRandom nukkitRandom) {
        this.level = chunkManager;
        this.random = nukkitRandom;
        this.random.setSeed(this.level.getSeed());

        this.noiseDepth = new Simplex(this.random, 2, 1/128f, 1/256f);
        this.noiseMain = new Simplex(this.random, 4, 1/64f, 1/128f);
        this.noiseDetail = new Simplex(this.random, 8, 1/32f, 1/64f);

        this.random.setSeed(this.level.getSeed());

        this.populators.add(new PopulatorCaves());

        PopulatorOre ores = new PopulatorOre();
        ores.setOreTypes(new OreType[]{
                new OreType(new BlockOreCoal(), 20, 16, 0, 128),
                new OreType(new BlockOreIron(), 20, 8, 0, 64),
                new OreType(new BlockOreRedstone(), 8, 7, 0, 16),
                new OreType(new BlockOreLapis(), 1, 6, 0, 32),
                new OreType(new BlockOreGold(), 2, 8, 0, 32),
                new OreType(new BlockOreDiamond(), 1, 7, 0, 16),
                new OreType(new BlockDirt(), 20, 32, 0, 128),
                new OreType(new BlockStone(BlockStone.GRANITE), 20, 32, 0, 128),
                new OreType(new BlockStone(BlockStone.DIORITE), 20, 32, 0, 128),
                new OreType(new BlockStone(BlockStone.ANDESITE), 20, 32, 0, 128),
                new OreType(new BlockGravel(), 10, 16, 0, 128),
                new OreType(new BlockGrass(), 20, 32, 66, 128),
        });

        this.populators.add(ores);
    }

    private float calculateHeight(float worldX, float worldZ) {
        double depth = this.noiseDepth.getNoise2D(worldX * 0.007, worldZ * 0.007);
        double main = this.noiseMain.getNoise2D(worldX * 0.06, worldZ * 0.06);
        double detail = this.noiseDetail.getNoise2D(worldX * 0.13, worldZ * 0.13) * 0.3;

        double baseHeight = 50 + depth * 30;
        double variation = 15 + main * 5;
        double noiseValue = (main + detail) * variation + baseHeight;

        if (noiseValue > this.getWaterHeight() - 5) {
            double extra = (noiseValue - (this.getWaterHeight() - 5)) * 1.5;
            noiseValue = this.getWaterHeight() - 5 + extra;
        }

        return (float) NukkitMath.clamp(noiseValue, 1, 127);
    }

    @Override
    public void generateChunk(int chunkX, int chunkZ) {
        this.random.setSeed(0xdeadbeefL ^ ((long) chunkX << 8) ^ chunkZ ^ this.level.getSeed());
        FullChunk chunk = this.level.getChunk(chunkX, chunkZ);

        for (int x = 0; x < 16; ++x) {
            for (int z = 0; z < 16; ++z) {
                chunk.setBiomeId(x, z, 0);
                chunk.setBiomeColor(x, z, 0, 0, 0);
            }
        }

        int baseX = chunkX * 16;
        int baseZ = chunkZ * 16;

        float[][] corners = new float[5][5];
        for (int gx = 0; gx < 5; ++gx) {
            for (int gz = 0; gz < 5; ++gz) {
                int wx = baseX + gx * 4;
                int wz = baseZ + gz * 4;
                corners[gx][gz] = this.calculateHeight(wx, wz);
            }
        }

        int[][] heights = new int[16][16];

        for (int x = 0; x < 16; ++x) {
            for (int z = 0; z < 16; ++z) {
                int gx = x / 4;
                int gz = z / 4;
                double dx = (x % 4) / 4.0;
                double dz = (z % 4) / 4.0;

                double h00 = corners[gx][gz];
                double h10 = corners[gx + 1][gz];
                double h01 = corners[gx][gz + 1];
                double h11 = corners[gx + 1][gz + 1];

                double height = (1 - dx) * (1 - dz) * h00
                        + dx * (1 - dz) * h10
                        + (1 - dx) * dz * h01
                        + dx * dz * h11;

                heights[x][z] = (int) Math.round(height);
            }
        }

        for (int x = 0; x < 16; ++x) {
            for (int z = 0; z < 16; ++z) {
                int surface = heights[x][z];

                chunk.setBlockId(x, 0, z, Block.BEDROCK);
                if (surface > 1) {
                    chunk.setBlockId(x, 1, z, Block.BEDROCK);
                }

                for (int y = 2; y < surface; ++y) {
                    chunk.setBlockId(x, y, z, Block.STONE);
                }

                if (surface >= getWaterHeight() + 3) {
                    if (surface - 2 > 0) chunk.setBlockId(x, surface - 2, z, Block.DIRT);
                    if (surface - 3 > 0) chunk.setBlockId(x, surface - 3, z, Block.DIRT);
                } else if (surface >= getWaterHeight() - 5) {
                    chunk.setBlockId(x, surface - 1, z, Block.SAND);
                    if (surface - 2 > 0) chunk.setBlockId(x, surface - 2, z, Block.SAND);
                    if (surface - 3 > 0) chunk.setBlockId(x, surface - 3, z, Block.GRAVEL);
                    if (surface - 4 > 0) chunk.setBlockId(x, surface - 4, z, Block.GRAVEL);
                } else {
                    chunk.setBlockId(x, surface - 1, z, Block.GRAVEL);
                    if (surface - 2 > 0) chunk.setBlockId(x, surface - 2, z, Block.GRAVEL);
                }

                if (surface < getWaterHeight()) {
                    for (int y = surface; y < getWaterHeight(); ++y) {
                        if (chunk.getBlockId(x, y, z) == Block.AIR) {
                            chunk.setBlockId(x, y, z, Block.WATER);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void populateChunk(int chunkX, int chunkZ) {
        this.random.setSeed(0xdeadbeefL ^ ((long) chunkX << 8) ^ chunkZ ^ this.level.getSeed());

        for (Populator populator: this.populators) {
            populator.populate(this.level, chunkX, chunkZ, this.random);
        }
    }

    @Override
    public Vector3 getSpawn() {
        return new Vector3(127.5, getWaterHeight() + 2, 127.5);
    }

    @Override
    public String getName() {
        return "sea";
    }

    @Override
    public ChunkManager getChunkManager() {
        return this.level;
    }
}
