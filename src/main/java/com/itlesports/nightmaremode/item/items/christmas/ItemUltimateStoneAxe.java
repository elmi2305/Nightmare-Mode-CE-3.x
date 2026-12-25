package com.itlesports.nightmaremode.item.items.christmas;

import api.item.items.AxeItem;
import net.minecraft.src.CreativeTabs;
import net.minecraft.src.EnumToolMaterial;

public class ItemUltimateStoneAxe extends AxeItem {
    public ItemUltimateStoneAxe(int itemId) {
        super(itemId, EnumToolMaterial.STONE);
        this.setMaxDamage(1500);
        this.efficiencyOnProperMaterial = 11.5F;
        this.setCreativeTab(CreativeTabs.tabTools);
        this.setUnlocalizedName("nmUltimateStoneAxe");
        this.setTextureName("nightmare:nmUltimateStoneAxe");
    }
}
