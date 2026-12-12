package com.itlesports.nightmaremode.util;

import btw.crafting.recipe.RecipeManager;
import btw.item.BTWItems;
import btw.item.BTWTags;
import com.itlesports.nightmaremode.agriculture.JourneyFlower;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.crafting.manager.BrewingStandRecipeManager;
import com.itlesports.nightmaremode.crafting.manager.CisternRecipeManager;
import com.itlesports.nightmaremode.crafting.recipe.types.CisternCompoundRecipe;
import com.itlesports.nightmaremode.crafting.recipe.types.CompoundBrewingRecipe;
import com.itlesports.nightmaremode.crafting.recipe.types.WaterVesselInfusionRecipe;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.ItemWaterVessel;
import com.itlesports.nightmaremode.skill.NMSkillNodes;
import com.itlesports.nightmaremode.skill.SkillNode;
import com.itlesports.nightmaremode.skill.SkillLockedCrafting;
import net.minecraft.src.*;

import static com.itlesports.nightmaremode.block.tileEntities.CisternTileEntity.*;
import static com.itlesports.nightmaremode.crafting.recipe.types.CisternCompoundRecipe.*;

public final class JourneyRecipes {
    private JourneyRecipes() {}

    public static void register() {
        RecipeManager.addRecipe(new ItemStack(NMItems.rawClayCup),
                new Object[]{"C C", " C ", 'C', Item.clay});
        FurnaceRecipes.smelting().addSmelting(NMItems.rawClayCup.itemID, new ItemStack(NMItems.clayCup), 0.0F);
        RecipeManager.addRecipe(new ItemStack(NMBlocks.woodenRainBarrel),
                new Object[]{"S S", "S S", "SSS", 'S', BTWTags.woodenSidings});
        SkillLockedCrafting.requireSkill(RecipeManager.addRecipe(new ItemStack(NMBlocks.stoneRainBarrel),
                new Object[]{"S S", "S S", "SSS", 'S', BTWTags.looseCobblestones}), NMSkillNodes.BRING_CLAY_CUP_2);
        SkillLockedCrafting.requireSkill(RecipeManager.addRecipe(new ItemStack(NMBlocks.ironRainBarrel),
                new Object[]{"I I", "IWI", "III", 'I', Item.ingotIron, 'W', NMBlocks.woodenRainBarrel}), NMSkillNodes.BRING_IRON_INGOT_8);
        SkillLockedCrafting.requireSkill(RecipeManager.addRecipe(new ItemStack(NMItems.ironBottle),
                new Object[]{" I ", "I I", " I ", 'I', Item.ingotIron}), NMSkillNodes.BRING_IRON_INGOT_8);
        SkillLockedCrafting.requireSkill(RecipeManager.addShapelessRecipe(new ItemStack(NMItems.diamondBottle),
                new Object[]{new ItemStack(NMItems.ironBottle), BTWItems.diamondIngot}), NMSkillNodes.BRING_IRON_BOTTLE_1);
        SkillLockedCrafting.requireSkill(RecipeManager.addShapelessRecipe(new ItemStack(NMItems.coresteelBottle),
                new Object[]{new ItemStack(NMItems.diamondBottle), NMItems.coresteelIngot}), NMSkillNodes.BRING_DIAMOND_BOTTLE_1);
        SkillLockedCrafting.requireSkill(RecipeManager.addShapelessRecipe(new ItemStack(NMItems.steelBottle),
                new Object[]{new ItemStack(NMItems.coresteelBottle), BTWItems.soulforgedSteelIngot}), NMSkillNodes.BRING_CORESTEEL_BOTTLE_1);
        SkillLockedCrafting.requireSkill(RecipeManager.addShapelessRecipe(new ItemStack(NMItems.phaseSteelBottle),
                new Object[]{new ItemStack(NMItems.steelBottle), NMItems.phaseSteelIngot}), NMSkillNodes.BRING_STEEL_BOTTLE_1);
        SkillLockedCrafting.requireSkill(RecipeManager.addShapelessRecipe(NMItems.waterleafTea.filled(),
                new Object[]{new ItemStack(NMItems.woodCup, 1, 1), JourneyFlower.WATERLEAF.flower}),
                NMSkillNodes.BRING_WATERLEAF_8);

        RecipeManager.addCampfireRecipe(NMItems.dirtyWoodCup.itemID, new ItemStack(NMItems.woodCup, 1, 1));
        FurnaceRecipes.smelting().addSmelting(NMItems.dirtyWoodCup.itemID, new ItemStack(NMItems.woodCup, 1, 1), 0.0F);
        for (ItemWaterVessel vessel : new ItemWaterVessel[]{NMItems.clayCup, NMItems.ironBottle,
                NMItems.diamondBottle, NMItems.coresteelBottle, NMItems.steelBottle, NMItems.phaseSteelBottle}) {
            RecipeManager.addCampfireRecipe(vessel.dirtyVariant().itemID, vessel.filled());
            FurnaceRecipes.smelting().addSmelting(vessel.dirtyVariant().itemID, vessel.filled(), 0.0F);
        }
        CraftingManager.getInstance().getRecipeList().add(
                new WaterVesselInfusionRecipe(NMItems.steelBottle, "infuse_steel_bottle").hideFromEMI());
        CraftingManager.getInstance().getRecipeList().add(
                new WaterVesselInfusionRecipe(NMItems.phaseSteelBottle, "infuse_phase_steel_bottle").hideFromEMI());
        registerChemistry();
        registerIndustrialChemistry();
    }

    private static void registerChemistry() {
        CisternRecipeManager cistern = CisternRecipeManager.instance;
        cistern.addRecipe(new ItemStack[]{new ItemStack(NMItems.quartzDust, 2), new ItemStack(Item.dyePowder, 1, 15)},
                FLUID_WATER, 1, 4, 400, new ItemStack[]{new ItemStack(NMItems.brewPowder, 4)});

        compound(POTION_BASE, FLUID_WATER, 1, 4, 600, new ItemStack(JourneyFlower.WHITEBELL.flower, 2));
        compound(NIGHT_BASE, FLUID_WATER, 1, 8, 900,
                new ItemStack(NMItems.witchLocator), new ItemStack(Item.dyePowder, 2, 0));
        compound(FIRE_BASE, FLUID_LAVA, 3, 15, 1200,
                new ItemStack(NMItems.quartzDust, 2), new ItemStack(BTWItems.brimstone, 2));
        compound(BITTER_BASE, FLUID_BRINE, 2, 12, 1000,
                new ItemStack(BTWItems.redMushroom, 4), new ItemStack(Item.spiderEye, 2));

        alchemy("hydrochloric_acid", FLUID_BRINE, 2, 24, 3200,
                new ItemStack[]{new ItemStack(NMItems.hydrochloricAcid)},
                new ItemStack(Item.glassBottle), new ItemStack(BTWItems.brimstone, 4), new ItemStack(NMItems.quartzDust));
        alchemy("bottled_ammonia", FLUID_WATER, 1, 18, 2400,
                new ItemStack[]{new ItemStack(NMItems.bottledAmmonia)},
                new ItemStack(Item.glassBottle), new ItemStack(BTWItems.dung, 4));
        alchemy("nitrogen_crystal", FLUID_WATER, 2, 32, 4800,
                new ItemStack[]{new ItemStack(NMItems.nitrogenCrystal), new ItemStack(Item.glassBottle)},
                new ItemStack(NMItems.bottledAmmonia), new ItemStack(BTWItems.hemp, 16));
        alchemy("potassium_crystal", FLUID_BRINE, 2, 32, 4800,
                new ItemStack[]{new ItemStack(NMItems.potassiumCrystal)},
                new ItemStack(Block.cactus, 16), new ItemStack(NMItems.ash, 4));
        alchemy("acid_crystal", FLUID_WATER, 2, 32, 4800,
                new ItemStack[]{new ItemStack(NMItems.acidCrystal), new ItemStack(Item.glassBottle)},
                new ItemStack(NMItems.hydrochloricAcid), new ItemStack(Item.spiderEye, 8));
        alchemy("porosity_aggregate", FLUID_WATER, 2, 24, 3600,
                new ItemStack[]{new ItemStack(NMItems.porosityAggregate)},
                new ItemStack(Block.gravel, 16), new ItemStack(BTWItems.sandPile, 8));

        SkillLockedCrafting.requireWorldSkills(cistern.addRecipe(new CisternCompoundRecipe("coal_to_diamond",
                new ItemStack[]{new ItemStack(NMItems.brewPowder, 8), new ItemStack(Block.coalBlock, 48)},
                FLUID_SLURRY, 3, 120, 144000, new ItemStack[]{new ItemStack(Item.diamond)})),
                NMSkillNodes.BRING_BREW_POWDER_8, NMSkillNodes.KILL_WITHER);
        registerCompoundBrewing();
    }

    private static void registerIndustrialChemistry() {
        alchemy("graphite", FLUID_SLURRY, 3, 36, 7200, new ItemStack[]{new ItemStack(NMItems.graphite, 4)},
                new ItemStack(Block.coalBlock, 2), new ItemStack(NMItems.quartzDust, 4));
        alchemy("porous_ceramic", FLUID_WATER, 2, 20, 2400, new ItemStack[]{new ItemStack(NMItems.porousCeramic, 4)},
                new ItemStack(Item.clay, 4), new ItemStack(BTWItems.sandPile, 8), new ItemStack(NMItems.ash, 4));
        alchemy("sealing_resin", FLUID_WATER, 1, 16, 1800, new ItemStack[]{new ItemStack(NMItems.sealingResin, 4)},
                new ItemStack(Item.slimeBall, 2), new ItemStack(BTWItems.hemp, 4));
        compound(ETCHING_BATH, FLUID_BRINE, 2, 20, 2400, new ItemStack(NMItems.hydrochloricAcid, 2),
                new ItemStack(NMItems.quartzDust, 4));
        compound(CARBON_SUSPENSION, FLUID_SLURRY, 2, 20, 2400, new ItemStack(NMItems.graphite, 2),
                new ItemStack(NMItems.bottledAmmonia));

        industrialBrew("etched_platinum", ETCHING_BATH, NMItems.nickelIngot, null, null,
                NMItems.platinumIngot, NMItems.etchedPlatinum, 1, 6.0F);
        industrialBrew("carbon_plate", CARBON_SUSPENSION, NMItems.sealingResin, null, null,
                NMItems.graphite, NMItems.carbonPlate, 2, 4.0F);
        industrialBrew("platinum_mesh", ETCHING_BATH, NMItems.ash, null, null,
                NMItems.etchedPlatinum, NMItems.platinumMesh, 2, 6.0F);
        industrialBrew("filter_cartridge", CARBON_SUSPENSION, NMItems.sealingResin, null, null,
                NMItems.porousCeramic, NMItems.filterCartridge, 2, 4.0F);
        industrialBrew("insulated_seal", CARBON_SUSPENSION, NMItems.sealingResin, null, null,
                NMItems.carbonPlate, NMItems.insulatedSeal, 2, 4.0F);
        industrialBrew("carbon_electrode", ETCHING_BATH, NMItems.quartzDust, null, null,
                NMItems.carbonPlate, NMItems.carbonElectrode, 2, 6.0F);
        industrialBrew("platinum_flux", ETCHING_BATH, NMItems.quartzDust, null, null,
                NMItems.platinumIngot, NMItems.platinumFlux, 2, 6.0F);
        industrialBrew("platinum_catalyst", ETCHING_BATH, NMItems.platinumFlux, NMItems.filterCartridge,
                NMItems.carbonElectrode, NMItems.platinumMesh, NMItems.platinumCatalyst, 2, 18.0F);

        SkillLockedCrafting.requireSkill(RecipeManager.addRecipe(new ItemStack(NMBlocks.brewingInterface),
                new Object[]{"IFI", "SCS", " I ", 'I', Item.ingotIron, 'F', NMItems.filterCartridge,
                        'S', NMItems.insulatedSeal, 'C', NMBlocks.cisternInterface}), NMSkillNodes.BRING_BREW_POWDER_8);
        SkillLockedCrafting.requireSkill(RecipeManager.addRecipe(new ItemStack(NMBlocks.graphiteBlock),
                new Object[]{"GGG", "GGG", "GGG", 'G', NMItems.graphite}), NMSkillNodes.BRING_BREW_POWDER_8);
        RecipeManager.addShapelessRecipe(new ItemStack(NMItems.graphite, 9), new Object[]{NMBlocks.graphiteBlock});
    }

    private static void industrialBrew(String id, String compound, Item ingredient, Item modifier, Item reagent,
                                       Item input, Item output, int amount, float time) {
        CompoundBrewingRecipe recipe = new CompoundBrewingRecipe(id, compound, new ItemStack(output, amount),
                new ItemStack(ingredient), modifier == null ? null : new ItemStack(modifier),
                reagent == null ? null : new ItemStack(reagent), new ItemStack(input), time);
        SkillLockedCrafting.requireWorldSkills(BrewingStandRecipeManager.instance.addRecipe(recipe),
                NMSkillNodes.BRING_BREW_POWDER_8);
    }

    private static void compound(String id, int bath, int heat, int stirs, int duration, ItemStack... ingredients) {
        SkillLockedCrafting.requireWorldSkills(CisternRecipeManager.instance.addRecipe(new CisternCompoundRecipe(
                id, withBrewPowder(ingredients), bath, heat, stirs, duration)), NMSkillNodes.BRING_BREW_POWDER_8);
    }

    private static void alchemy(String id, int bath, int heat, int stirs, int duration, ItemStack[] outputs,
                                ItemStack... ingredients) {
        SkillLockedCrafting.requireWorldSkills(CisternRecipeManager.instance.addRecipe(new CisternCompoundRecipe(
                id, withBrewPowder(ingredients), bath, heat, stirs, duration, outputs)), NMSkillNodes.BRING_BREW_POWDER_8);
    }

    private static ItemStack[] withBrewPowder(ItemStack[] ingredients) {
        ItemStack[] inputs = java.util.Arrays.copyOf(ingredients, ingredients.length + 1);
        inputs[ingredients.length] = new ItemStack(NMItems.brewPowder);
        return inputs;
    }

    private static void registerCompoundBrewing() {
        ItemStack bottle = new ItemStack(Item.glassBottle);
        potionFamily("speed", POTION_BASE, JourneyFlower.WATERLEAF.flower, bottle, 8194, true, true);
        alternatePotionFamily("speed_sugar", POTION_BASE, Item.sugar, bottle, 8194, true, true);
        ItemStack pinkbellSpeed = makePotion(8194, Potion.moveSpeed.id, 7200);
        brew("long_speed", POTION_BASE, JourneyFlower.WATERLEAF.flower, JourneyFlower.PINKBELL.flower,
                bottle, pinkbellSpeed, NMSkillNodes.BRING_PINKBELL_4);
        splash("long_speed_flower", POTION_BASE, pinkbellSpeed);

        potionFamily("strength_blaze", POTION_BASE, Item.blazePowder, bottle, 8201, true, true);
        brew("strength", POTION_BASE, JourneyFlower.EMBER_FLOWER.flower, null, bottle, potion(8201),
                NMSkillNodes.BRING_EMBER_FLOWER_8);
        potionFamily("healing", POTION_BASE, Item.speckledMelon, bottle, 8197, false, true);
        potionFamily("regeneration", POTION_BASE, Item.ghastTear, bottle, 8193, true, true);

        potionFamily("night_vision", NIGHT_BASE, Item.goldenCarrot, bottle, 8198, true, false);
        brew("night_vision_glow_flower", NIGHT_BASE, JourneyFlower.GLOW_FLOWER.flower, null, bottle,
                potion(8198), NMSkillNodes.BRING_GLOW_FLOWER_8);
        brew("speed_snow_flower", POTION_BASE, Item.sugar, JourneyFlower.SNOW_FLOWER.flower, bottle,
                potion(8194 | 64), NMSkillNodes.BRING_SNOW_FLOWER_8);
        brew("fire_resistance_dry_leaf", FIRE_BASE, JourneyFlower.DRY_LEAF.flower, null, bottle,
                potion(8195), NMSkillNodes.BRING_DRY_LEAF_8);
        potionFamily("invisibility", NIGHT_BASE, Item.fermentedSpiderEye, potion(8198), 8206, true, false);
        brew("invisibility_from_extended", NIGHT_BASE, Item.fermentedSpiderEye, null, potion(8198 | 64), potion(8206 | 64));

        potionFamily("fire_resistance", FIRE_BASE, Item.magmaCream, bottle, 8195, true, false);
        brew("glowstone_dust", FIRE_BASE, JourneyFlower.ASH_FERN.flower, null, new ItemStack(NMItems.quartzDust),
                new ItemStack(Item.glowstone, 2), NMSkillNodes.BRING_ASH_FERN_8);

        potionFamily("poison", BITTER_BASE, Item.spiderEye, bottle, 8196, true, true);
        potionFamily("weakness", BITTER_BASE, Item.fermentedSpiderEye, bottle, 8200, true, false);
        potionFamily("slowness", BITTER_BASE, Item.fermentedSpiderEye, potion(8194), 8202, true, false);
        brew("slowness_from_extended", BITTER_BASE, Item.fermentedSpiderEye, null, potion(8194 | 64), potion(8202 | 64));
        potionFamily("harming", BITTER_BASE, Item.fermentedSpiderEye, potion(8196), 8204, false, true);
        brew("harming_from_healing", BITTER_BASE, Item.fermentedSpiderEye, null, potion(8197), potion(8204));
        brew("harming_from_strong_poison", BITTER_BASE, Item.fermentedSpiderEye, null, potion(8196 | 32), potion(8204 | 32));
        brew("harming_from_strong_healing", BITTER_BASE, Item.fermentedSpiderEye, null, potion(8197 | 32), potion(8204 | 32));
    }

    private static void potionFamily(String id, String compound, Item ingredient, ItemStack input, int metadata,
                                     boolean extended, boolean stronger) {
        alternatePotionFamily(id, compound, ingredient, input, metadata, extended, stronger);
        splash(id, compound, potion(metadata));
        if (extended) splash(id + "_extended", compound, potion(metadata | 64));
        if (stronger) splash(id + "_strong", compound, potion(metadata | 32));
    }

    private static void alternatePotionFamily(String id, String compound, Item ingredient, ItemStack input, int metadata,
                                              boolean extended, boolean stronger) {
        brew(id, compound, ingredient, null, input, potion(metadata));
        if (extended) {
            brew(id + "_extended", compound, ingredient, BTWItems.witchWart, input, potion(metadata | 64));
        }
        if (stronger) {
            brew(id + "_strong", compound, ingredient, Item.glowstone, input, potion(metadata | 32));
        }
    }

    private static void splash(String id, String compound, ItemStack input) {
        ItemStack output = input.copy();
        output.setItemDamage(PotionHelper.applyIngredient(input.getItemDamage(), PotionHelper.gunpowderEffect));
        brew("splash_" + id, compound, Item.gunpowder, null, input, output);
    }

    private static void brew(String id, String compound, Item ingredient, Item modifier, ItemStack input,
                             ItemStack output, SkillNode... extraSkills) {
        CompoundBrewingRecipe recipe = new CompoundBrewingRecipe(id, compound, output, new ItemStack(ingredient),
                modifier == null ? null : new ItemStack(modifier), input);
        BrewingStandRecipeManager.instance.addRecipe(recipe);
        SkillLockedCrafting.requireWorldSkills(recipe, NMSkillNodes.BRING_BREW_POWDER_8);
        SkillLockedCrafting.requireWorldSkills(recipe, extraSkills);
    }

    private static ItemStack potion(int metadata) {
        return new ItemStack(Item.potion, 1, metadata);
    }

    private static ItemStack makePotion(int metadata, int effectId, int duration) {
        ItemStack stack = new ItemStack(Item.potion, 1, metadata);
        NBTTagList effects = new NBTTagList();
        effects.appendTag(new PotionEffect(effectId, duration, 0).writeCustomPotionEffectToNBT(new NBTTagCompound()));
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag("CustomPotionEffects", effects);
        stack.setTagCompound(tag);
        return stack;
    }
}
