package com.itlesports.nightmaremode.util.elements;

import net.minecraft.src.DamageSource;

public class NMDamageSource extends DamageSource {
    public static NMDamageSource insanity = (NMDamageSource) new NMDamageSource("nmInsanity").setDamageBypassesArmor().setMagicDamage();
    public static final DamageSource dehydration = new NMDamageSource("journeyDehydration").setDamageBypassesArmor();

    public static final DamageSource hypothermia = new NMDamageSource("nmHypothermia").setDamageBypassesArmor();
    public static final DamageSource heatstroke = new NMDamageSource("nmHeatstroke").setDamageBypassesArmor();

    protected NMDamageSource(String name) {
        super(name);
    }
}
