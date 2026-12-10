package com.itlesports.nightmaremode.item.items;

import api.item.items.ShovelItem;
import com.itlesports.nightmaremode.item.JourneyAlloys;
import net.minecraft.src.Block;
import net.minecraft.src.EnumToolMaterial;
import net.minecraft.src.ItemStack;
import net.minecraft.src.World;

import java.util.Arrays;

public class ItemAlloyShovel extends ShovelItem {
    private final float speedMultiplier;
    private final int enchantability;
    private final int[] repairItemID;

    public ItemAlloyShovel(int id, int durability, int damage, float speedMultiplier, int enchantability, int ... repairItemID) {
        this(id, EnumToolMaterial.EMERALD, durability, damage, speedMultiplier, enchantability, repairItemID);
    }

    public ItemAlloyShovel(int id, EnumToolMaterial material, int durability, int damage, float speedMultiplier,
                           int enchantability, int ... repairItemID) {
        super(id, material);
        this.setMaxDamage(durability);
        this.setDamageVsEntity(damage);
        this.speedMultiplier = speedMultiplier;
        this.enchantability = enchantability;
        this.repairItemID = repairItemID;
    }

    @Override
    public float getStrVsBlock(ItemStack stack, World world, Block block, int x, int y, int z) {
        return super.getStrVsBlock(stack, world, block, x, y, z) * this.speedMultiplier;
    }

    @Override
    public int getItemEnchantability() {
        return this.enchantability;
    }

    @Override
    public boolean getIsRepairable(ItemStack tool, ItemStack material) {
        if (this.repairItemID.length == 0) return JourneyAlloys.canRepair(this, material);
        return material != null && Arrays.stream(this.repairItemID).anyMatch(a -> a == material.itemID);
    }
}
