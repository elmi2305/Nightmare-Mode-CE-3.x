package com.itlesports.nightmaremode.item.items;

import com.itlesports.nightmaremode.item.JourneyAlloys;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.template.ItemKnife;
import net.minecraft.src.EnumToolMaterial;
import net.minecraft.src.ItemStack;

public class ItemAlloyScythe extends ItemScythe {
    private final EnumToolMaterial material;
    private final int enchantability;

    public ItemAlloyScythe(int id, float weaponDamage, int durability) {
        this(id, EnumToolMaterial.EMERALD, weaponDamage, durability, -1);
    }

    public ItemAlloyScythe(int id, EnumToolMaterial material, float weaponDamage, int durability, int enchantability) {
        super(id, material, weaponDamage);
        this.setMaxDamage(durability);
        this.material = material;
        this.enchantability = enchantability;
    }

    @Override
    public int getItemEnchantability() {
        return this.enchantability < 0 ? super.getItemEnchantability() : this.enchantability;
    }

    @Override
    public boolean getIsRepairable(ItemStack tool, ItemStack material) {
        return this.enchantability < 0 ? super.getIsRepairable(tool, material) : JourneyAlloys.canRepair(this, material);
    }

    @Override
    public ItemKnife getHarvestKnife() {
        return this.material == EnumToolMaterial.IRON ? NMItems.ironKnife : super.getHarvestKnife();
    }
}
