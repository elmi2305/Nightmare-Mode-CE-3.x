package com.itlesports.nightmaremode.crafting.recipe.types;

import com.itlesports.nightmaremode.item.items.ItemWaterVessel;
import net.minecraft.src.*;

import java.util.List;

public final class WaterVesselInfusionRecipe implements IRecipe {
    private final ItemWaterVessel vessel;
    private final ResourceLocation id;

    public WaterVesselInfusionRecipe(ItemWaterVessel vessel, String id) {
        this.vessel = vessel;
        this.id = new ResourceLocation("nightmare", id);
    }

    @Override public boolean matches(InventoryCrafting inventory, World world) {
        return this.getCraftingResult(inventory) != null;
    }

    @Override public ItemStack getCraftingResult(InventoryCrafting inventory) {
        ItemStack bottle = null;
        List<?> effects = null;
        ItemStack source = null;
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack == null) continue;
            if (stack.getItem() == this.vessel && bottle == null && this.vessel.canInfuse(stack)) {
                bottle = stack;
            } else if (stack.getItem() == Item.potion && effects == null) {
                source = stack;
                effects = Item.potion.getEffects(stack);
                if (effects == null || effects.isEmpty()) return null;
            } else return null;
        }
        if (bottle == null || effects == null) return null;
        ItemStack result = this.vessel.infuse(bottle, effects);
        com.itlesports.nightmaremode.expansion.ExpeditionInfusions.transfer(source, result);
        return result;
    }

    @Override public ItemStack[] getSecondaryOutput(IInventory inventory) {
        return new ItemStack[]{new ItemStack(Item.glassBottle)};
    }
    @Override public boolean hasSecondaryOutput() { return true; }
    @Override public int getRecipeSize() { return 2; }
    @Override public ItemStack getRecipeOutput() { return new ItemStack(this.vessel); }
    @Override public boolean matches(IRecipe recipe) { return this == recipe; }
    @Override public ResourceLocation getId() { return this.id; }
}
