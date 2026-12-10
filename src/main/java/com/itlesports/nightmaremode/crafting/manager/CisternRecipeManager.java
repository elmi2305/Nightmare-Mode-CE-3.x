package com.itlesports.nightmaremode.crafting.manager;

import com.itlesports.nightmaremode.crafting.recipe.types.CisternRecipe;
import com.itlesports.nightmaremode.crafting.recipe.types.CisternCompoundRecipe;
import com.itlesports.nightmaremode.skill.SkillLockedCrafting;
import net.minecraft.src.ItemStack;
import net.minecraft.src.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CisternRecipeManager {
    public static final CisternRecipeManager instance = new CisternRecipeManager();

    private final List<CisternRecipe> recipes = new ArrayList<>();

    private CisternRecipeManager() {
    }

    public CisternRecipe addRecipe(CisternRecipe recipe) {
        this.recipes.add(recipe);
        return recipe;
    }

    public CisternRecipe addRecipe(ItemStack[] inputs, int requiredFluid, int requiredHeat, int requiredStir, int duration, ItemStack[] outputs) {
        CisternRecipe recipe = new CisternRecipe(inputs, requiredFluid, requiredHeat, requiredStir, duration, outputs);
        return this.addRecipe(recipe);
    }

    public CisternRecipe getMatchingRecipe(ItemStack[] inventory, int fluid, int heat, int stir) {
        return this.getMatchingRecipe(inventory, fluid, heat, stir, null);
    }

    public CisternRecipe getMatchingRecipe(ItemStack[] inventory, int fluid, int heat, int stir, World world) {
        CisternRecipe bestMatch = null;
        for (CisternRecipe recipe : this.recipes) {
            if (recipe instanceof CisternCompoundRecipe || SkillLockedCrafting.isWorldLocked(world, recipe)) {
                continue;
            }
            if (!recipe.matches(inventory, fluid, heat, stir)) {
                continue;
            }
            if (bestMatch == null
                    || recipe.getRequiredStir() > bestMatch.getRequiredStir()
                    || recipe.getRequiredStir() == bestMatch.getRequiredStir()
                    && recipe.getRequiredHeat() > bestMatch.getRequiredHeat()) {
                bestMatch = recipe;
            }
        }
        return bestMatch;
    }

    public ItemStack[] getRecipeResult(CisternRecipe recipe, Random random) {
        return recipe == null ? null : recipe.getOutputs(random);
    }

    public CisternCompoundRecipe getMatchingCompound(ItemStack[] inventory, int fluid, World world,
                                                    String activeId, boolean compoundOutputFree) {
        for (CisternRecipe recipe : this.recipes) {
            if (recipe instanceof CisternCompoundRecipe compound
                    && (activeId.isEmpty() || compound.id().equals(activeId))
                    && (compoundOutputFree || !compound.producesCompound())
                    && !SkillLockedCrafting.isWorldLocked(world, compound)
                    && compound.matches(inventory, fluid, Integer.MAX_VALUE, Integer.MAX_VALUE)) {
                return compound;
            }
        }
        return null;
    }

    public List<CisternRecipe> getRecipes() {
        return this.recipes;
    }
}
