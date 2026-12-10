package com.itlesports.nightmaremode.worldgen;

import com.itlesports.nightmaremode.agriculture.ChunkAttributeManager;
import com.itlesports.nightmaremode.agriculture.ChunkAttributes;
import com.itlesports.nightmaremode.agriculture.JourneyFlower;
import com.itlesports.nightmaremode.block.blocks.BlockJourneyFlower;
import net.minecraft.src.BiomeGenBase;
import net.minecraft.src.Chunk;
import net.minecraft.src.ChunkCoordIntPair;
import net.minecraft.src.Material;
import net.minecraft.src.World;

import java.util.Random;

public final class JourneyFlowerGeneration {
    private static final int OUTER_PLANT_GENERATION = 2;

    private JourneyFlowerGeneration() {}

    public static void overworld(World world, int chunkX, int chunkZ) {
        if (world.provider.dimensionId != 0 || OverworldTierHelper.getRegion(world, chunkX + 8, chunkZ + 8)
                != OverworldTierHelper.Region.INNER) return;
        Random random = new Random(world.getSeed() ^ (long)chunkX * 341873128712L ^ (long)chunkZ * 132897987541L);
        int x = chunkX + 3 + random.nextInt(10);
        int z = chunkZ + 3 + random.nextInt(10);
        int y = world.getTopSolidOrLiquidBlock(x, z);
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        JourneyFlower flower = null;
        if (biome == BiomeGenBase.swampland) flower = JourneyFlower.BOG_FLOWER;
        else if (biome == BiomeGenBase.river || nearWater(world, x, y, z)) flower = JourneyFlower.WATERLEAF;
        else if (biome == BiomeGenBase.plains || biome == BiomeGenBase.extremeHills) flower = JourneyFlower.WHITEBELL;
        if (flower == null || random.nextInt(3) != 0) return;
        for (int i = 0; i < 9; i++) {
            int flowerX = x + random.nextInt(7) - 3;
            int flowerZ = z + random.nextInt(7) - 3;
            int flowerY = world.getTopSolidOrLiquidBlock(flowerX, flowerZ);
            plant(world, flower, flowerX, flowerY, flowerZ);
        }
    }

    private static boolean nearWater(World world, int x, int y, int z) {
        if (y <= 0) return false;
        return world.getBlockMaterial(x + 3, y - 1, z) == Material.water
                || world.getBlockMaterial(x - 3, y - 1, z) == Material.water
                || world.getBlockMaterial(x, y - 1, z + 3) == Material.water
                || world.getBlockMaterial(x, y - 1, z - 3) == Material.water;
    }

    public static void populateOuterPlants(World world) {
        for (ChunkCoordIntPair coords : world.getActiveChunksCoordsList()) {
            int x = coords.chunkXPos * 16;
            int z = coords.chunkZPos * 16;
            OverworldTierHelper.Region region = OverworldTierHelper.getRegion(world, x + 8, z + 8);
            JourneyFlower flower = outerFlower(region);
            if (flower == null || !world.isChunkActive(coords.chunkXPos, coords.chunkZPos)) continue;
            Chunk chunk = world.getChunkFromChunkCoords(coords.chunkXPos, coords.chunkZPos);
            if (!chunk.isTerrainPopulated) continue;
            ChunkAttributes attributes = ChunkAttributeManager.get(chunk);
            if (attributes.getOuterPlantGeneration() >= OUTER_PLANT_GENERATION) continue;
            placeOuterPatch(world, x, z, region, flower);
            attributes.setOuterPlantGeneration(OUTER_PLANT_GENERATION);
            chunk.setChunkModified();
        }
    }

    private static JourneyFlower outerFlower(OverworldTierHelper.Region region) {
        return switch (region) {
            case DEADZONE -> JourneyFlower.DARK_MUSHROOM;
            case CRUEL_DESERT -> JourneyFlower.SUN_GRASS;
            case GREAT_VOID -> JourneyFlower.CLIFF_MOSS;
            case LOST_OCEAN -> JourneyFlower.DEEP_KELP;
            case FROZEN_WASTES -> JourneyFlower.FROST_FLOWER;
            default -> null;
        };
    }

    private static void placeOuterPatch(World world, int baseX, int baseZ, OverworldTierHelper.Region region,
                                        JourneyFlower flower) {
        Random random = new Random(world.getSeed() ^ (long)baseX * 198491317L ^ (long)baseZ * 6542989L);
        if (flower != JourneyFlower.CLIFF_MOSS && random.nextInt(2) != 0) return;
        for (int attempt = 0; attempt < 24; ++attempt) {
            int x = baseX + 2 + random.nextInt(12);
            int z = baseZ + 2 + random.nextInt(12);
            if (!plantOuter(world, region, flower, x, z)) continue;
            for (int neighbor = 0; neighbor < 7; ++neighbor) {
                plantOuter(world, region, flower, x + random.nextInt(5) - 2, z + random.nextInt(5) - 2);
            }
            return;
        }
    }

    private static boolean plantOuter(World world, OverworldTierHelper.Region region, JourneyFlower flower, int x, int z) {
        if (OverworldTierHelper.getRegion(world, x, z) != region) return false;
        // in this version the height lookup ignores water, so it gives the first block above the seabed.
        return plant(world, flower, x, world.getTopSolidOrLiquidBlock(x, z), z);
    }

    public static void nether(World world, int baseX, int baseZ) {
        Random random = new Random(world.getSeed() ^ (long)baseX * 34212283L ^ (long)baseZ * 123412749L);
        int x = baseX + 3 + random.nextInt(10);
        int z = baseZ + 3 + random.nextInt(10);
        int tier = NetherTierHelper.getTier(world, x, z);
        JourneyFlower flower = tier >= 3 ? JourneyFlower.ASH_FERN
                : tier == 2 ? JourneyFlower.EMBER_FLOWER : JourneyFlower.ASHROOT;
        if (tier >= 2 && random.nextInt(3) != 0) return;
        for (int i = 0; i < 8; i++) {
            int flowerX = x + random.nextInt(7) - 3;
            int flowerZ = z + random.nextInt(7) - 3;
            for (int y = 34 + random.nextInt(47); y >= 33; --y) {
                if (plant(world, flower, flowerX, y, flowerZ)) break;
            }
        }
    }

    private static boolean plant(World world, JourneyFlower flower, int x, int y, int z) {
        return flower.block.canGenerate(world, x, y, z)
                && world.setBlock(x, y, z, flower.block.blockID, BlockJourneyFlower.WILD, 2);
    }
}
