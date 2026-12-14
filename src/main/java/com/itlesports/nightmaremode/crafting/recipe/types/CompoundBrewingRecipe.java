package com.itlesports.nightmaremode.crafting.recipe.types;

import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;

public final class CompoundBrewingRecipe extends BrewingStandRecipe {
    private final String id;
    private final String compound;
    private final ItemStack modifier;
    private final ItemStack reagent;

    public CompoundBrewingRecipe(String id, String compound, ItemStack output, ItemStack ingredient,
                                 ItemStack modifier, ItemStack bottleInput) {
        this(id, compound, output, ingredient, modifier, null, bottleInput);
    }

    public CompoundBrewingRecipe(String id, String compound, ItemStack output, ItemStack ingredient,
                                 ItemStack modifier, ItemStack reagent, ItemStack bottleInput) {
        this(id, compound, output, ingredient, modifier, reagent, bottleInput, 1.0F);
    }

    public CompoundBrewingRecipe(String id, String compound, ItemStack output, ItemStack ingredient,
                                 ItemStack modifier, ItemStack reagent, ItemStack bottleInput, float timeMultiplier) {
        super(output, ingredient, bottleInput, timeMultiplier);
        this.id = id;
        this.compound = compound;
        this.modifier = modifier == null ? null : modifier.copy();
        this.reagent = reagent == null ? null : reagent.copy();
    }

    public String id() { return this.id; }
    public String compound() { return this.compound; }
    public int cost() { return this.compound.isEmpty() ? 0 : 1; }
    public boolean acceptsBath(String fluid) { return this.compound.isEmpty() || this.compound.equals(fluid); }
    public ItemStack modifier() { return this.modifier == null ? null : this.modifier.copy(); }

    public ItemStack reagent() { return this.reagent == null ? null : this.reagent.copy(); }

    public boolean matches(String compound, ItemStack ingredient, ItemStack modifier, ItemStack reagent, ItemStack bottle) {
        return this.acceptsBath(compound) && this.matchesIngredient(ingredient) && this.matchesBottleInput(bottle)
                && (this.modifier == null ? modifier == null : this.matchesModifier(modifier))
                && (this.reagent == null ? reagent == null : this.matchesReagent(reagent));
    }

    @Override
    public boolean matchesBottleInput(ItemStack stack) {
        return super.matchesBottleInput(stack) && (stack.itemID != Item.potion.itemID
                || ItemStack.areItemStackTagsEqual(this.getBottleInput(), stack));
    }

    public boolean matchesReagent(ItemStack stack) {
        return stack != null && this.reagent != null && this.reagent.isItemEqual(stack);
    }

    public boolean matchesModifier(ItemStack stack) {
        return stack != null && this.modifier != null && this.modifier.isItemEqual(stack);
    }
}
