package com.itlesports.nightmaremode.expansion;

import btw.block.BTWBlocks;
import btw.crafting.recipe.RecipeManager;
import btw.item.BTWItems;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.block.tileEntities.TerrainExtractorTileEntity;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.skill.NMSkillNodes;
import com.itlesports.nightmaremode.skill.SkillLockedCrafting;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;

// crafting recipes for approved beta-4040 upgraded machinery, condensers, and extractors.
public final class IndustryRecipes {
    private IndustryRecipes() {}

    public static void register() {
        // mechanical transmission upgrades
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.reinforcedGearBox),
                new Object[]{"CN ", "NGN", " NP", 'G', BTWBlocks.gearBox, 'N', NMItems.nickelPlate,
                        'C', NMItems.cobaltIngot, 'P', NMItems.crystalPrecisionGear}),
                NMSkillNodes.BRING_GEARBOX_8, NMSkillNodes.BRING_CORESTEEL_PLATE_8, NMSkillNodes.BRING_COBALT_INGOT_8);
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.safetyClutch),
                new Object[]{"LS", "CR", " I", 'C', BTWBlocks.redstoneClutch, 'S', NMItems.signalAlloyPlate,
                        'L', NMItems.crystalLens, 'R', BTWItems.redstoneLatch, 'I', NMItems.cobaltIngot}),
                NMSkillNodes.BRING_REDSTONE_CLUTCH_1, NMSkillNodes.BRING_SIGNAL_ALLOY_PLATE_8);

        // alloy millstone ladder (platinum -> refined prismatic -> ender)
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.platinumMillstone),
                new Object[]{" P ", "GMG", " B ", 'P', NMItems.platinumIngot, 'M', NMBlocks.obsidianMillstone,
                        'G', NMItems.crystalPrecisionGear, 'B', NMBlocks.refractoryGraphiteBricks}),
                NMSkillNodes.BRING_PLATINUM_INGOT_8, NMSkillNodes.BRING_BREW_POWDER_8);
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.refinedPrismaticMillstone),
                new Object[]{"PBP", "GMG", "RHR", 'P', NMItems.prismaticPlate, 'B', NMItems.bloodIngot,
                        'M', NMBlocks.platinumMillstone, 'G', NMItems.crystalPrecisionGear,
                        'R', NMBlocks.refractoryGraphiteBricks, 'H', NMItems.lithiumHeatCompound}),
                NMSkillNodes.BRING_PRISMATIC_PLATE_8, NMSkillNodes.BRING_BLOOD_INGOT_16);
        SkillLockedCrafting.requireSkill(RecipeManager.addRecipe(new ItemStack(NMBlocks.enderMillstone),
                new Object[]{"PEP", "PMP", " B ", 'P', NMItems.phaseSteelPlate, 'E', NMItems.enderMechanism,
                        'M', NMBlocks.refinedPrismaticMillstone, 'B', NMBlocks.refractoryGraphiteBricks}),
                NMSkillNodes.BRING_PHASE_STEEL_PLATE_8);

        // saw ladder (platinum + diamond sidegrade -> blood -> steel -> deadzone -> ender)
        SkillLockedCrafting.requireSkill(RecipeManager.addRecipe(new ItemStack(NMBlocks.platinumSaw),
                new Object[]{"PPP", "NSG", 'P', NMItems.platinumIngot, 'N', NMItems.nickelMachinePart,
                        'S', BTWBlocks.saw, 'G', NMItems.crystalPrecisionGear}),
                NMSkillNodes.BRING_PLATINUM_INGOT_4);
        SkillLockedCrafting.requireSkill(RecipeManager.addRecipe(new ItemStack(NMBlocks.diamondSaw),
                new Object[]{"DDD", "NSG", 'D', BTWItems.diamondIngot, 'N', NMItems.nickelMachinePart,
                        'S', BTWBlocks.saw, 'G', NMItems.crystalPrecisionGear}),
                NMSkillNodes.BRING_DIAMOND_INGOT_8);
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.steelSaw),
                new Object[]{"SSS", "BWB", " R ", 'S', BTWItems.soulforgedSteelIngot, 'B', NMItems.bloodIngot,
                        'W', NMBlocks.bloodSaw, 'R', NMBlocks.refractoryGraphiteBricks}),
                NMSkillNodes.BRING_SOULFORGED_STEEL_INGOT_8, NMSkillNodes.BRING_BLOOD_INGOT_16);
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.deadzoneSaw),
                new Object[]{"DDD", "BWB", " R ", 'D', NMItems.deadzoneAlloyPlate, 'B', NMItems.bloodIngot,
                        'W', NMBlocks.steelSaw, 'R', NMBlocks.refractoryGraphiteBricks}),
                NMSkillNodes.BRING_DEADZONE_ALLOY_PLATE_8, NMSkillNodes.BRING_SOULFORGED_STEEL_INGOT_8);
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.enderSaw),
                new Object[]{"PPP", "EWE", " R ", 'P', NMItems.phaseSteelPlate, 'E', NMItems.enderMechanism,
                        'W', NMBlocks.deadzoneSaw, 'R', NMBlocks.refractoryGraphiteBricks}),
                NMSkillNodes.BRING_PHASE_STEEL_PLATE_8, NMSkillNodes.BRING_DEADZONE_ALLOY_PLATE_8);

        // alloy cistern ladder (platinum -> refined diamond -> blood -> steel -> phase steel)
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.platinumCistern),
                new Object[]{"PMP", "PCP", "BSB", 'P', NMItems.platinumIngot, 'C', Item.cauldron,
                        'M', NMItems.platinumMesh, 'S', NMItems.insulatedSeal, 'B', NMBlocks.refractoryGraphiteBricks}),
                NMSkillNodes.BRING_PLATINUM_INGOT_8, NMSkillNodes.BRING_BREW_POWDER_8);
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.refinedDiamondCistern),
                new Object[]{"DQD", "DCD", "BSB", 'D', NMItems.refinedDiamondIngot, 'Q', NMItems.quartzglassPlate,
                        'C', NMBlocks.platinumCistern, 'S', NMItems.insulatedSeal, 'B', NMBlocks.refractoryGraphiteBricks}),
                NMSkillNodes.BRING_REFINED_DIAMOND_INGOT, NMSkillNodes.BRING_BREW_POWDER_8);
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.bloodCistern),
                new Object[]{"BMB", "BCB", "PSP", 'B', NMItems.bloodIngot, 'M', NMItems.porousCeramic,
                        'C', NMBlocks.refinedDiamondCistern, 'S', NMItems.insulatedSeal, 'P', NMBlocks.refractoryGraphiteBricks}),
                NMSkillNodes.BRING_BLOOD_INGOT_16, NMSkillNodes.BRING_BREW_POWDER_8);
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.steelCistern),
                new Object[]{"SMS", "SCS", "BHB", 'S', BTWItems.soulforgedSteelIngot, 'M', NMItems.platinumMesh,
                        'C', NMBlocks.bloodCistern, 'H', NMItems.nickelHeatComponent, 'B', NMBlocks.refractoryGraphiteBricks}),
                NMSkillNodes.BRING_SOULFORGED_STEEL_INGOT_8, NMSkillNodes.BRING_BREW_POWDER_8);
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.phaseSteelCistern),
                new Object[]{"PEP", "PCP", "BSB", 'P', NMItems.phaseSteelPlate, 'E', NMItems.enderMechanism,
                        'C', NMBlocks.steelCistern, 'S', NMItems.insulatedSeal, 'B', NMBlocks.refractoryGraphiteBricks}),
                NMSkillNodes.BRING_PHASE_STEEL_PLATE_8, NMSkillNodes.BRING_BREW_POWDER_8);

        // alloy cauldron ladder (coresteel -> soulforged -> phase steel)
        SkillLockedCrafting.requireSkill(RecipeManager.addRecipe(new ItemStack(NMBlocks.coresteelCauldron),
                new Object[]{"PCP", " P ", 'C', BTWBlocks.cauldron, 'P', NMItems.coresteelPlate}),
                NMSkillNodes.BRING_CORESTEEL_PLATE_8);
        SkillLockedCrafting.requireSkill(RecipeManager.addRecipe(new ItemStack(NMBlocks.soulforgedCauldron),
                new Object[]{"SCS", " H ", 'C', NMBlocks.coresteelCauldron, 'S', BTWItems.soulforgedSteelIngot,
                        'H', NMItems.nickelHeatComponent}),
                NMSkillNodes.BRING_SOULFORGED_STEEL_INGOT_8);
        SkillLockedCrafting.requireSkill(RecipeManager.addRecipe(new ItemStack(NMBlocks.phaseSteelCauldron),
                new Object[]{"PCP", " E ", 'C', NMBlocks.soulforgedCauldron, 'P', NMItems.phaseSteelPlate,
                        'E', NMItems.enderMechanism}),
                NMSkillNodes.BRING_PHASE_STEEL_PLATE_8);

        // metal-affinity anvils
        SkillLockedCrafting.requireSkill(RecipeManager.addRecipe(new ItemStack(NMBlocks.coresteelAnvil),
                new Object[]{"CCC", " A ", "PPP", 'C', NMItems.coresteelIngot, 'P', NMItems.coresteelPlate,
                        'A', NMBlocks.ironAnvil}),
                NMSkillNodes.BRING_CORESTEEL_PLATE_8);
        SkillLockedCrafting.requireSkill(RecipeManager.addRecipe(new ItemStack(NMBlocks.platinumAnvil),
                new Object[]{"PPP", " A ", "PGP", 'P', NMItems.platinumIngot, 'G', NMItems.crystalPrecisionGear,
                        'A', NMBlocks.coresteelAnvil}),
                NMSkillNodes.BRING_PLATINUM_INGOT_8);

        // upgraded 24/7 solar drying cabinet
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.diamondSolarCabinet),
                new Object[]{"DQD", "QSQ", "GRG", 'D', BTWItems.diamondIngot, 'Q', NMItems.quartzglassPlate,
                        'S', NMBlocks.solarCabinet, 'G', Item.glowstone, 'R', NMItems.signalAlloyPlate}),
                NMSkillNodes.BRING_DIAMOND_INGOT_8, NMSkillNodes.BRING_BREW_POWDER_8);

        // late forges and crucibles (deadzone/ender forge, soulforged/ender crucible)
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.deadzoneForge),
                new Object[]{"DPD", "DFD", "RHR", 'D', NMItems.deadzoneAlloyPlate, 'P', NMItems.porousCeramic,
                        'F', NMBlocks.tungstenForge, 'R', NMBlocks.refractoryGraphiteBricks, 'H', NMItems.nickelHeatComponent}),
                NMSkillNodes.BRING_DEADZONE_ALLOY_PLATE_8, NMSkillNodes.BRING_BREW_POWDER_8);
        SkillLockedCrafting.requireSkill(RecipeManager.addRecipe(new ItemStack(NMBlocks.enderForge),
                new Object[]{"PEP", "PFP", "RHR", 'P', NMItems.phaseSteelPlate, 'E', NMItems.enderMechanism,
                        'F', NMBlocks.deadzoneForge, 'R', NMBlocks.refractoryGraphiteBricks, 'H', NMItems.nickelHeatComponent}),
                NMSkillNodes.BRING_PHASE_STEEL_PLATE_8);
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.soulforgedCrucible),
                new Object[]{"SCS", "RHR", 'S', BTWItems.soulforgedSteelIngot, 'C', BTWBlocks.crucible,
                        'R', NMBlocks.refractoryGraphiteBricks, 'H', NMItems.nickelHeatComponent}),
                NMSkillNodes.BRING_SOULFORGED_STEEL_INGOT_8, NMSkillNodes.BRING_BREW_POWDER_8);
        SkillLockedCrafting.requireSkill(RecipeManager.addRecipe(new ItemStack(NMBlocks.enderCrucible),
                new Object[]{"PCP", " E ", 'P', NMItems.phaseSteelPlate, 'C', NMBlocks.soulforgedCrucible,
                        'E', NMItems.enderMechanism}),
                NMSkillNodes.BRING_PHASE_STEEL_PLATE_8);

        // tier 2 cobalt deep-core terrain extractors
        for (int type = 0; type < 5; ++type) {
            SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.deepCoreExtractor, 1, type),
                    new Object[]{"PNP", " E ", " G ", 'P', NMItems.cobaltPlate, 'N', NMItems.nickelMachinePart,
                            'G', BTWBlocks.gearBox, 'E', new ItemStack(NMBlocks.terrainExtractor, 1, type)}),
                    NMSkillNodes.BRING_COBALT_PLATE_8,
                    TerrainExtractorTileEntity.requiredSkill(type));
        }

        // tiered blood and eclipse condensers (mob-farm drop automation)
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.bloodCondenser),
                new Object[]{"BPB", "OCO", "BKB", 'B', NMItems.bloodIngot, 'P', NMItems.nickelPlate,
                        'O', NMItems.bloodOrb, 'C', BTWBlocks.chest, 'K', NMItems.porousCeramic}),
                NMSkillNodes.BRING_BLOOD_INGOT_16, NMSkillNodes.BRING_BLOOD_ORB_64);
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.steelBloodCondenser),
                new Object[]{"SPS", "BCB", "SSS", 'S', BTWItems.soulforgedSteelIngot, 'P', NMItems.cobaltPlate,
                        'B', NMItems.bloodIngot, 'C', NMBlocks.bloodCondenser}),
                NMSkillNodes.BRING_SOULFORGED_STEEL_INGOT_8, NMSkillNodes.BRING_BLOOD_ORB_64);
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.darkBloodCondenser),
                new Object[]{"DBD", "DCD", "DDD", 'D', NMItems.darkIngot, 'B', NMItems.bloodIngot,
                        'C', NMBlocks.steelBloodCondenser}),
                NMSkillNodes.BRING_DARK_INGOT_8, NMSkillNodes.BRING_BLOOD_ORB_64);

        SkillLockedCrafting.requireSkill(RecipeManager.addRecipe(new ItemStack(NMBlocks.eclipseCondenser),
                new Object[]{"PLP", "GCG", "PPP", 'P', NMItems.signalAlloyPlate, 'L', NMItems.crystalLens,
                        'G', NMItems.quartzglassPlate, 'C', BTWBlocks.chest}),
                NMSkillNodes.ENTER_POST_DRAGON_ERA);
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.quicksilverEclipseCondenser),
                new Object[]{"QLQ", "QCQ", "QQQ", 'Q', NMItems.sealedQuicksilverPlate, 'L', NMItems.crystalLens,
                        'C', NMBlocks.eclipseCondenser}),
                NMSkillNodes.BRING_SEALED_QUICKSILVER_PLATE_4, NMSkillNodes.ENTER_POST_DRAGON_ERA);
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.phaseEclipseCondenser),
                new Object[]{"PEP", "PCP", "PPP", 'P', NMItems.phaseSteelPlate, 'E', NMItems.enderMechanism,
                        'C', NMBlocks.quicksilverEclipseCondenser}),
                NMSkillNodes.BRING_PHASE_STEEL_PLATE_8, NMSkillNodes.ENTER_POST_DRAGON_ERA);

        // industrial alchemical column (upgraded brewing stand)
        SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(NMBlocks.alchemicalColumn),
                new Object[]{"GMG", "SIS", "PCP", 'G', NMItems.quartzglassPlate, 'M', NMItems.platinumMesh,
                        'S', NMItems.insulatedSeal, 'I', NMBlocks.brewingInterface, 'P', NMItems.cobaltPlate,
                        'C', Item.brewingStand}),
                NMSkillNodes.BRING_PLATINUM_INGOT_8, NMSkillNodes.BRING_BREW_POWDER_8);
    }
}
