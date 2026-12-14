package com.itlesports.nightmaremode.block.blocks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.IconRegister;

// late-game saw tiers extending blood saw: steel (low stress, faster, stronger), deadzone (self-powered), ender (fastest + bonus loot).
public final class AlloyBloodSawBlock extends BlockBloodSaw {
    public enum Tier {
        STEEL("ifhySteelSaw", true, 16, 36, 12, 0.0F, false),
        DEADZONE("ifhyDeadzoneSaw", false, 0, 28, 20, 0.0F, false),
        ENDER("ifhyEnderSaw", false, 0, 20, 28, 0.0F, true);

        public final String key;
        public final boolean needsPower;
        public final int stress;
        public final int cutTicks;
        public final int mobDamage;
        public final float killPollution;
        public final boolean bonusLoot;

        Tier(String key, boolean needsPower, int stress, int cutTicks, int mobDamage, float killPollution, boolean bonusLoot) {
            this.key = key;
            this.needsPower = needsPower;
            this.stress = stress;
            this.cutTicks = cutTicks;
            this.mobDamage = mobDamage;
            this.killPollution = killPollution;
            this.bonusLoot = bonusLoot;
        }
    }

    public final Tier tier;

    public AlloyBloodSawBlock(int id, Tier tier) {
        super(id);
        this.tier = tier;
        this.setHardness(8.0F);
        this.setUnlocalizedName(tier.key);
        this.setTextureName("nightmare:" + tier.key);
    }

    @Override protected boolean requiresMechanicalPower() { return this.tier.needsPower; }
    @Override public int getSawStress() { return this.tier.stress; }
    @Override protected int getSawCutTicks() { return this.tier.cutTicks; }
    @Override protected int getSawMobDamage() { return this.tier.mobDamage; }
    @Override protected float getKillPollution() { return this.tier.killPollution; }
    @Override protected boolean hasBonusKillLoot() { return this.tier.bonusLoot; }

    @Override
    @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        this.blockIcon = register.registerIcon("nightmare:" + this.tier.key);
        this.iconFront = register.registerIcon("nightmare:" + this.tier.key + "Front");
        this.iconBladeOff = register.registerIcon("nightmare:" + this.tier.key + "Blade");
        this.iconBladeOn = register.registerIcon("nightmare:" + this.tier.key + "BladePowered");
    }
}
