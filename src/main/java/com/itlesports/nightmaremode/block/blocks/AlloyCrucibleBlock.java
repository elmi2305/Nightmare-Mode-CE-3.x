package com.itlesports.nightmaremode.block.blocks;

import btw.block.blocks.CrucibleBlock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.IconRegister;

public final class AlloyCrucibleBlock extends CrucibleBlock {
    public enum Tier {
        SOULFORGED("ifhySoulforgedCrucible", 1.65F),
        ENDER("ifhyEnderCrucible", 2.4F);

        public final String key;
        public final float speedMultiplier;

        Tier(String key, float speedMultiplier) {
            this.key = key;
            this.speedMultiplier = speedMultiplier;
        }
    }

    public final Tier tier;

    public AlloyCrucibleBlock(int id, Tier tier) {
        super(id);
        this.tier = tier;
        this.setUnlocalizedName(tier.key);
        this.setTextureName("nightmare:" + tier.key);
        this.setHardness(4.5F);
        this.setResistance(10.0F);
    }

    public int requiredWork(int normalWork) {
        return Math.max(1, Math.round(normalWork / this.tier.speedMultiplier));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        super.registerIcons(register);
        String key = getTextureName();
        blockIcon = register.registerIcon(key);
        iconWideBandBySideArray[0] = iconCenterColumnBySideArray[0] = iconInteriorBySideArray[0] = register.registerIcon(key + "Bottom");
        iconInteriorBySideArray[1] = iconCenterColumnBySideArray[1] = register.registerIcon(key + "Top");
        iconWideBandBySideArray[1] = register.registerIcon(key + "TopBand");
        for (int side = 2; side < 6; side++) {
            iconWideBandBySideArray[side] = iconCenterColumnBySideArray[side] = iconInteriorBySideArray[side] = blockIcon;
        }
    }
}
