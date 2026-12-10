package com.itlesports.nightmaremode.item.items;

import api.item.items.HoeItem;
import com.itlesports.nightmaremode.item.JourneyAlloys;
import net.minecraft.src.EnumToolMaterial;
import net.minecraft.src.ItemStack;

public class ItemAlloyHoe extends HoeItem {
    private final int enchantability;

    public ItemAlloyHoe(int id, EnumToolMaterial material, int durability, int enchantability) {
        super(id, material);
        this.setMaxDamage(durability);
        this.enchantability = enchantability;
    }

    @Override
    public int getItemEnchantability() {
        return this.enchantability;
    }

    @Override
    public boolean getIsRepairable(ItemStack tool, ItemStack material) {
        return JourneyAlloys.canRepair(this, material);
    }
}
