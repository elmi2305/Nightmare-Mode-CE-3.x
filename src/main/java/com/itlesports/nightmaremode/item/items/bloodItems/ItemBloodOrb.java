package com.itlesports.nightmaremode.item.items.bloodItems;

import com.itlesports.nightmaremode.skill.SkillHandler;
import net.minecraft.src.World;
import net.minecraft.src.CreativeTabs;
import net.minecraft.src.Item;

public class ItemBloodOrb extends Item {
    public ItemBloodOrb(int par1) {
        super(par1);
        this.setUnlocalizedName("nmBloodOrb");
        this.setCreativeTab(CreativeTabs.tabMaterials);
    }

    public static float dropRate(World world) {
        return 0.8F * (1.0F + SkillHandler.getWorldData(world).globalBloodOrbRateBonus);
    }

    public String getModId() {
        return "nightmare";
    }

}
