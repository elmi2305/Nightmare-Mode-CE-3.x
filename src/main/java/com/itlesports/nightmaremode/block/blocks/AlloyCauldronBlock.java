package com.itlesports.nightmaremode.block.blocks;

import btw.block.blocks.CauldronBlock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.IconRegister;

public final class AlloyCauldronBlock extends CauldronBlock {
    public enum Tier {
        CORESTEEL("ifhyCoresteelCauldron", 1.4F),
        SOULFORGED("ifhySoulforgedCauldron", 2.0F),
        PHASE_STEEL("ifhyPhaseSteelCauldron", 2.75F);

        public final String key;
        public final float speedMultiplier;

        Tier(String key, float speedMultiplier) {
            this.key = key;
            this.speedMultiplier = speedMultiplier;
        }
    }

    public final Tier tier;

    public AlloyCauldronBlock(int id, Tier tier) {
        super(id);
        this.tier = tier;
        this.setUnlocalizedName(tier.key);
        this.setTextureName("nightmare:" + tier.key);
        this.setPicksEffectiveOn();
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
