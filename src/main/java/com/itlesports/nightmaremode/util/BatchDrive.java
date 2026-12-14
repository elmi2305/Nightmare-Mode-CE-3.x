package com.itlesports.nightmaremode.util;

import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.block.tileEntities.BatchGovernorTileEntity;
import net.minecraft.src.World;

// only four already-loaded horizontal neighbors may claim a machine; competing governors disengage rather than double-count.
public final class BatchDrive {
    private BatchDrive() {}

    public static int dx(int d) {
        return d == 1 ? 1 : d == 3 ? -1 : 0;
    }

    public static int dz(int d) {
        return d == 2 ? 1 : d == 0 ? -1 : 0;
    }

    public static int direction(int face) {
        return switch (face) {
            case 2 -> 2;
            case 3 -> 0;
            case 4 -> 1;
            case 5 -> 3;
            default -> 0;
        };
    }

    public static int front(int dir) {
        return switch (dir & 3) {
            case 0 -> 2;
            case 1 -> 5;
            case 2 -> 3;
            default -> 4;
        };
    }

    public static int claim(World world, int mx, int y, int mz) {
        if (world == null || NMBlocks.batchGovernor == null) return -1;
        int found = -1;
        for (int d = 0; d < 4; d++) {
            int x = mx - dx(d);
            int z = mz - dz(d);
            if (!world.blockExists(x, y, z)
                    || world.getBlockId(x, y, z) != NMBlocks.batchGovernor.blockID
                    || (world.getBlockMetadata(x, y, z) & 3) != d) {
                continue;
            }
            if (found >= 0) return -2;
            found = d;
        }
        return found;
    }

    public static void completed(World world, int x, int y, int z) {
        if (world == null || world.isRemote) return;
        int d = claim(world, x, y, z);
        if (d >= 0 && world.getBlockTileEntity(x - dx(d), y, z - dz(d)) instanceof BatchGovernorTileEntity governor) {
            governor.credit();
        }
    }
}
