package com.itlesports.nightmaremode.block.blocks;

import btw.block.blocks.SawBlock;

// platinum (lower stress, cleaner, faster) and diamond (high stress, much faster, same pollution) saws.
public final class AlloySawBlock extends SawBlock {
    public enum Tier {
        PLATINUM("ifhyPlatinumSaw", 90.0F, 38, 2.0F, 15.0F),
        DIAMOND("ifhyDiamondSaw", 60.0F, 56, 6.0F, 45.0F);

        public final String key;
        public final float cutTicks;
        public final int stress;
        public final float blockPollution;
        public final float killPollution;

        Tier(String key, float cutTicks, int stress, float blockPollution, float killPollution) {
            this.key = key;
            this.cutTicks = cutTicks;
            this.stress = stress;
            this.blockPollution = blockPollution;
            this.killPollution = killPollution;
        }
    }

    public final Tier tier;

    public AlloySawBlock(int id, Tier tier) {
        super(id);
        this.tier = tier;
        this.setUnlocalizedName(tier.key);
        this.setTextureName("nightmare:" + tier.key);
    }
}
