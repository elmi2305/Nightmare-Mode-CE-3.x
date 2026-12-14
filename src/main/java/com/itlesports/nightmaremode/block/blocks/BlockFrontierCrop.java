package com.itlesports.nightmaremode.block.blocks;

import api.block.blocks.CropsBlock;
import api.block.util.Flammability;
import com.itlesports.nightmaremode.block.NMBlocks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

import java.util.Random;
import java.util.function.Supplier;

public final class BlockFrontierCrop extends CropsBlock {
    private final String name;
    private final int dimension;
    private final Supplier<Block> soil;
    private final Supplier<Item> seed, harvest;
    @Environment(EnvType.CLIENT) private Icon[] stages;

    public BlockFrontierCrop(int id, String name, int dimension, Supplier<Block> soil,
                             Supplier<Item> seed, Supplier<Item> harvest) {
        super(id);
        this.name = name;
        this.dimension = dimension;
        this.soil = soil;
        this.seed = seed;
        this.harvest = harvest;
        setUnlocalizedName(name);
        if (dimension == -1) setFireProperties(Flammability.NONE);
    }

    @Override protected boolean canGrowOnBlock(World world, int x, int y, int z) {
        return CropHabitat.accepts(dimension, world.provider.dimensionId, x, z)
                && world.getBlockId(x, y, z) == soil.get().blockID;
    }

    @Override public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.isRemote || !updateIfBlockStays(world, x, y, z) || isFullyGrown(world, x, y, z)) return;
        if (soil.get() == NMBlocks.fertileNetherrack) {
            // the bulb grows in dry soil; use normal growth increments to preserve soil costs and pollution checks
            if (random.nextFloat() < getBaseGrowthChance(world, x, y, z)) incrementGrowthLevel(world, x, y, z);
        } else attemptToGrow(world, x, y, z, random);
    }

    @Override public float getBaseGrowthChance(World world, int x, int y, int z) { return 0.12F; }
    @Override protected boolean canGrowAtCurrentLightLevel(World world, int x, int y, int z) { return true; }
    @Override protected int getLightLevelForGrowth() { return 0; }
    @Override protected int getCropItemID() { return harvest.get().itemID; }
    @Override protected int getSeedItemID() { return seed.get().itemID; }
    @Override public int quantityDropped(Random random) { return 1 + random.nextInt(2); }

    @Override public void dropSeeds(World world, int x, int y, int z, int metadata) {
        if (!world.isRemote && isFullyGrown(metadata)) {
            dropBlockAsItem_do(world, x, y, z, new ItemStack(seed.get(), 1 + world.rand.nextInt(2)));
        }
    }

    @Override @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister registry) {
        stages = new Icon[8];
        for (int i = 0; i < 8; i++) stages[i] = registry.registerIcon("nightmare:" + name + "_stage_" + i);
        blockIcon = stages[7];
    }

    @Override @Environment(EnvType.CLIENT)
    public Icon getIcon(int side, int metadata) { return stages[metadata & 7]; }
}
