package cn.xinyue_neko.multiworld.generator;

import cn.nukkit.block.Block;
import cn.nukkit.level.ChunkManager;
import cn.nukkit.level.format.FullChunk;
import cn.nukkit.level.generator.Generator;
import cn.nukkit.level.generator.noise.Simplex;
import cn.nukkit.math.NukkitRandom;
import cn.nukkit.math.Vector3;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class Diamond extends Generator {

    public ChunkManager level;
    public NukkitRandom random;
    public Simplex noiseBase;

    private int diamondHeight = 64;
    private int structureChance = 1;
    private final Structure structure;

    @Override
    public int getId() {
        return TYPE_FLAT;
    }

    public Diamond() {
        this(new HashMap<>());
    }

    public Diamond(Map<String, Object> options) {
        if (options != null && options.get("diamondHeight") != null) {
            this.diamondHeight = Integer.parseInt(options.get("diamondHeight").toString().trim());
        }
        if (options != null && options.get("structureChance") != null) {
            this.structureChance = Integer.parseInt(options.get("structureChance").toString().trim());
        }

        this.structure = new Structure();
    }

    @Override
    public String getName() {
        return "diamond_land";
    }

    @Override
    public Map<String, Object> getSettings() {
        Map<String, Object> settings = new LinkedHashMap<>();
        settings.put("diamondHeight", this.diamondHeight);
        settings.put("sturctureChance", this.structureChance);
        return settings;
    }

    @Override
    public void init(ChunkManager chunkManager, NukkitRandom nukkitRandom) {
        this.level  = chunkManager;
        this.random = nukkitRandom;

        this.random.setSeed(this.level.getSeed());
        this.noiseBase = new Simplex(this.random, 4, (float) 1 / 4, (float) 1 / 32);
        this.random.setSeed(this.level.getSeed());

        this.structure.setRandom(this.random);
    }

    @Override
    public void generateChunk(int chunkX, int chunkZ) {
        FullChunk chunk = this.level.getChunk(chunkX, chunkZ);

        if (chunk == null) {
            return;
        }

        this.generateBedrockLayer(chunk, chunkX, chunkZ);

        for (int y = 1; y <= this.diamondHeight; y++) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    chunk.setBlockId(x, y, z, Block.DIAMOND_ORE);
                }
            }
        }

        for (int y = this.diamondHeight + 1; y < 256; y++) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    chunk.setBlockId(x, y, z, Block.AIR);
                }
            }
        }

        int biomeId = 1;
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                chunk.setBiomeId(x, z, biomeId);
                chunk.setBiomeColor(x, z, 0, 191, 255); // GRASS Color
            }
        }

    }

    private void  generateBedrockLayer(FullChunk chunk, int chunkX, int chunkZ) {
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int worldX = chunkX * 16 + x;
                int worldZ = chunkZ * 16 + z;

                chunk.setBlockId(x, 0, z, Block.BEDROCK);

                double noiseValue = this.noiseBase.noise2D((float) worldX / 8, (float) worldZ / 8, true);

                if (noiseValue > -0.4) {
                    chunk.setBlockId(x, 1, z, Block.BEDROCK);
                } else {
                    chunk.setBlockId(x, 1, z, Block.DIAMOND_ORE);
                }

                if (noiseValue > 0.1) {
                    chunk.setBlockId(x, 2, z, Block.BEDROCK);
                } else {
                    chunk.setBlockId(x, 2, z, Block.DIAMOND_ORE);
                }
            }
        }
    }

    @Override
    public void populateChunk(int chunkX, int chunkZ) {
        FullChunk chunk = this.level.getChunk(chunkX, chunkZ);

        if (chunk == null) {
            return;
        }

        if (this.random.nextBoundedInt(100) < this.structureChance) {
            this.structure.generateRandomStructure(chunk, chunkX, chunkZ, this.diamondHeight + 1);
        }
    }

    @Override
    public ChunkManager getChunkManager() {
        return this.level;
    }

    @Override
    public Vector3 getSpawn() {
        return new Vector3(0, this.diamondHeight + 1, 0);
    }

    static class Structure {

        private NukkitRandom random;

        public Structure() {
            // Empty
        }

        public void setRandom(NukkitRandom random) {
            this.random = random;
        }

        public void generateRandomStructure(FullChunk chunk, int chunkX, int chunkZ, int baseY) {
            int struType = this.random.nextBoundedInt(3);
            int x = this.random.nextBoundedInt(12) + 2;
            int z = this.random.nextBoundedInt(12) + 2;

            switch (struType) {
                case 0:
                    this.genetateOreCluster(chunk, x, z, baseY);
                    break;
                case 1:
                    this.generateWell(chunk, x, z, baseY);
                    break;
                case 2:
                    this.generateDeadTree(chunk, x, z, baseY);
                    break;
            }
        }

        public void genetateOreCluster(FullChunk chunk, int x, int z, int baseY) {
            int size = 6;
            int layers = 5;

            int[] oreTypes = {
                    Block.IRON_ORE,
                    Block.REDSTONE_ORE,
                    Block.LAPIS_ORE,
                    Block.COAL_ORE,
                    Block.GOLD_ORE
            };

            for (int layer = 0; layer < layers; layer++) {
                int currentSize = size - layer;
                int currentY = baseY + layer;

                for (int dx = 0; dx < currentSize; dx++) {
                    for (int dz = 0; dz < currentSize; dz++) {
                        int oreType = oreTypes[this.random.nextBoundedInt(oreTypes.length)];

                        if (dx == 0 || dx == currentSize - 1 || dz == 0 || dz == currentSize - 1) {
                            chunk.setBlockId(x + dx, currentY, z + dz, oreType);
                        } else {
                            if (this.random.nextBoundedInt(2) == 0) {
                                chunk.setBlockId(x + dx, currentY, z + dz, oreType);
                            }
                        }
                    }
                }
            }

            chunk.setBlockId(x + 2, baseY + layers, z + 2,
                    this.random.nextBoolean() ? Block.DIAMOND_ORE : Block.GOLD_ORE);
        }

        public void generateWell(FullChunk chunk, int x, int z, int baseY) {
            int wellWidth = 4;
            int wellDepth = 15;

            for (int dx = 0; dx < wellWidth; dx++) {
                for (int dz = 0; dz < wellWidth; dz++) {
                    if (dx == 0 || dx == wellWidth - 1 || dz == 0 || dz == wellWidth - 1) {
                        chunk.setBlockId(x + dx, baseY, z + dz, Block.COBBLESTONE);
                    }
                }
            }

            for (int dy = 1; dy <= wellDepth; dy++) {
                for (int dx = 0; dx < wellWidth; dx++) {
                    for (int dz = 0; dz < wellWidth; dz++) {
                        int currentY = baseY - dy;

                        if (dx == 0 || dx == wellWidth - 1 || dz == 0 || dz == wellWidth - 1) {
                            chunk.setBlockId(x + dx, currentY, z + dz, Block.COBBLESTONE);
                        } else {
                            chunk.setBlockId(x + dx, currentY, z + dz, Block.AIR);
                        }
                    }
                }
            }

            int bottomY = baseY - wellDepth;
            int bottomBlock = this.random.nextBoolean() ? Block.WATER : Block.LAVA;

            for (int dx = 1; dx < wellWidth - 1; dx++) {
                for (int dz = 0; dz < wellWidth - 1; dz++) {
                    chunk.setBlockId(x + dx, bottomY, z + dz, bottomBlock);
                }
            }

            for (int dx = 1; dx < wellWidth; dx++) {
                for (int dz = 0; dz < wellWidth; dz++) {
                    if (dx == 0 || dx == wellWidth - 1 || dz == 0 || dz == wellWidth - 1) {
                        chunk.setBlockId(x + dx, baseY + 1, z + dz, Block.COBBLESTONE);
                    }
                }
            }


        }

        public void generateDeadTree(FullChunk chunk, int x, int z, int baseY) {
            int treeHight = this.random.nextBoundedInt(9) + 3;

            for (int dy = 0; dy < treeHight; dy++) {
                chunk.setBlockId(x, baseY + dy, z, Block.WOOD);
            }

            if (treeHight > 2) {
                for (int dy = 1; dy < treeHight; dy++) {
                    if (this.random.nextBoundedInt(3) == 0) {
                        int sx = x + (this.random.nextBoundedInt(9) - 1);
                        int sz = z + (this.random.nextBoundedInt(9) - 1);

                        if ((sx != x || sz != z) &&
                                sx >= 0 && sx < 16 && sz >= 0 && sz < 16
                        ) {
                            chunk.setBlockId(sx, baseY + dy, sz, Block.FENCE);
                        }
                    }
                }
            }
        }

    }

}
