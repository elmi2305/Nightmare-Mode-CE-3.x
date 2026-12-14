package com.itlesports.nightmaremode.integration.emi;

import btw.item.BTWItems;
import btw.item.BTWTags;
import api.item.tag.TagInstance;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.block.blocks.templates.NMBlock;
import com.itlesports.nightmaremode.crafting.manager.BrewingStandRecipeManager;
import com.itlesports.nightmaremode.crafting.manager.CisternRecipeManager;
import com.itlesports.nightmaremode.crafting.manager.EnderAssemblerRecipeManager;
import com.itlesports.nightmaremode.crafting.manager.HammerCraftingManager;
import com.itlesports.nightmaremode.crafting.manager.MiscRecipeManager;
import com.itlesports.nightmaremode.crafting.manager.WashingRecipeManager;
import com.itlesports.nightmaremode.crafting.recipe.types.CisternRecipe;
import com.itlesports.nightmaremode.crafting.recipe.types.EnderAssemblerRecipe;
import com.itlesports.nightmaremode.crafting.recipe.types.BrewingStandRecipe;
import com.itlesports.nightmaremode.crafting.recipe.types.CisternCompoundRecipe;
import com.itlesports.nightmaremode.crafting.recipe.types.CompoundBrewingRecipe;
import com.itlesports.nightmaremode.crafting.recipe.types.HammerRecipe;
import com.itlesports.nightmaremode.crafting.recipe.types.MiscRecipe;
import com.itlesports.nightmaremode.crafting.recipe.types.WashingRecipe;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.NMTags;
import com.itlesports.nightmaremode.mixin.EmiDataAccessor;
import com.itlesports.nightmaremode.util.NMFields;
import emi.dev.emi.emi.api.EmiRegistry;
import emi.dev.emi.emi.api.plugin.BTWPlugin;
import emi.dev.emi.emi.api.recipe.EmiRecipeCategory;
import emi.dev.emi.emi.api.recipe.EmiCraftingRecipe;
import emi.dev.emi.emi.api.stack.EmiIngredient;
import emi.dev.emi.emi.api.stack.EmiStack;
import emi.dev.emi.emi.data.EmiData;
import emi.dev.emi.emi.data.EmiRemoveFromIndex;
import emi.dev.emi.emi.recipe.EmiBrewingRecipe;
import emi.dev.emi.emi.recipe.btw.EmiProgressiveRecipe;
import emi.dev.emi.emi.runtime.EmiHidden;
import emi.shims.java.com.unascribed.retroemi.RetroEMI;
import net.minecraft.src.Block;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import net.minecraft.src.ResourceLocation;
import java.util.ArrayList;
import java.util.List;

public final class NightmareEmiRegistry {
    public static final EmiRecipeCategory CISTERN_CHEMISTRY = new EmiRecipeCategory(
            new ResourceLocation("nightmare", "cistern_chemistry"), new EmiCompoundStack(CisternCompoundRecipe.POTION_BASE, 1));
    public static final EmiRecipeCategory COMPOUND_BREWING = new EmiRecipeCategory(
            new ResourceLocation("nightmare", "compound_brewing"), EmiStack.of(Item.brewingStand));
    public static final EmiRecipeCategory HAMMERING = new EmiRecipeCategory(
            new ResourceLocation("nightmare", "hammering"), EmiStack.of(NMItems.ironHammer));
    public static final EmiRecipeCategory CISTERN = new EmiRecipeCategory(
            new ResourceLocation("nightmare", "cistern"), EmiStack.of(Item.cauldron));
    public static final EmiRecipeCategory ENDER_ASSEMBLER = new EmiRecipeCategory(
            new ResourceLocation("nightmare", "ender_assembler"), EmiStack.of(NMBlocks.enderAssembler));
    public static final EmiRecipeCategory WASHING = new EmiRecipeCategory(
            new ResourceLocation("nightmare", "washing"), EmiStack.of(Item.bucketWater));
    public static final EmiRecipeCategory MISC = new EmiRecipeCategory(
            new ResourceLocation("nightmare", "misc"), EmiStack.of(Item.paper));
    public static final EmiRecipeCategory TUNGSTEN_FORGE = new EmiRecipeCategory(
            new ResourceLocation("nightmare", "tungsten_forge"), EmiStack.of(NMBlocks.tungstenForge));

    private NightmareEmiRegistry() {
    }

    public static void register(EmiRegistry registry) {
        unhideWoodenTools();
        unhideGimpArmor();
        unhideItem(BTWItems.paddedBoots);
        unhideItem(NMItems.grassSeeds);
        unhideItem(NMItems.mash);
        allowIngredientInRecipes(BTWItems.ancientProphecy);
        registerAliases();

        registry.addCategory(HAMMERING);
        registry.addCategory(CISTERN);
        registry.addCategory(CISTERN_CHEMISTRY);
        registry.addCategory(COMPOUND_BREWING);
        registry.addWorkstation(CISTERN_CHEMISTRY, EmiStack.of(Item.cauldron));
        registry.addWorkstation(CISTERN_CHEMISTRY, EmiStack.of(NMBlocks.platinumCistern));
        registry.addWorkstation(CISTERN_CHEMISTRY, EmiStack.of(NMBlocks.refinedDiamondCistern));
        registry.addWorkstation(CISTERN_CHEMISTRY, EmiStack.of(NMBlocks.bloodCistern));
        registry.addWorkstation(CISTERN_CHEMISTRY, EmiStack.of(NMBlocks.steelCistern));
        registry.addWorkstation(CISTERN_CHEMISTRY, EmiStack.of(NMBlocks.phaseSteelCistern));
        registry.addWorkstation(CISTERN_CHEMISTRY, EmiStack.of(NMBlocks.cisternDrain));
        registry.addWorkstation(COMPOUND_BREWING, EmiStack.of(Item.brewingStand));
        registry.addWorkstation(COMPOUND_BREWING, EmiStack.of(NMBlocks.alchemicalColumn));
        registry.addCategory(ENDER_ASSEMBLER);
        registry.addCategory(WASHING);
        registry.addCategory(MISC);
        registry.addCategory(TUNGSTEN_FORGE);
        registry.addWorkstation(TUNGSTEN_FORGE, EmiStack.of(NMBlocks.tungstenForge));
        registry.addWorkstation(TUNGSTEN_FORGE, EmiStack.of(NMBlocks.deadzoneForge));
        registry.addWorkstation(TUNGSTEN_FORGE, EmiStack.of(NMBlocks.enderForge));

        registry.addWorkstation(HAMMERING, EmiIngredient.of(NMTags.hammers));
        registry.addWorkstation(HAMMERING, EmiIngredient.of(NMTags.anvils));
        registry.addWorkstation(CISTERN, EmiStack.of(Item.cauldron));
        registry.addWorkstation(CISTERN, EmiStack.of(NMBlocks.platinumCistern));
        registry.addWorkstation(CISTERN, EmiStack.of(NMBlocks.refinedDiamondCistern));
        registry.addWorkstation(CISTERN, EmiStack.of(NMBlocks.bloodCistern));
        registry.addWorkstation(CISTERN, EmiStack.of(NMBlocks.steelCistern));
        registry.addWorkstation(CISTERN, EmiStack.of(NMBlocks.phaseSteelCistern));
        registry.addWorkstation(CISTERN, EmiStack.of(NMBlocks.cisternInterface));
        registry.addWorkstation(CISTERN, EmiStack.of(NMBlocks.cisternDrain));
        registry.addWorkstation(CISTERN, EmiStack.of(NMBlocks.cisternStirrer));
        registry.addWorkstation(ENDER_ASSEMBLER, EmiStack.of(NMBlocks.enderAssembler));
        registry.addWorkstation(WASHING, EmiStack.of(Item.bucketWater));

        registry.addDeferredRecipes(addRecipe -> {
            addRecipe.accept(new EmiTungstenForgeRecipe());
            addRecipe.accept(baiting("nickel", NMItems.nickelFishingPole, NMItems.nickelFishingPoleBaited));
            addRecipe.accept(baiting("iron", NMItems.ironFishingPole, NMItems.ironFishingPoleBaited));
            addRecipe.accept(baiting("diamond", NMItems.diamondFishingPole, NMItems.diamondFishingPoleBaited));
            addRecipe.accept(baiting("steel", NMItems.steelFishingPole, NMItems.steelFishingPoleBaited));
            addRecipe.accept(baiting("nether", NMItems.netherFishingRod, NMItems.netherFishingRodBaited));
            addRecipe.accept(baiting("tungsten", NMItems.tungstenFishingRod, NMItems.tungstenFishingRodBaited));
            for (Item rod : new Item[]{Item.fishingRod, BTWItems.baitedFishingRod, NMItems.nickelFishingPole, NMItems.nickelFishingPoleBaited,
                    NMItems.ironFishingPole, NMItems.ironFishingPoleBaited, NMItems.diamondFishingPole, NMItems.diamondFishingPoleBaited,
                    NMItems.steelFishingPole, NMItems.steelFishingPoleBaited, NMItems.netherFishingRod, NMItems.netherFishingRodBaited,
                    NMItems.tungstenFishingRod, NMItems.tungstenFishingRodBaited}) {
                addRecipe.accept(new EmiFishingAttachmentRecipe(rod));
            }
            int index = 0;
            for (HammerRecipe recipe : HammerCraftingManager.instance.getRecipes()) {
                addRecipe.accept(new EmiHammerRecipe(recipe, index++));
            }

            index = 0;
            for (CisternRecipe recipe : CisternRecipeManager.instance.getRecipes()) {
                if (recipe instanceof CisternCompoundRecipe compound) addRecipe.accept(new EmiCompoundRecipe(compound));
                else addRecipe.accept(new EmiCisternRecipe(recipe, index++));
            }

            index = 0;
            for (EnderAssemblerRecipe recipe : EnderAssemblerRecipeManager.instance.getRecipes()) {
                addRecipe.accept(new EmiEnderAssemblerRecipe(recipe, index++));
            }

            index = 0;
            for (WashingRecipe recipe : WashingRecipeManager.instance.getRecipes()) {
                addRecipe.accept(new EmiWashingRecipe(recipe, index++));
            }

            index = 0;
            for (MiscRecipe recipe : MiscRecipeManager.instance.getRecipes()) {
                addRecipe.accept(new EmiMiscRecipe(recipe, index++));
            }

            index = 0;
            for (BrewingStandRecipe recipe : BrewingStandRecipeManager.instance.getRecipes()) {
                if (recipe instanceof CompoundBrewingRecipe compound) {
                    addRecipe.accept(new EmiCompoundRecipe(compound));
                    continue;
                }
                addRecipe.accept(new EmiBrewingRecipe(
                        EmiStack.of(recipe.getBottleInput()),
                        createBrewingIngredient(recipe.getIngredient()),
                        EmiStack.of(recipe.getOutput()),
                        new ResourceLocation(NMFields.modID, "brewing_stand/" + index++)));
            }

        });
        // progressive crafting
        BTWPlugin.addRecipeSafe(registry, () -> new EmiProgressiveRecipe(new ResourceLocation(NMFields.modID, "wood_clump"), new ItemStack(NMItems.woodClump), new ItemStack(Item.stick)));
        BTWPlugin.addRecipeSafe(registry, () -> new EmiProgressiveRecipe(new ResourceLocation(NMFields.modID, "twig_sharpening"), new ItemStack(NMItems.twigSharpening), new ItemStack(NMItems.sharpTwig)));
        BTWPlugin.addRecipeSafe(registry, () -> new EmiProgressiveRecipe(new ResourceLocation(NMFields.modID, "sharp_twig_bark_wrapping"), new ItemStack(NMItems.sharpTwigBarkWrapping), new ItemStack(NMItems.sharpBarkTwig)));
        BTWPlugin.addRecipeSafe(registry, () -> new EmiProgressiveRecipe(new ResourceLocation(NMFields.modID, "clean_crystal_shard"), new ItemStack(NMItems.crystalCleanShard), new ItemStack(NMItems.crystalPolishedShard)));
        BTWPlugin.addRecipeSafe(registry, () -> new EmiProgressiveRecipe(new ResourceLocation(NMFields.modID, "fish_flesh"), new ItemStack(NMItems.fishFlesh), new ItemStack(NMItems.debonedRawFish)));
        BTWPlugin.addRecipeSafe(registry, () -> new EmiProgressiveRecipe(new ResourceLocation(NMFields.modID, "flint_axe_crafting"), new ItemStack(NMItems.flintAxeCrafting), new ItemStack(NMItems.flintAxe)));
        BTWPlugin.addRecipeSafe(registry, () -> new EmiProgressiveRecipe(new ResourceLocation(NMFields.modID, "crude_string_crafting"), new ItemStack(NMItems.crudeStringCrafting), new ItemStack(NMItems.crudeString)));
        BTWPlugin.addRecipeSafe(registry, () -> new EmiProgressiveRecipe(new ResourceLocation(NMFields.modID, "string_crafting"), new ItemStack(NMItems.stringCrafting), new ItemStack(Item.silk)));
        BTWPlugin.addRecipeSafe(registry, () -> new EmiProgressiveRecipe(new ResourceLocation(NMFields.modID, "wood_cup_crafting"), new ItemStack(NMItems.woodCupCrafting), new ItemStack(NMItems.woodCup)));
        BTWPlugin.addRecipeSafe(registry, () -> new EmiProgressiveRecipe(new ResourceLocation(NMFields.modID, "unshaped_wet_clay_brick"), new ItemStack(NMItems.unshapedWetClayBrick), new ItemStack(BTWItems.unfiredCrudeBrick)));
        BTWPlugin.addRecipeSafe(registry, () -> new EmiProgressiveRecipe(new ResourceLocation(NMFields.modID, "reed_peeling"), new ItemStack(NMItems.reedPeeling), new ItemStack(NMItems.reedStem)));
        BTWPlugin.addRecipeSafe(registry, () -> new EmiProgressiveRecipe(new ResourceLocation(NMFields.modID, "pighide_string_crafting"), new ItemStack(NMItems.pighideStringCrafting), new ItemStack(NMItems.pighideString)));

    }

    private static EmiCraftingRecipe baiting(String name, Item rod, Item baitedRod) {
        return new EmiCraftingRecipe(List.of(EmiStack.of(rod),
                EmiIngredient.of(new TagInstance(BTWTags.fishingBait, 1))),
                EmiStack.of(baitedRod), new ResourceLocation(NMFields.modID, "baiting/" + name), null);
    }

    private static void registerAliases() {
        addAliases(List.of("alias.nightmare.journal"), NMItems.journeyJournals);
        addAliases(List.of("alias.nightmare.gimp"), BTWItems.gimpHelmet, BTWItems.gimpChest,
                BTWItems.gimpLeggings, BTWItems.gimpBoots);
        addAliases(List.of("alias.nightmare.ender", "alias.nightmare.phase"),
                NMItems.enderSword, NMItems.enderPickaxe, NMItems.enderAxe, NMItems.enderShovel,
                NMItems.enderHoe, NMItems.enderHelmet, NMItems.enderChestplate,
                NMItems.enderLeggings, NMItems.enderBoots, NMItems.phaseSteelHorseArmor);
        addAliases(List.of("alias.nightmare.emerald", "alias.nightmare.verdant"),
                NMItems.verdantPickaxe, NMItems.verdantSword, NMItems.verdantHelmet,
                NMItems.verdantChestplate, NMItems.verdantLeggings, NMItems.verdantBoots);
        addAliases(List.of("alias.nightmare.oxygen"), NMItems.oxygenMask, NMItems.oxygenTank,
                NMItems.nickelWorkLeggings, NMItems.nickelWorkBoots,
                NMItems.divingMask, NMItems.divingTank, NMItems.sunHelmet,
                NMItems.sunChestplate, NMItems.sunLeggings, NMItems.sunBoots,
                NMItems.sunVisor, NMItems.sunReservoir);
        addAliases(List.of("alias.nightmare.solar", "alias.nightmare.radiation"),
                NMItems.sunHelmet, NMItems.sunChestplate, NMItems.sunLeggings,
                NMItems.sunBoots, NMItems.sunVisor, NMItems.sunReservoir);
        addAliases(List.of("alias.nightmare.nether"), NMItems.heatResistantHelmet,
                NMItems.heatResistantChestplate, NMItems.heatResistantLeggings,
                NMItems.heatResistantBoots);
    }

    private static void addAliases(List<String> keys, Item... items) {
        List<EmiIngredient> stacks = new ArrayList<>(items.length);
        for (Item item : items) {
            stacks.add(EmiStack.of(item));
        }
        EmiData.addAliases(stacks, keys);
    }

    private static void unhideWoodenTools() {
        unhideItem(Item.swordWood);
        unhideItem(Item.shovelWood);
        unhideItem(Item.pickaxeWood);
        unhideItem(Item.axeWood);
        unhideItem(Item.hoeWood);
        unhideItem(Item.minecartPowered);
    }

    private static void unhideGimpArmor() {
        unhideItem(BTWItems.gimpHelmet);
        unhideItem(BTWItems.gimpChest);
        unhideItem(BTWItems.gimpLeggings);
        unhideItem(BTWItems.gimpBoots);
    }

    private static EmiIngredient createBrewingIngredient(ItemStack stack) {
        return stack.getItemDamage() == BrewingStandRecipe.ANY_METADATA
                ? RetroEMI.wildcardIngredient(stack)
                : EmiStack.of(stack);
    }

    private static void unhideItem(Item item) {
        EmiStack stack = EmiStack.of(item);
        EmiRemoveFromIndex.removed.removeIf(hidden -> EmiIngredient.areEqual(hidden, stack));
        EmiDataAccessor.getHiddenStacks().removeIf(hidden -> EmiIngredient.areEqual(hidden, stack));
        EmiHidden.disabledStacks.removeIf(hidden -> EmiIngredient.areEqual(hidden, stack));
    }

    /**
     * Keeps a deliberately hidden item out of EMI's item index while allowing recipes that
     * consume it to survive EMI's disabled-ingredient recipe filter.
     */
    private static void allowIngredientInRecipes(Item item) {
        EmiStack stack = EmiStack.of(item);
        EmiDataAccessor.getHiddenStacks().removeIf(hidden -> EmiIngredient.areEqual(hidden, stack));
        EmiHidden.disabledStacks.removeIf(hidden -> EmiIngredient.areEqual(hidden, stack));

        EmiIngredient recipeIngredient = item.getHasSubtypes()
                ? RetroEMI.wildcardIngredient(new ItemStack(item, 1, Short.MAX_VALUE))
                : stack;
        if (EmiHidden.isDisabled(recipeIngredient)) {
            throw new IllegalStateException(
                    item.getUnlocalizedName() + " is still disabled as an EMI recipe ingredient");
        }
    }
}
