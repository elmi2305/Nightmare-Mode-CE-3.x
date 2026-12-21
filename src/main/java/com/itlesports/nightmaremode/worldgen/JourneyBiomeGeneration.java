package com.itlesports.nightmaremode.worldgen;

import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.block.blocks.BlockJourneyFlower;
import net.minecraft.src.BiomeGenBase;
import net.minecraft.src.Block;
import net.minecraft.src.World;
import net.minecraft.src.WorldGenMinable;

import java.util.Random;

public final class JourneyBiomeGeneration {
    private JourneyBiomeGeneration() {}

    public static void blendSurface(int chunkX, int chunkZ, short[] blocks, byte[] metadata,
                                    BiomeGenBase[] biomes) {
        for (int z = 0; z < 16; ++z) {
            for (int x = 0; x < 16; ++x) {
                JourneyBiome biome = JourneyBiome.at(biomes[x + z * 16]);
                if (biome == null || biome.isExtreme()) continue;
                int worldX = chunkX * 16 + x;
                int worldZ = chunkZ * 16 + z;
                long patch = mix((worldX >> 2) * 341873128712L ^ (worldZ >> 2) * 132897987541L);
                long fleck = mix(worldX * 198491317L ^ worldZ * 6542989L);
                boolean commonSurface = patch >>> 62 == 0;
                if (commonSurface == (fleck >>> 60 == 0)) continue;
                int base = (x * 16 + z) * 128;
                for (int y = 127; y >= 62; --y) {
                    int index = base + y;
                    if (blocks[index] == 0) continue;
                    if (blocks[index] == biome.terrain.blockID) {
                        boolean dry = biome == JourneyBiome.DRY_FLATS;
                        blocks[index] = (short)(dry ? Block.sand.blockID : Block.grass.blockID);
                        metadata[index] = 0;
                        if (blocks[index - 1] == biome.terrain.blockID) {
                            blocks[index - 1] = (short)(dry ? Block.sand.blockID : Block.dirt.blockID);
                            metadata[index - 1] = 0;
                        }
                    }
                    break;
                }
            }
        }
    }

    public static void expeditionTerrain(World world, int chunkX, int chunkZ, short[] blocks, byte[] metadata,
                                         BiomeGenBase[] biomes) {
        if (world == null || world.provider.dimensionId != 0 || biomes == null) return;
        byte[] columns = null;
        for (int i = 0; i < 256; i++) {
            JourneyBiome biome = JourneyBiome.at(biomes[i]);
            if (biome == null || !biome.isExtreme()) continue;
            OverworldTierHelper.Region region = OverworldTierHelper.getRegion(world, chunkX * 16 + (i & 15),
                    chunkZ * 16 + (i >> 4));
            if (region != OverworldTierHelper.Region.INNER && region != OverworldTierHelper.Region.BEYOND) continue;
            if (columns == null) columns = new byte[256];
            columns[i] = biome == JourneyBiome.VOLCANIC_CALDERA ? ExtremeTerrain.HOT : ExtremeTerrain.COLD;
        }
        if (columns == null) return;
        ExtremeTerrain.apply(world.getSeed(), chunkX, chunkZ, blocks, metadata, columns,
                new ExtremeTerrain.Palette(Block.stone.blockID, Block.oreCoal.blockID, Block.oreIron.blockID,
                        JourneyBiome.VOLCANIC_CALDERA.terrain.blockID, JourneyBiome.GLACIAL_FROSTPEAK.terrain.blockID,
                        NMBlocks.vulcaniteOre.blockID, NMBlocks.borealiteOre.blockID,
                        NMBlocks.charredVent.blockID, NMBlocks.packedGlacialIce.blockID, Block.lavaStill.blockID));
    }

    // vanilla already decorates inner biomes. only add exposed ore there.
    public static void generateOres(World world, int chunkX, int chunkZ, boolean exposed) {
        int x = chunkX * 16;
        int z = chunkZ * 16;
        Random random = new Random(world.getSeed() ^ chunkX * 341873128712L ^ chunkZ * 132897987541L ^ 0x4F524553L);
        veins(world, random, x, z, exposed, Block.oreCoal, 16, 20, 128);
        veins(world, random, x, z, exposed, Block.oreIron, 8, 20, 64);
        veins(world, random, x, z, exposed, Block.oreGold, 8, 2, 32);
        veins(world, random, x, z, exposed, Block.oreRedstone, 7, 8, 16);
        veins(world, random, x, z, exposed, Block.oreDiamond, 7, 1, 16);
        veins(world, random, x, z, exposed, Block.oreLapis, 6, 1, 32);
    }

    private static void veins(World world, Random random, int x, int z, boolean exposed,
                              Block ore, int size, int attempts, int height) {
        WorldGenMinable generator = new WorldGenMinable(ore.blockID, size);
        if (exposed) generator.setNeedsAirExposure();
        for (int i = 0; i < attempts; i++) {
            int y = ore == Block.oreLapis ? random.nextInt(16) + random.nextInt(16) : random.nextInt(height);
            generator.generate(world, random, x + random.nextInt(16), y, z + random.nextInt(16));
        }
    }

    public static void decorate(World world, int chunkX, int chunkZ) {
        if (world.provider.dimensionId != 0) return;
        Random random = new Random(world.getSeed() ^ chunkX * 341873128712L ^ chunkZ * 132897987541L ^ 6481710691L);
        int baseX = chunkX * 16;
        int baseZ = chunkZ * 16;
        for (int attempt = 0; attempt < 9; ++attempt) {
            int x = baseX + 3 + random.nextInt(10);
            int z = baseZ + 3 + random.nextInt(10);
            JourneyBiome biome = JourneyBiome.at(world.getBiomeGenForCoords(x, z));
            if (biome == null || attempt >= biome.treesPerChunk) continue;
            growTree(world, random, biome, x, world.getTopSolidOrLiquidBlock(x, z), z);
        }

        JourneyBiome center = JourneyBiome.at(world.getBiomeGenForCoords(baseX + 8, baseZ + 8));
        if (center != null) generateOres(world, chunkX, chunkZ, true);
        if (center == JourneyBiome.CHALK_HILLS) {
            generatePlatinum(world, random, baseX, baseZ);
        }

        for (int patch = 0; patch < 2; ++patch) {
            int x = baseX + 3 + random.nextInt(10);
            int z = baseZ + 3 + random.nextInt(10);
            JourneyBiome biome = JourneyBiome.at(world.getBiomeGenForCoords(x, z));
            if (biome == null) continue;
            for (int attempt = 0; attempt < 5; ++attempt) {
                int flowerX = x + random.nextInt(7) - 3;
                int flowerZ = z + random.nextInt(7) - 3;
                if (JourneyBiome.at(world.getBiomeGenForCoords(flowerX, flowerZ)) != biome) continue;
                int y = world.getTopSolidOrLiquidBlock(flowerX, flowerZ);
                BlockJourneyFlower flower = biome.wildFlower.block;
                if (flower.canGenerate(world, flowerX, y, flowerZ)) {
                    world.setBlock(flowerX, y, flowerZ, flower.blockID, BlockJourneyFlower.WILD, 2);
                }
            }
        }
    }

    private static void generatePlatinum(World world, Random random, int baseX, int baseZ) {
        for (int vein = 0; vein < 2; ++vein) {
            int x = baseX + 3 + random.nextInt(10);
            int y = 12 + random.nextInt(35);
            int z = baseZ + 3 + random.nextInt(10);
            int placed = 0;
            for (int attempt = 0; attempt < 18 && placed < 5; ++attempt) {
                int oreX = x + random.nextInt(5) - 2;
                int oreY = y + random.nextInt(3) - 1;
                int oreZ = z + random.nextInt(5) - 2;
                if (world.getBlockId(oreX, oreY, oreZ) == Block.stone.blockID
                        && world.setBlock(oreX, oreY, oreZ, NMBlocks.platinumOre.blockID, 0, 2)) {
                    ++placed;
                }
            }
        }
    }

    public static boolean growTree(World world, Random random, JourneyBiome biome, int x, int y, int z) {
        if (y < 1 || !biome.supportsTree(world.getBlockId(x, y - 1, z))) return false;
        int height = biome.trunkHeight + random.nextInt(3);
        int crownY = y + height - 2;
        if (crownY + biome.crown.length >= 128
                || !world.checkChunksExist(x - 3, y, z - 3, x + 3, crownY + biome.crown.length, z + 3)) {
            return false;
        }
        for (int dy = 0; dy < height; ++dy) {
            int blockId = world.getBlockId(x, y + dy, z);
            if (blockId != 0 && !(dy == 0 && (blockId == biome.sapling.blockID || blockId == Block.snow.blockID))) {
                return false;
            }
        }
        for (int layer = 0; layer < biome.crown.length; ++layer) {
            if (world.getBlockId(x, crownY + layer, z) != 0) return false;
        }

        for (int dy = 0; dy < height; ++dy) {
            int metadata = biome.baseWood() | (dy == 0 ? 12 : 0);
            world.setBlock(x, y + dy, z, biome.log.blockID, metadata, 2);
        }
        for (int layer = 0; layer < biome.crown.length; ++layer) {
            int radius = biome.crown[layer];
            for (int dx = -radius; dx <= radius; ++dx) {
                for (int dz = -radius; dz <= radius; ++dz) {
                    if (!crownIncludes(biome, radius, dx, dz)) continue;
                    if (world.isAirBlock(x + dx, crownY + layer, z + dz)) {
                        world.setBlock(x + dx, crownY + layer, z + dz, biome.leaves.blockID, 0, 2);
                    }
                }
            }
        }
        return true;
    }

    private static boolean crownIncludes(JourneyBiome biome, int radius, int x, int z) {
        if (biome == JourneyBiome.DRY_FLATS) {
            return x == 0 || z == 0 || Math.abs(x) == Math.abs(z) && Math.abs(x) < radius;
        }
        if (biome == JourneyBiome.SNOWY_VALLEY || biome == JourneyBiome.GLACIAL_FROSTPEAK)
            return Math.abs(x) + Math.abs(z) <= radius;
        return x * x + z * z <= radius * radius + radius;
    }

    private static long mix(long seed) {
        seed = (seed ^ (seed >>> 33)) * 0xff51afd7ed558ccdL;
        return seed ^ (seed >>> 33);
    }
}
