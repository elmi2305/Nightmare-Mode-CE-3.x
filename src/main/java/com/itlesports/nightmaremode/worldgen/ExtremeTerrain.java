package com.itlesports.nightmaremode.worldgen;

import java.util.Random;

/**
 * Post-carver, pre-Chunk pass on the in-flight terrain buffers. It cannot visit an adjacent chunk,
 * touch a loaded save, schedule a fluid tick, or advance the provider's shared random stream.
 */
final class ExtremeTerrain {
    static final byte HOT = 1;
    static final byte COLD = 2;
    record Palette(int stone, int coal, int iron, int basalt, int froststone,
                   int vulcanite, int borealite, int vent, int packedIce, int lava) {}

    private ExtremeTerrain() {}

    static boolean eligible(int cellX, int cellZ) {
        // biome-selection cells are pre-zoom; keep the origin neighborhood out of the expedition lottery.
        return cellX < -2 || cellX > 2 || cellZ < -2 || cellZ > 2;
    }

    private static int index(int x, int y, int z) {
        return ((x << 4) + z) * 128 + y;
    }

    private static void place(short[] ids, byte[] meta, int at, int id, int data) {
        ids[at] = (short)id;
        meta[at] = (byte)data;
    }

    static void apply(long seed, int chunkX, int chunkZ, short[] ids, byte[] meta, byte[] columns, Palette p) {
        Random random = new Random(seed ^ chunkX * 341873128712L ^ chunkZ * 132897987541L ^ 0x43DAD0443L);
        // stone is the only replaceable ore host. lateral attempts stop at the biome boundary.
        for (int vein = 0; vein < 11; vein++) {
            int x = 2 + random.nextInt(12);
            int z = 2 + random.nextInt(12);
            byte climate = columns[x + z * 16];
            if (climate == 0) continue;
            int y = 12 + random.nextInt(48);
            boolean exclusive = vein < 3;
            int ore = exclusive ? (climate == HOT ? p.vulcanite : p.borealite) : (vein < 7 ? p.coal : p.iron);
            int remain = exclusive ? 4 : 7;
            for (int attempt = 0; attempt < 21 && remain > 0; attempt++) {
                int dx = x + random.nextInt(5) - 2, dz = z + random.nextInt(5) - 2;
                if (columns[dx + dz * 16] != climate) continue;
                int dy = y + random.nextInt(3) - 1, at = index(dx, dy, dz);
                if (ids[at] != p.stone) continue;
                // the native strata pass only converts bare stone after population.
                place(ids, meta, at, ore, dy <= 24 ? 2 : dy <= 48 ? 1 : 0);
                remain--;
            }
        }
        for (int n = 0; n < 14; n++) {
            int x = 2 + random.nextInt(12), z = 2 + random.nextInt(12);
            byte climate = columns[x + z * 16];
            if (climate == 0) continue;
            int y = 127;
            while (y > 62 && ids[index(x, y, z)] == 0) y--;
            if (y <= 62 || y > 122) continue;
            int surface = index(x, y, z);
            if (climate == COLD && ids[surface] == p.froststone) {
                // windward ice ribs. preserve open water, air pockets and the native froststone substrate.
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        int offset = Math.abs(dx) + Math.abs(dz);
                        if (offset > 1 || columns[x + dx + 16 * (z + dz)] != COLD) continue;
                        int foot = index(x + dx, y, z + dz);
                        if (ids[foot] != p.froststone || ids[foot + 1] != 0) continue;
                        int height = (n % 4 == 0 ? 3 + random.nextInt(3) : 1) - 2 * offset;
                        place(ids, meta, foot, p.packedIce, 0);
                        for (int i = 1; i <= height && ids[foot + i] == 0; i++) place(ids, meta, foot + i, p.packedIce, 0);
                    }
                }
            } else if (climate == HOT && ids[surface] == p.basalt) {
                if (n < 5 && random.nextInt(3) == 0 && enclosed(x, y, z, columns, ids, p)) {
                    // a cross-shaped pool with a one-block sealed collar. never cut a cave roof open.
                    for (int dx = -2; dx <= 2; dx++) {
                        for (int dz = -2; dz <= 2; dz++) {
                            int d = Math.abs(dx) + Math.abs(dz);
                            if (d <= 2) place(ids, meta, index(x + dx, y, z + dz), d < 2 ? p.lava : p.vent, 0);
                        }
                    }
                } else {
                    place(ids, meta, surface, p.vent, 0);
                }
            }
        }
    }

    private static boolean enclosed(int x, int y, int z, byte[] columns, short[] ids, Palette p) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int d = Math.abs(dx) + Math.abs(dz);
                if (d > 2) continue;
                int at = index(x + dx, y, z + dz);
                if (columns[x + dx + 16 * (z + dz)] != HOT || ids[at] != p.basalt) return false;
                if (d < 2 && (ids[at + 1] != 0 || ids[at - 1] != p.basalt && ids[at - 1] != p.stone)) return false;
            }
        }
        return true;
    }
}
