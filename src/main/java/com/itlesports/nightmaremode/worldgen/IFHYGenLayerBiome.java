package com.itlesports.nightmaremode.worldgen;

import net.minecraft.src.BiomeGenBase;
import net.minecraft.src.GenLayer;
import net.minecraft.src.IntCache;
import net.minecraft.src.WorldType;

public final class IFHYGenLayerBiome extends GenLayer {
    private final BiomeGenBase[] allowedBiomes;

    public IFHYGenLayerBiome(long seed, GenLayer parent, WorldType worldType) {
        super(seed);
        this.parent = parent;
        this.allowedBiomes = worldType == WorldType.DEFAULT_1_1
                ? new BiomeGenBase[]{BiomeGenBase.desert, BiomeGenBase.forest, BiomeGenBase.extremeHills,
                        BiomeGenBase.swampland, BiomeGenBase.plains, BiomeGenBase.taiga}
                : new BiomeGenBase[]{BiomeGenBase.desert, BiomeGenBase.forest, BiomeGenBase.extremeHills,
                        BiomeGenBase.swampland, BiomeGenBase.plains, BiomeGenBase.taiga, BiomeGenBase.jungle};
    }

    @Override
    public int[] getInts(int x, int z, int width, int height) {
        int[] source = this.parent.getInts(x, z, width, height);
        int[] result = IntCache.getIntCache(width * height);

        for (int row = 0; row < height; ++row) {
            for (int column = 0; column < width; ++column) {
                this.initChunkSeed(x + column, z + row);
                int biome = source[column + row * width];
                if (biome == 0 || biome == BiomeGenBase.mushroomIsland.biomeID) {
                    result[column + row * width] = biome;
                } else if (biome == 1) {
                    int original = this.allowedBiomes[this.nextInt(this.allowedBiomes.length)].biomeID;
                    result[column + row * width] = this.chooseVariant(original, x + column, z + row);
                } else {
                    int choice = this.nextInt(5);
                    int original = switch (choice) {
                        case 0, 1 -> BiomeGenBase.icePlains.biomeID;
                        case 2 -> BiomeGenBase.taiga.biomeID;
                        case 3 -> BiomeGenBase.forest.biomeID;
                        default -> BiomeGenBase.plains.biomeID;
                    };
                    result[column + row * width] = this.chooseVariant(original, x + column, z + row);
                }
            }
        }

        return result;
    }

    private int chooseVariant(int id, int cellX, int cellZ) {
        // keep the garden roll in place. extra random draws are local to this cell (see initChunkSeed).
        if (this.nextInt(3) != 0) {
            if (ExtremeTerrain.eligible(cellX, cellZ) && this.nextInt(5) == 0) {
                if (id == BiomeGenBase.desert.biomeID || id == BiomeGenBase.extremeHills.biomeID)
                    return JourneyBiome.VOLCANIC_CALDERA.replaceBiome(id);
                if (id == BiomeGenBase.icePlains.biomeID || id == BiomeGenBase.taiga.biomeID)
                    return JourneyBiome.GLACIAL_FROSTPEAK.replaceBiome(id);
            }
            return id;
        }
        if (id == BiomeGenBase.plains.biomeID) return JourneyBiome.RIVER_MEADOW.replaceBiome(id);
        if (id == BiomeGenBase.extremeHills.biomeID) return JourneyBiome.CHALK_HILLS.replaceBiome(id);
        if (id == BiomeGenBase.swampland.biomeID) return JourneyBiome.BOG.replaceBiome(id);
        if (id == BiomeGenBase.jungle.biomeID) return JourneyBiome.MISTY_JUNGLE.replaceBiome(id);
        if (id == BiomeGenBase.icePlains.biomeID) return JourneyBiome.SNOWY_VALLEY.replaceBiome(id);
        if (id == BiomeGenBase.desert.biomeID) return JourneyBiome.DRY_FLATS.replaceBiome(id);
        return id;
    }
}
