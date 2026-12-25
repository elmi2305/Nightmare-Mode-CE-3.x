package com.itlesports.nightmaremode.item.items.christmas;

import api.item.items.SwordItem;
import com.itlesports.nightmaremode.item.items.bloodItems.IBloodTool;
import net.minecraft.src.CreativeTabs;
import net.minecraft.src.EnumToolMaterial;

public class ItemWeakBloodSword extends SwordItem implements IBloodTool {
    public ItemWeakBloodSword(int itemId) {
        super(itemId, EnumToolMaterial.EMERALD);
        this.maxStackSize = 1;
        this.setMaxDamage(10);
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setInfernalMaxNumEnchants(2);
        this.setBuoyant();
        this.setUnlocalizedName("nmWeakBloodSword");
        this.setTextureName("nightmare:nmWeakBloodSword");
    }

    public String getModId() {
        return "nightmare";
    }
}
