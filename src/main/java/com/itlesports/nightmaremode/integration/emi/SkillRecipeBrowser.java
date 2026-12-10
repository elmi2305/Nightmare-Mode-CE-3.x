package com.itlesports.nightmaremode.integration.emi;

import com.itlesports.nightmaremode.skill.SkillLockedCrafting;
import com.itlesports.nightmaremode.skill.SkillNode;
import emi.dev.emi.emi.api.EmiApi;
import emi.dev.emi.emi.api.recipe.*;
import emi.dev.emi.emi.screen.RecipeScreen;
import net.minecraft.src.*;
import java.util.*;

public final class SkillRecipeBrowser {
    private SkillRecipeBrowser() {}

    public static boolean hasRecipes(SkillNode skill) {
        if (skill == null) return false;
        for (EmiRecipe recipe : EmiApi.getRecipeManager().getRecipes()) {
            if (requiresSkill(recipe, skill)) return true;
        }
        return false;
    }

    private static boolean requiresSkill(EmiRecipe recipe, SkillNode skill) {
        return requiredSkills(recipe).contains(skill);
    }

    static List<SkillNode> requiredSkills(EmiRecipe recipe) {
        return recipe instanceof SkillRecipeSource source
                ? source.nightmareMode$getRequiredSkills()
                : SkillLockedCrafting.getRequiredSkills(recipe.getId());
    }

    public static boolean open(SkillNode skill) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || skill == null) return false;
        Map<EmiRecipeCategory, List<EmiRecipe>> categories = new LinkedHashMap<>();
        // query the current manager each time so EMI recipe reloads cannot leave stale results.
        for (EmiRecipe recipe : EmiApi.getRecipeManager().getRecipes()) {
            if (requiresSkill(recipe, skill)) {
                categories.computeIfAbsent(recipe.getCategory(), ignored -> new ArrayList<>()).add(recipe);
            }
        }
        if (categories.isEmpty()) {
            return false;
        }
        GuiScreen returnScreen = mc.currentScreen;
        GuiContainer inventory = EmiApi.getHandledScreen();
        if (inventory == null) inventory = new GuiInventory(mc.thePlayer);
        mc.displayGuiScreen(new RecipeScreen(inventory, categories) {
            @Override public void close() {
                Minecraft.getMinecraft().displayGuiScreen(returnScreen);
            }
        });
        return true;
    }
}
