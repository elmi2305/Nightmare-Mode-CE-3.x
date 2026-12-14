package com.itlesports.nightmaremode.block.blocks;

import net.minecraft.src.World;

import java.util.Random;

// alloy-tiered cisterns scaling speed, heat reserve, drain pollution, and rare-ore failure reduction.
public final class AlloyCisternBlock extends CisternBlock {
    public enum Tier {
        PLATINUM("ifhyPlatinumCistern", 7, 30, 0.65F, 0.02F),
        REFINED_DIAMOND("ifhyRefinedDiamondCistern", 10, 45, 0.50F, 0.03F),
        BLOOD("ifhyBloodCistern", 14, 60, 0.35F, 0.04F),
        STEEL("ifhySteelCistern", 19, 80, 0.20F, 0.05F),
        PHASE_STEEL("ifhyPhaseSteelCistern", 26, 100, 0.10F, 0.06F);

        public final String key;
        public final int bonusWorkPer20; // added to fractionalWork/20 each tick (+7 => 1.35x, +26 => 2.3x)
        public final int heatReserveTicks;
        public final float drainPollutionFactor;
        public final float failureReduction;

        Tier(String key, int bonusWorkPer20, int heatReserveTicks, float drainPollutionFactor, float failureReduction) {
            this.key = key;
            this.bonusWorkPer20 = bonusWorkPer20;
            this.heatReserveTicks = heatReserveTicks;
            this.drainPollutionFactor = drainPollutionFactor;
            this.failureReduction = failureReduction;
        }
    }

    public final Tier tier;

    public AlloyCisternBlock(int id, Tier tier) {
        super(id);
        this.tier = tier;
        this.setUnlocalizedName(tier.key);
        this.setTextureName("nightmare:" + tier.key);
        this.setPicksEffectiveOn();
    }

    @Override public int idDropped(int meta, Random random, int fortune) { return this.blockID; }
    @Override public int idPicked(World world, int x, int y, int z) { return this.blockID; }

    @Override
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public void registerIcons(net.minecraft.src.IconRegister register) {
        String base = "nightmare:" + this.tier.key;
        this.innerIcon = register.registerIcon(base + "_inner");
        this.topIcon = register.registerIcon(base + "_top");
        this.bottomIcon = register.registerIcon(base + "_bottom");
        this.blockIcon = register.registerIcon(base + "_side");
    }
}
