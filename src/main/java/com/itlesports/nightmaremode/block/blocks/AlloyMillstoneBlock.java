package com.itlesports.nightmaremode.block.blocks;

import com.itlesports.nightmaremode.mixin.blocks.MillstoneBlockAccessor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.Icon;
import net.minecraft.src.IconRegister;

public final class AlloyMillstoneBlock extends BlockObsidianMillstone {
    public enum Tier {
        PLATINUM("ifhyPlatinumMillstone", 480, 0.20F, 36),
        REFINED_PRISMATIC("ifhyRefinedPrismaticMillstone", 320, 0.10F, 40),
        ENDER("ifhyEnderMillstone", 200, 0.0F, 44);

        public final String key;
        public final int baseTicks;
        public final float pollutionFactor;
        public final int stress;

        Tier(String key, int baseTicks, float pollutionFactor, int stress) {
            this.key = key;
            this.baseTicks = baseTicks;
            this.pollutionFactor = pollutionFactor;
            this.stress = stress;
        }
    }

    public final Tier tier;

    public AlloyMillstoneBlock(int id, Tier tier) {
        super(id);
        this.tier = tier;
        this.setUnlocalizedName(tier.key);
        this.setTextureName("nightmare:" + tier.key);
    }

    public int baseTicks() { return this.tier.baseTicks; }
    public float pollutionFactor() { return this.tier.pollutionFactor; }
    public int stress() { return this.tier.stress; }

    @Override
    @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        String base = "nightmare:" + this.tier.key;
        Icon[] off = new Icon[6];
        Icon[] offFull = new Icon[6];
        Icon[] on = new Icon[6];
        Icon[] onFull = new Icon[6];

        this.blockIcon = register.registerIcon(base);
        offFull[0] = off[0] = register.registerIcon(base + "Bottom");
        offFull[1] = off[1] = register.registerIcon(base + "Top");
        on[0] = onFull[0] = register.registerIcon(base + "BottomPowered");
        on[1] = onFull[1] = register.registerIcon(base + "TopPowered");

        Icon side = this.blockIcon;
        Icon sideFull = register.registerIcon(base + "Full");
        Icon sidePowered = register.registerIcon(base + "Powered");
        Icon sidePoweredFull = register.registerIcon(base + "PoweredFull");
        for (int i = 2; i <= 5; ++i) {
            off[i] = side;
            offFull[i] = sideFull;
            on[i] = sidePowered;
            onFull[i] = sidePoweredFull;
        }

        MillstoneBlockAccessor accessor = (MillstoneBlockAccessor) (Object) this;
        accessor.nightmareMode$setIconsBySide(off);
        accessor.nightmareMode$setIconsBySideFull(offFull);
        accessor.nightmareMode$setIconsBySideOn(on);
        accessor.nightmareMode$setIconsBySideOnFull(onFull);
    }
}
