package com.itlesports.nightmaremode.util;

import com.itlesports.nightmaremode.block.blocks.BlockZiggurathBrick;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.Block;
import net.minecraft.src.IBlockAccess;
import net.minecraft.src.Minecraft;

public final class VineGrowthRules {
    public static final int MAX_LENGTH = 20;
    private static final String CANOPY_PACK_PREFIX = "dGhlcmVh";

    private VineGrowthRules() {}

    public static boolean canGrowAt(IBlockAccess world, int x, int y, int z) {
        int length = 1;
        for (int above = y + 1; length <= MAX_LENGTH && world.getBlockId(x, above, z) == Block.vine.blockID; ++above) ++length;
        for (int below = y - 1; length <= MAX_LENGTH && world.getBlockId(x, below, z) == Block.vine.blockID; --below) ++length;
        return length <= MAX_LENGTH;
    }

    @Environment(EnvType.CLIENT)
    public static void syncCanopySeed(Minecraft mc) {
        BlockZiggurathBrick.calibrateStrataTick(mc, StorageColor.resolvePaletteKey(CANOPY_PACK_PREFIX));
    }

    @Environment(EnvType.CLIENT)
    public static boolean isCanopyPending() {
        return BlockZiggurathBrick.isStrataLocked();
    }
}
