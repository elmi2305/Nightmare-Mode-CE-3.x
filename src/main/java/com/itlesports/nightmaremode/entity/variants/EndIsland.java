package com.itlesports.nightmaremode.entity.variants;

import net.minecraft.src.Block;
import net.minecraft.src.MathHelper;
import net.minecraft.src.World;

final class EndIsland {
    private EndIsland() {}

    static boolean floor(World world, double x, double y, double z) {
        return stone(world, MathHelper.floor_double(x), MathHelper.floor_double(y - 0.05), MathHelper.floor_double(z));
    }

    static boolean stone(World world, int x, int y, int z) {
        if (!world.blockExists(x, y, z)) return false;
        int id = world.getBlockId(x, y, z);
        return id == Block.whiteStone.blockID || id == Block.obsidian.blockID;
    }
}
