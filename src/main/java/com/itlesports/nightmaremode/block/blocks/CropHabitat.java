package com.itlesports.nightmaremode.block.blocks;

final class CropHabitat {
    private CropHabitat() {}

    static boolean accepts(int expected, int actual, int x, int z) {
        return expected == actual && (actual == -1 || actual == 1 && (long)x * x + (long)z * z >= 1_000_000L);
    }
}
