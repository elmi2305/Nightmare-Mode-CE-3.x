package com.itlesports.nightmaremode.block.blocks;

import com.itlesports.nightmaremode.block.tileEntities.AlloyForgeTileEntity;
import net.minecraft.src.TileEntity;
import net.minecraft.src.World;

import java.util.Random;

// late-game oven/forge upgrades: deadzone forge (2x speed, 1.5x fuel efficiency) and ender/phase-steel forge (3x speed, 2x fuel efficiency).
public final class AlloyForgeBlock extends BlockHellforge {
    public enum Tier {
        DEADZONE("ifhyDeadzoneForge", 2.0F, 1.5F),
        ENDER("ifhyEnderForge", 3.0F, 2.0F);

        public final String key;
        public final float speedMultiplier;
        public final float fuelEfficiency;

        Tier(String key, float speedMultiplier, float fuelEfficiency) {
            this.key = key;
            this.speedMultiplier = speedMultiplier;
            this.fuelEfficiency = fuelEfficiency;
        }
    }

    public final Tier tier;

    public AlloyForgeBlock(int id, Tier tier) {
        super(id, true);
        this.tier = tier;
        this.setUnlocalizedName(tier.key);
        this.setTextureName("nightmare:" + tier.key);
        this.setHardness(6.0F);
        this.setResistance(15.0F);
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new AlloyForgeTileEntity();
    }

    @Override public int idDropped(int metadata, Random random, int fortune) { return this.blockID; }
    @Override public int quantityDropped(Random random) { return 1; }
}
