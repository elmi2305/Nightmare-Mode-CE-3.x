package com.itlesports.nightmaremode.crafting.manager;

import com.itlesports.nightmaremode.crafting.recipe.types.BrewingStandRecipe;
import com.itlesports.nightmaremode.crafting.recipe.types.CompoundBrewingRecipe;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import net.minecraft.src.IInventory;

import java.util.ArrayList;
import java.util.List;

/** registry for non-potion recipes processed by a brewing stand. */
public class BrewingStandRecipeManager {
    public static final BrewingStandRecipeManager instance = new BrewingStandRecipeManager();

    private final List<BrewingStandRecipe> recipes = new ArrayList<BrewingStandRecipe>();

    private BrewingStandRecipeManager() {
    }

    public BrewingStandRecipe addRecipe(BrewingStandRecipe recipe) {
        this.recipes.add(recipe);
        return recipe;
    }

    public BrewingStandRecipe addRecipe(ItemStack output, ItemStack ingredient, ItemStack bottleInput) {
        return this.addRecipe(new BrewingStandRecipe(output, ingredient, bottleInput));
    }

    public BrewingStandRecipe addRecipe(ItemStack output, ItemStack ingredient, ItemStack bottleInput, float brewingTimeMultiplier) {
        return this.addRecipe(new BrewingStandRecipe(output, ingredient, bottleInput, brewingTimeMultiplier));
    }

    public BrewingStandRecipe getMatchingRecipe(ItemStack ingredient, ItemStack bottleInput) {
        for (BrewingStandRecipe recipe : this.recipes) {
            if (!(recipe instanceof CompoundBrewingRecipe) && recipe.matches(ingredient, bottleInput)
                    && recipe.getOutput().itemID != Item.potion.itemID) {
                return recipe;
            }
        }
        return null;
    }

    public boolean hasMatchingRecipe(ItemStack ingredient, ItemStack[] bottleSlots) {
        if (ingredient == null || bottleSlots == null) {
            return false;
        }
        for (ItemStack bottleSlot : bottleSlots) {
            if (this.getMatchingRecipe(ingredient, bottleSlot) != null) {
                return true;
            }
        }
        return false;
    }

    public float getBatchTimeMultiplier(ItemStack ingredient, ItemStack[] bottleSlots) {
        float multiplier = 0.0F;
        if (bottleSlots == null) {
            return multiplier;
        }
        for (ItemStack bottleSlot : bottleSlots) {
            BrewingStandRecipe recipe = this.getMatchingRecipe(ingredient, bottleSlot);
            if (recipe != null) {
                multiplier = Math.max(multiplier, recipe.getBrewingTimeMultiplier());
            }
        }
        return multiplier;
    }

    public boolean isIngredient(ItemStack stack) {
        for (BrewingStandRecipe recipe : this.recipes) {
            if (recipe.matchesIngredient(stack)
                    && (recipe instanceof CompoundBrewingRecipe || recipe.getOutput().itemID != Item.potion.itemID)) {
                return true;
            }
        }
        return false;
    }

    public boolean isCompoundIngredient(ItemStack stack) {
        for (BrewingStandRecipe recipe : this.recipes) {
            if (recipe instanceof CompoundBrewingRecipe && recipe.matchesIngredient(stack)) return true;
        }
        return false;
    }

    public boolean isCompoundModifier(ItemStack stack) {
        for (BrewingStandRecipe recipe : this.recipes) {
            if (recipe instanceof CompoundBrewingRecipe compound && compound.matchesModifier(stack)) return true;
        }
        return false;
    }

    public boolean isCompoundReagent(ItemStack stack) {
        for (BrewingStandRecipe recipe : this.recipes) {
            if (recipe instanceof CompoundBrewingRecipe compound && compound.matchesReagent(stack)) return true;
        }
        return false;
    }

    public boolean canRouteToSlot(IInventory stand, String fluid, int slot, ItemStack stack) {
        boolean bottom = slot < 3;
        if (fluid.isEmpty() && this.isBottleInput(stack)
                && (this.isIngredient(stack) || this.isCompoundModifier(stack) || this.isCompoundReagent(stack))) {
            // mixed-role materials wait for the compound to identify the recipe family.
            return false;
        }
        for (BrewingStandRecipe recipe : this.recipes) {
            if (recipe instanceof CompoundBrewingRecipe compound) {
                if (!fluid.isEmpty() && !fluid.equals(compound.compound())) continue;
                if (bottom && !compound.matchesBottleInput(stack)) continue;
                ItemStack ingredient = slot == 3 ? stack : stand.getStackInSlot(3);
                ItemStack modifier = slot == 5 ? stack : stand.getStackInSlot(5);
                ItemStack reagent = slot == 6 ? stack : stand.getStackInSlot(6);
                if (ingredient != null && !compound.matchesIngredient(ingredient)
                        || modifier != null && !compound.matchesModifier(modifier)
                        || reagent != null && !compound.matchesReagent(reagent)) continue;
                return true;
            }
            if (recipe.getOutput().itemID != Item.potion.itemID
                    && (bottom && recipe.matchesBottleInput(stack) || slot == 3 && recipe.matchesIngredient(stack))) return true;
        }
        return false;
    }

    public CompoundBrewingRecipe getCompoundRecipe(String fluid, ItemStack ingredient, ItemStack modifier,
                                                    ItemStack reagent, ItemStack input) {
        if (input == null || input.stackSize != 1) return null;
        for (BrewingStandRecipe recipe : this.recipes) {
            if (recipe instanceof CompoundBrewingRecipe compound && compound.matches(fluid, ingredient, modifier, reagent, input)) {
                return compound;
            }
        }
        return null;
    }

    public boolean isBottleInput(ItemStack stack) {
        for (BrewingStandRecipe recipe : this.recipes) {
            if (recipe.matchesBottleInput(stack)) {
                return true;
            }
        }
        return false;
    }

    public List<BrewingStandRecipe> getRecipes() {
        return this.recipes;
    }
}
