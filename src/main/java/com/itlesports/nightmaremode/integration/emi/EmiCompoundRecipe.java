package com.itlesports.nightmaremode.integration.emi;

import com.itlesports.nightmaremode.crafting.recipe.types.CisternCompoundRecipe;
import com.itlesports.nightmaremode.crafting.recipe.types.CompoundBrewingRecipe;
import com.itlesports.nightmaremode.skill.SkillLockedCrafting;
import com.itlesports.nightmaremode.skill.SkillNode;
import emi.dev.emi.emi.api.EmiApi;
import emi.dev.emi.emi.api.render.EmiTexture;
import emi.dev.emi.emi.api.widget.SlotWidget;
import emi.dev.emi.emi.screen.Bounds;
import emi.dev.emi.emi.runtime.EmiDrawContext;
import emi.dev.emi.emi.api.recipe.EmiRecipe;
import emi.dev.emi.emi.api.recipe.EmiRecipeCategory;
import emi.dev.emi.emi.api.stack.EmiIngredient;
import emi.dev.emi.emi.api.stack.EmiStack;
import emi.dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import net.minecraft.src.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public final class EmiCompoundRecipe implements EmiRecipe, SkillRecipeSource {
    private final ResourceLocation id;
    private final EmiRecipeCategory category;
    private final List<EmiIngredient> inputs = new ArrayList<>();
    private final List<EmiStack> outputs;
    private final List<SkillNode> requiredSkills;
    private static final ResourceLocation BREWING_TEXTURE = new ResourceLocation("textures/gui/container/brewing_stand.png");
    private final CompoundBrewingRecipe brewing;
    private final Integer requiredFluid;
    private final Integer duration;
    private final Integer requiredHeat;
    private final Integer requiredStir;
    private final Boolean consumesFluid;
    private final String consumedBath;
    private final EmiStack fluidInput;

    public EmiCompoundRecipe(CisternCompoundRecipe recipe) {
        this.brewing = null;
        this.id = new ResourceLocation("nightmare", "cistern_chemistry/" + recipe.id());
        this.category = NightmareEmiRegistry.CISTERN_CHEMISTRY;
        this.requiredFluid = recipe.getRequiredFluid();
        this.duration = recipe.getDuration();
        this.requiredHeat = recipe.getRequiredHeat();
        this.requiredStir = recipe.getRequiredStir();
        this.consumesFluid = recipe.requiredBath().isEmpty();
        this.consumedBath = recipe.requiredBath().isEmpty() ? null : recipe.requiredBath();
        this.fluidInput = this.consumedBath == null ? EmiCompoundStack.basicFluid(this.requiredFluid)
                : new EmiCompoundStack(this.consumedBath, CisternCompoundRecipe.BATCH_UNITS);
        if (!this.fluidInput.isEmpty()) this.inputs.add(this.fluidInput);
        for (ItemStack input : recipe.getInputs()) this.inputs.add(EmiStack.of(input, input.stackSize));
        this.outputs = new ArrayList<>();
        if (recipe.producesCompound()) {
            this.outputs.add(new EmiCompoundStack(recipe.compound(), CisternCompoundRecipe.BATCH_UNITS));
        } else {
            for (ItemStack output : recipe.getOutputs()) this.outputs.add(EmiStack.of(output, output.stackSize));
            for (var roll : recipe.getRandomOutputs()) {
                ItemStack output = roll.getStack();
                this.outputs.add(EmiStack.of(output, output.stackSize).setChance(roll.getChance()));
            }
        }
        this.requiredSkills = SkillLockedCrafting.getRequiredSkills(recipe);
    }

    public EmiCompoundRecipe(CompoundBrewingRecipe recipe) {
        this.brewing = recipe;
        this.id = new ResourceLocation("nightmare", "compound_brewing/" + recipe.id());
        this.category = NightmareEmiRegistry.COMPOUND_BREWING;
        this.requiredFluid = null;
        this.duration = Math.round(400 * recipe.getBrewingTimeMultiplier());
        this.requiredHeat = null;
        this.requiredStir = null;
        this.consumesFluid = null;
        this.consumedBath = null;
        this.fluidInput = recipe.cost() > 0 ? new EmiCompoundStack(recipe.compound(), recipe.cost()) : EmiStack.EMPTY;
        if (!this.fluidInput.isEmpty()) this.inputs.add(this.fluidInput);
        this.inputs.add(EmiStack.of(recipe.getIngredient()));
        if (recipe.modifier() != null) this.inputs.add(EmiStack.of(recipe.modifier()));
        if (recipe.reagent() != null) this.inputs.add(EmiStack.of(recipe.reagent()));
        this.inputs.add(EmiStack.of(recipe.getBottleInput()));
        ItemStack output = recipe.getOutput();
        this.outputs = List.of(EmiStack.of(output, output.stackSize));
        this.requiredSkills = SkillLockedCrafting.getRequiredSkills(recipe);
    }

    @Override public ResourceLocation getId() { return this.id; }
    @Override public EmiRecipeCategory getCategory() { return this.category; }
    @Override public List<EmiIngredient> getInputs() { return this.inputs; }
    @Override public List<EmiStack> getOutputs() { return this.outputs; }
    @Override public List<EmiIngredient> getCatalysts() {
        return this.category == NightmareEmiRegistry.COMPOUND_BREWING ? List.of(EmiStack.of(Item.blazeRod)) : List.of();
    }
    @Override public List<SkillNode> nightmareMode$getRequiredSkills() { return this.requiredSkills; }
    @Override public int getDisplayWidth() { return 148; }

    @Override public int getDisplayHeight() {
        return EmiIconHelper.getSkillRequirementDisplayHeight(this.brewing == null ? this.cisternRequirementY() + 24 : 69,
                this.getDisplayWidth(), this.requiredSkills);
    }

    private int firstItemIndex() {
        return this.fluidInput.isEmpty() ? 0 : 1;
    }

    private int cisternRequirementY() {
        return Math.max(39, ((this.inputs.size() - this.firstItemIndex() + 3) / 4) * 18 + 3);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        if (this.brewing != null) {
            this.addBrewingWidgets(widgets);
            EmiIconHelper.addSkillRequirements(widgets, 65, this.getDisplayWidth(), this.requiredSkills);
            return;
        }
        int first = this.firstItemIndex();
        for (int i = 0; i < this.inputs.size() - first; i++) {
            widgets.addSlot(this.inputs.get(first + i), i % 4 * 18, i / 4 * 18 + 2);
        }
        widgets.addFillingArrow(76, 2, 1600);
        for (int i = 0; i < this.outputs.size(); i++) {
            widgets.addSlot(this.outputs.get(i), 104 + i % 2 * 18, 2 + i / 2 * 18).recipeContext(this);
        }
        EmiCisternRecipe.addRequirementIcons(widgets, this.cisternRequirementY(), this, this.fluidInput, EmiStack.EMPTY,
                this.consumesFluid, this.requiredHeat, this.requiredStir, this.duration);
        EmiIconHelper.addSkillRequirements(widgets, this.cisternRequirementY() + 20, this.getDisplayWidth(), this.requiredSkills);
    }

    private void addBrewingWidgets(WidgetHolder widgets) {
        widgets.addSlot(EmiStack.of(Item.blazeRod), 2, 11).catalyst(true);
        widgets.addTexture(EmiTexture.FULL_FLAME, 4, 30);
        if (!this.fluidInput.isEmpty()) this.addBathWidget(widgets);
        widgets.addSlot(EmiStack.of(this.brewing.getIngredient()), 70, 2);
        widgets.addSlot(EmiStack.of(this.brewing.getBottleInput()), 52, 38);
        widgets.addSlot(this.outputs.get(0), 87, 38).recipeContext(this);
        widgets.addTexture(BREWING_TEXTURE, 92, 4, 9, 28, 97, 16);
        widgets.addAnimatedTexture(BREWING_TEXTURE, 92, 4, 9, 28, 176, 0, 1600, false, false, false);
        if (this.brewing.modifier() != null) widgets.addSlot(EmiStack.of(this.brewing.modifier()), 125, 2);
        if (this.brewing.reagent() != null) widgets.addSlot(EmiStack.of(this.brewing.reagent()), 125, 22);
    }

    private void addBathWidget(WidgetHolder widgets) {
        EmiIngredient fluid = this.fluidInput;
        int tint = 0xff000000 | CisternCompoundRecipe.tint(this.brewing.compound());
        widgets.addDrawable(25, 8, 22, 41, (draw, mx, my, delta) -> {
            EmiDrawContext context = EmiDrawContext.wrap(draw);
            context.fill(0, 0, 22, 41, 0xff69645c);
            context.fill(2, 2, 18, 37, 0xff242935);
            context.fill(2, 10, 18, 29, tint);
            context.fill(2, 10, 18, 1, tint | 0x404040);
        });
        widgets.add(new SlotWidget(fluid, 25, 8) {
            @Override public Bounds getBounds() { return new Bounds(25, 8, 22, 41); }

            @Override public boolean mouseClicked(int mouseX, int mouseY, int button) {
                if (button == 0 && this.getBounds().contains(mouseX, mouseY)) {
                    EmiApi.displayRecipes(fluid);
                    return true;
                }
                return super.mouseClicked(mouseX, mouseY, button);
            }
        }.drawBack(false).drawStack(false));
    }
}
