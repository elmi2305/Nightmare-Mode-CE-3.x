package com.itlesports.nightmaremode.block.blocks;

import com.itlesports.nightmaremode.block.tileEntities.AlloyForgeTileEntity;
import net.minecraft.src.TileEntity;
import net.minecraft.src.World;

public final class AlloyForgeBlock extends BlockTungstenForge {
    public enum Tier {
        DEADZONE("ifhyDeadzoneForge", 2.0F, 1.5F),
        ENDER("ifhyEnderForge", 3.0F, 0.0F);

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
        super(id);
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
}
