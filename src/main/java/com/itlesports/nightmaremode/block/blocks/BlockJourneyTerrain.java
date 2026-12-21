package com.itlesports.nightmaremode.block.blocks;

import api.block.blocks.FallingFullBlock;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.src.Material;
import net.minecraft.src.World;

import java.util.Random;

public final class BlockJourneyTerrain extends FallingFullBlock {
    private static final int LOOSE = 1;

    public BlockJourneyTerrain(int id, Material material) {
        super(id, material);
    }

    @Override
    public String getModId() {
        return NMFields.modID;
    }

    // worldgen writes zero. every item placement, including old stacks and dispensers, is loose.
    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side,
                             float hitX, float hitY, float hitZ, int metadata) {
        return LOOSE;
    }

    @Override
    public void scheduleCheckForFall(World world, int x, int y, int z) {
        if (world.getBlockMetadata(x, y, z) == LOOSE) super.scheduleCheckForFall(world, x, y, z);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.isRemote || world.getBlockMetadata(x, y, z) != LOOSE) return;
        if (world.checkChunksExist(x - 32, y - 32, z - 32, x + 32, y + 32, z + 32)) {
            super.updateTick(world, x, y, z, random);
        } else if (canFallIntoBlockAtPos(world, x, y - 1, z)) {
            // the base instant fall at chunk borders drops metadata and would solidify the block.
            world.setBlockToAir(x, y, z);
            while (y > 0 && canFallIntoBlockAtPos(world, x, y - 1, z)) --y;
            if (y > 0) world.setBlock(x, y, z, blockID, LOOSE, 3);
        }
    }
}
