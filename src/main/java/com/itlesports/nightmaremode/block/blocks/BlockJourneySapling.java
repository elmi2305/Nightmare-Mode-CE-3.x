package com.itlesports.nightmaremode.block.blocks;

import com.itlesports.nightmaremode.util.NMFields;
import com.itlesports.nightmaremode.worldgen.JourneyBiome;
import com.itlesports.nightmaremode.worldgen.JourneyBiomeGeneration;
import net.minecraft.src.BlockFlower;
import net.minecraft.src.World;

import java.util.Random;

public final class BlockJourneySapling extends BlockFlower {
    private final JourneyBiome biome;

    public BlockJourneySapling(int id, String name, JourneyBiome biome) {
        super(id);
        this.biome = biome;
        JourneyBiome.setName(this, name);
    }

    @Override public String getModId() { return NMFields.modID; }

    @Override
    protected boolean canGrowOnBlock(World world, int x, int y, int z) {
        return this.biome.supportsTree(world.getBlockId(x, y, z));
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        super.updateTick(world, x, y, z, random);
        if (!world.isRemote && world.getBlockId(x, y, z) == this.blockID
                && world.getBlockLightValue(x, y + 1, z) >= 9 && random.nextInt(7) == 0) {
            JourneyBiomeGeneration.growTree(world, random, this.biome, x, y, z);
        }
    }
}
