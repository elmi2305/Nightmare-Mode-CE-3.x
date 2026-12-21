package com.itlesports.nightmaremode.mixin;

import btw.block.BTWBlocks;
import btw.item.BTWItems;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.integration.emi.NightmareEmiRegistry;
import com.itlesports.nightmaremode.util.NMFields;
import emi.dev.emi.emi.EmiPort;
import emi.dev.emi.emi.api.EmiRegistry;
import emi.dev.emi.emi.api.recipe.BTWEmiRecipeCategories;
import emi.dev.emi.emi.api.recipe.EmiRecipe;
import emi.dev.emi.emi.api.recipe.EmiWorldInteractionRecipe;
import emi.dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import emi.dev.emi.emi.api.stack.EmiIngredient;
import emi.dev.emi.emi.api.stack.EmiStack;
import emi.dev.emi.emi.api.plugin.BTWPlugin;
import emi.dev.emi.emi.recipe.btw.EmiProgressiveRecipe;
import net.minecraft.src.Block;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import net.minecraft.src.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(BTWPlugin.class)
public abstract class BTWPluginMixin {
    @Shadow protected abstract void info(EmiRegistry registry, Item item, String info);
    @Shadow protected abstract void info(EmiRegistry registry, Block block, String info);
    @Shadow protected abstract void info(EmiRegistry registry, Item item, int metadata, String info);
    @Shadow protected abstract void info(EmiRegistry registry, Block block, int metadata, String info);

    @Inject(method = "register", at = @At("TAIL"), remap = false)
    private void registerNightmareRecipes(EmiRegistry registry, CallbackInfo ci) {
        registry.removeRecipes(recipe -> recipe instanceof emi.dev.emi.emi.recipe.btw.EmiHopperRecipe
                && recipe.getId() != null && recipe.getId().getResourcePath().endsWith("/souls"));
        registry.removeRecipes(recipe -> new ResourceLocation("btw", "web_untangling").equals(recipe.getId()));
        NightmareEmiRegistry.register(registry);
        for (Block cauldron : List.of(NMBlocks.coresteelCauldron, NMBlocks.soulforgedCauldron, NMBlocks.phaseSteelCauldron)) {
            registry.addWorkstation(BTWEmiRecipeCategories.CAULDRON, EmiStack.of(cauldron));
            registry.addWorkstation(BTWEmiRecipeCategories.STOKED_CAULDRON, EmiStack.of(cauldron));
        }
        for (Block crucible : List.of(NMBlocks.soulforgedCrucible, NMBlocks.enderCrucible)) {
            registry.addWorkstation(BTWEmiRecipeCategories.CRUCIBLE, EmiStack.of(crucible));
            registry.addWorkstation(BTWEmiRecipeCategories.STOKED_CRUCIBLE, EmiStack.of(crucible));
        }
        for (Block millstone : List.of(NMBlocks.obsidianMillstone, NMBlocks.platinumMillstone,
                NMBlocks.refinedPrismaticMillstone, NMBlocks.enderMillstone)) {
            registry.addWorkstation(BTWEmiRecipeCategories.MILLSTONE, EmiStack.of(millstone));
        }
        for (Block forge : List.of(NMBlocks.tungstenForge, NMBlocks.deadzoneForge, NMBlocks.enderForge)) {
            registry.addWorkstation(VanillaEmiRecipeCategories.SMELTING, EmiStack.of(forge));
        }
        BTWPlugin.addRecipeSafe(registry, () -> new EmiProgressiveRecipe(
                new ResourceLocation(NMFields.modID, "web_untangling"),
                new ItemStack(BTWItems.webUntangling), new ItemStack(NMItems.spiderSilk)));
    }

    @Inject(method = "addWorldRecipes", at = @At("TAIL"), remap = false)
    private void correctWorldInteractionRecipes(EmiRegistry registry, CallbackInfo ci) {
        List<EmiStack> logTools = getLogConversionTools();
        List<EmiStack> stumpTools = getStumpConversionTools();
        List<EmiStack> logs = getLogs();

        registry.addRecipe(EmiWorldInteractionRecipe.builder().id(worldRecipeId("crafting_stump"))
                .leftInput(EmiIngredient.of(stumpTools)).rightInput(EmiIngredient.of(logs), false, sw -> {
                    sw.appendTooltip(EmiPort.translatable("emi.world_interaction.btw.crafting_stump"));
                    return sw;
                }).output(EmiStack.of(BTWBlocks.workStump)).supportsRecipeTree(false).build());

        registry.addRecipe(EmiWorldInteractionRecipe.builder().id(worldRecipeId("string_from_web"))
                .leftInput(EmiStack.of(BTWItems.sharpStone)).rightInput(EmiStack.of(BTWBlocks.web), false)
                .output(EmiStack.of(NMItems.spiderSilk)).supportsRecipeTree(true).build());

        registry.addRecipe(EmiWorldInteractionRecipe.builder().id(worldRecipeId("brick_sundrying"))
                .leftInput(EmiStack.of(BTWItems.unfiredCrudeBrick)).rightInput(EmiStack.of(Item.pocketSundial), false, sw -> {
                    sw.appendTooltip(EmiPort.literal("Requires 36,000 ticks of direct daylight (about three full sunny days)."));
                    return sw;
                }).output(EmiStack.of(Item.brick)).supportsRecipeTree(true).build());

        registry.addRecipe(EmiWorldInteractionRecipe.builder().id(worldRecipeId("cup_of_sap"))
                .leftInput(EmiStack.of(NMItems.woodCup)).rightInput(EmiStack.of(NMBlocks.sapTap), false)
                .output(EmiStack.of(NMItems.cupOfSap)).supportsRecipeTree(true).build());

        List<EmiStack> sapTapLogs = new ArrayList<>(logs);
        sapTapLogs.add(EmiStack.of(BTWBlocks.bloodWoodLog));
        for (com.itlesports.nightmaremode.worldgen.JourneyBiome tree : com.itlesports.nightmaremode.worldgen.JourneyBiome.values()) {
            replaceLogInteractionRecipe(registry, tree.name().toLowerCase(java.util.Locale.ROOT) + "_bark_from_chiseling",
                    logTools, List.of(EmiStack.of(tree.logBlock())), EmiStack.of(tree.logBlock().bark),
                    "emi.world_interaction.btw.bark_from_chiseling");
            Item resin = com.itlesports.nightmaremode.block.blocks.BlockSapTap.resin(tree.logBlock().blockID);
            if (resin == null) continue;
            sapTapLogs.add(EmiStack.of(tree.logBlock()));
            registry.addRecipe(EmiWorldInteractionRecipe.builder().id(worldRecipeId("sap_" + tree.name().toLowerCase(java.util.Locale.ROOT)))
                    .leftInput(EmiStack.of(NMItems.woodCup)).rightInput(EmiStack.of(tree.logBlock()), false)
                    .rightInput(EmiStack.of(NMBlocks.sapTap), false)
                    .output(EmiStack.of(resin)).supportsRecipeTree(false).build());
        }
        registry.addRecipe(EmiWorldInteractionRecipe.builder().id(worldRecipeId("sap_tap_from_drilling"))
                .leftInput(EmiStack.of(NMItems.drill)).rightInput(EmiIngredient.of(sapTapLogs), false)
                .output(EmiStack.of(NMBlocks.sapTap)).supportsRecipeTree(false).build());

        replaceLogInteractionRecipe(registry, "shaft_from_chiseling", logTools, logs, EmiStack.of(Item.stick),
                "emi.world_interaction.btw.shaft_from_chiseling");
        replaceLogInteractionRecipe(registry, "sawdust_from_chiseling", logTools, logs, EmiStack.of(BTWItems.sawDust),
                "emi.world_interaction.btw.sawdust_from_chiseling");
        replaceLogInteractionRecipe(registry, "oak_bark_from_chiseling", logTools,
                List.of(EmiStack.of(new ItemStack(Block.wood, 1, 0))), EmiStack.of(new ItemStack(BTWItems.bark, 1, 0)),
                "emi.world_interaction.btw.bark_from_chiseling");
        replaceLogInteractionRecipe(registry, "spruce_bark_from_chiseling", logTools,
                List.of(EmiStack.of(new ItemStack(Block.wood, 1, 1))), EmiStack.of(new ItemStack(BTWItems.bark, 1, 1)),
                "emi.world_interaction.btw.bark_from_chiseling");
        replaceLogInteractionRecipe(registry, "birch_bark_from_chiseling", logTools,
                List.of(EmiStack.of(new ItemStack(Block.wood, 1, 2))), EmiStack.of(new ItemStack(BTWItems.bark, 1, 2)),
                "emi.world_interaction.btw.bark_from_chiseling");
        replaceLogInteractionRecipe(registry, "jungle_bark_from_chiseling", logTools,
                List.of(EmiStack.of(new ItemStack(Block.wood, 1, 3))), EmiStack.of(new ItemStack(BTWItems.bark, 1, 3)),
                "emi.world_interaction.btw.bark_from_chiseling");
        registry.addRecipe(EmiWorldInteractionRecipe.builder().id(worldRecipeId("wood_clump_from_chiseling"))
                .leftInput(EmiIngredient.of(logTools)).rightInput(EmiIngredient.of(logs), false)
                .output(EmiStack.of(new ItemStack(NMItems.woodClump, 1, 119))).supportsRecipeTree(true).build());

        replaceStoneBrickRecipe(registry, "stone_brick_from_chiseling", EmiIngredient.of(List.of(
                EmiStack.of(BTWItems.ironChisel), EmiStack.of(BTWItems.diamondChisel))), 0);
        replaceStoneBrickRecipe(registry, "deepslate_brick_from_chiseling", EmiIngredient.of(List.of(
                EmiStack.of(BTWItems.ironChisel), EmiStack.of(BTWItems.diamondChisel))), 1);
        replaceStoneBrickRecipe(registry, "blackstone_brick_from_chiseling", EmiStack.of(BTWItems.diamondChisel), 2);
    }

    @Unique
    private static void replaceLogInteractionRecipe(EmiRegistry registry, String id, List<EmiStack> tools,
                                                    List<EmiStack> logs, EmiStack output, String tooltip) {
        registry.addRecipe(EmiWorldInteractionRecipe.builder().id(worldRecipeId(id))
                .leftInput(EmiIngredient.of(tools)).rightInput(EmiIngredient.of(logs), false, sw -> {
                    sw.appendTooltip(EmiPort.translatable(tooltip));
                    return sw;
                }).output(output).supportsRecipeTree(true).build());
    }

    @Unique
    private static void replaceStoneBrickRecipe(EmiRegistry registry, String id, EmiIngredient chisel, int strata) {
        registry.addRecipe(EmiWorldInteractionRecipe.builder().id(worldRecipeId(id))
                .leftInput(chisel).rightInput(EmiStack.of(new ItemStack(Block.stone, 1, strata)), false)
                .output(EmiStack.of(NMItems.roughStoneBrick)).supportsRecipeTree(true).build());
    }

    @Unique
    private static ResourceLocation worldRecipeId(String name) {
        return new ResourceLocation("emi", "/world/block_interaction/btw/" + name);
    }

    @Redirect(method = "addWorldRecipes", at = @At(value = "INVOKE",
            target = "Lemi/dev/emi/emi/api/EmiRegistry;addRecipe(Lemi/dev/emi/emi/api/recipe/EmiRecipe;)V"), remap = false)
    private void replaceModifiedWorldRecipes(EmiRegistry registry, EmiRecipe recipe) {
        ResourceLocation id = recipe.getId();
        if (id == null || !isModifiedWorldRecipe(id.getResourcePath())) {
            registry.addRecipe(recipe);
        }
    }

    @Unique
    private static boolean isModifiedWorldRecipe(String path) {
        return path.equals("/world/block_interaction/btw/crafting_stump")
                || path.equals("/world/block_interaction/btw/string_from_web")
                || path.equals("/world/block_interaction/btw/brick_sundrying")
                || path.equals("/world/block_interaction/btw/shaft_from_chiseling")
                || path.equals("/world/block_interaction/btw/sawdust_from_chiseling")
                || path.equals("/world/block_interaction/btw/oak_bark_from_chiseling")
                || path.equals("/world/block_interaction/btw/spruce_bark_from_chiseling")
                || path.equals("/world/block_interaction/btw/birch_bark_from_chiseling")
                || path.equals("/world/block_interaction/btw/jungle_bark_from_chiseling")
                || path.equals("/world/block_interaction/btw/stone_brick_from_chiseling")
                || path.equals("/world/block_interaction/btw/deepslate_brick_from_chiseling")
                || path.equals("/world/block_interaction/btw/blackstone_brick_from_chiseling");
    }

    @Unique
    private static List<EmiStack> getLogs() {
        ArrayList<ItemStack> logs = new ArrayList<>();
        Block.wood.getSubBlocks(Block.wood.blockID, Block.wood.getCreativeTabToDisplayOn(), logs);
        return logs.stream().map(EmiStack::of).toList();
    }

    @Unique
    private static List<EmiStack> getLogConversionTools() {
        return List.of(
                EmiStack.of(NMItems.sharpTwig),
                EmiStack.of(NMItems.sharpBarkTwig),
                EmiStack.of(BTWItems.pointyStick),
                EmiStack.of(BTWItems.sharpStone),
                EmiStack.of(BTWItems.ironChisel),
                EmiStack.of(BTWItems.diamondChisel));
    }

    @Unique
    private static List<EmiStack> getStumpConversionTools() {
        return List.of(EmiStack.of(BTWItems.ironChisel), EmiStack.of(BTWItems.diamondChisel));
    }

    @Inject(method = "addInfoRecipes", at = @At("TAIL"),remap = false)
    private void addNightmareInfo(EmiRegistry registry, CallbackInfo ci){
        this.info(registry, NMItems.verdantPickaxe, 0, "nm.verdantPickaxe.info");
        this.info(registry, NMItems.verdantSword, 0, "nm.verdantSword.info");
        this.info(registry, NMItems.hellGem, 0, "nm.hellGem.info");
        this.info(registry, NMItems.signalAnvilUpgrade, 0, "nm.signalAnvilUpgrade.info");
        this.info(registry, NMItems.bloodAnvilUpgrade, 0, "nm.bloodAnvilUpgrade.info");
        this.info(registry, NMItems.deadzoneAnvilUpgrade, 0, "nm.deadzoneAnvilUpgrade.info");
        this.info(registry, NMItems.phaseAnvilUpgrade, 0, "nm.phaseAnvilUpgrade.info");
        this.info(registry, NMItems.quartzDust, 0, "nm.quartzDust.info");
        this.info(registry, NMItems.rpg, 0, "nm.rpg.info");
        this.info(registry, NMItems.rifle, 0, "nm.rifle.info");
        this.info(registry, NMItems.bandage, 0, "nm.bandage.info");
        this.info(registry, NMItems.witchLocator, 0, "nm.alchemydust.info");
        this.info(registry, NMItems.ironKnittingNeedles, 0, "nm.ironneedles.info");
        this.info(registry, NMItems.bloodOrb, 0, "nm.bloodorb.info");
        this.info(registry, NMItems.bloodPickaxe, 0, "nm.bloodpickaxe.info");
        this.info(registry, NMItems.bloodAxe, 0, "nm.bloodtool.info");
        this.info(registry, NMItems.bloodShovel, 0, "nm.bloodtool.info");
        this.info(registry, NMItems.bloodHoe, 0, "nm.bloodtool.info");
        this.info(registry, NMItems.bloodSword, 0, "nm.bloodsword.info");
        this.info(registry, NMItems.bloodHelmet, 0, "nm.bloodarmor.info");
        this.info(registry, NMItems.bloodChestplate, 0, "nm.bloodarmor.info");
        this.info(registry, NMItems.bloodLeggings, 0, "nm.bloodarmor.info");
        this.info(registry, NMItems.bloodBoots, 0, "nm.bloodarmor.info");
        this.info(registry, NMItems.darksunFragment, 0, "nm.eclipseshard.info");
        this.info(registry, NMItems.magicFeather, 0, "nm.magicFeather.info");
        this.info(registry, NMItems.elementalRod, 0, "nm.elementalRod.info");
        this.info(registry, NMItems.highSpeedMinecart, 0, "nm.highSpeedCart.info");
        this.info(registry, NMItems.highSpeedChestMinecart, 0, "nm.highSpeedCart.info");
        this.info(registry, Item.minecartPowered, 0, "nm.furnaceCart.info");
        this.info(registry, NMItems.highSpeedFurnaceMinecart, 0, "nm.highSpeedEngine.info");
        this.info(registry, NMItems.bloodMilk, 0, "nm.bloodMilk.info");
        this.info(registry, NMItems.creeperChop, 0, "nm.creeperChop.info");
        this.info(registry, NMItems.voidSack, 0, "nm.voidSack.info");
        this.info(registry, NMItems.charredFlesh, 0, "nm.charredFlesh.info");
        this.info(registry, NMItems.spiderFangs, 0, "nm.spiderFangs.info");
        this.info(registry, NMItems.fireRod, 0, "nm.fireRod.info");
        this.info(registry, NMItems.waterRod, 0, "nm.waterRod.info");
        this.info(registry, NMItems.sulfur, 0, "nm.sulfur.info");
        this.info(registry, NMItems.creeperTear, 0, "nm.creeperTear.info");
        this.info(registry, NMItems.silverLump, 0, "nm.silverLump.info");
        this.info(registry, NMItems.witheredBone, 0, "nm.witheredBone.info");
        this.info(registry, NMItems.voidMembrane, 0, "nm.voidMembrane.info");
        this.info(registry, NMItems.decayedFlesh, 0, "nm.decayedFlesh.info");
        this.info(registry, NMItems.ghastTentacle, 0, "nm.ghastTentacle.info");
        this.info(registry, NMItems.shadowRod, 0, "nm.shadowRod.info");
        this.info(registry, NMItems.speedCoil, 0, "nm.speedCoil.info");
        this.info(registry, NMItems.starOfTheBloodGod, 0, "nm.bloodstar.info");
        this.info(registry, NMItems.calamari, 0, "nm.calamari.info");
        this.info(registry, NMItems.eclipseBow, 0, "nm.eclipsebow.info");
        this.info(registry, NMItems.magicArrow, 0, "nm.magicarrow.info");
        this.info(registry, NMItems.mackerel, 0, "fishing.habitat.mackerel");
        this.info(registry, NMItems.cod, 0, "fishing.habitat.cod");
        this.info(registry, NMItems.tuna, 0, "fishing.habitat.tuna");
        this.info(registry, NMItems.swordfish, 0, "fishing.habitat.swordfish");
        this.info(registry, NMItems.bass, 0, "fishing.habitat.bass");
        this.info(registry, NMItems.trout, 0, "fishing.habitat.trout");
        this.info(registry, NMItems.carp, 0, "fishing.habitat.carp");
        this.info(registry, NMItems.goldenCarp, 0, "fishing.habitat.goldenCarp");
        this.info(registry, NMItems.mudfish, 0, "fishing.habitat.mudfish");
        this.info(registry, NMItems.catfish, 0, "fishing.habitat.catfish");
        this.info(registry, NMItems.swampEel, 0, "fishing.habitat.swampEel");
        this.info(registry, NMItems.alligatorGar, 0, "fishing.habitat.alligatorGar");
        this.info(registry, NMItems.piranha, 0, "fishing.habitat.piranha");
        this.info(registry, NMItems.neonTetra, 0, "fishing.habitat.neonTetra");
        this.info(registry, NMItems.jungleCatfish, 0, "fishing.habitat.jungleCatfish");
        this.info(registry, NMItems.arapaima, 0, "fishing.habitat.arapaima");
        this.info(registry, NMItems.salmon, 0, "fishing.habitat.salmon");
        this.info(registry, NMItems.perch, 0, "fishing.habitat.perch");
        this.info(registry, NMItems.icefish, 0, "fishing.habitat.icefish");
        this.info(registry, NMItems.frostfish, 0, "fishing.habitat.frostfish");
        this.info(registry, NMItems.desertMinnow, 0, "fishing.habitat.desertMinnow");
        this.info(registry, NMItems.sandfish, 0, "fishing.habitat.sandfish");
        this.info(registry, NMItems.tilapia, 0, "fishing.habitat.tilapia");
        this.info(registry, NMItems.duneKoi, 0, "fishing.habitat.duneKoi");
        this.info(registry, NMItems.lavafish, 0, "fishing.habitat.lavafish");
        this.info(registry, NMItems.jellyfish, 0, "fishing.habitat.jellyfish");
        this.info(registry, NMItems.babySquid, 0, "fishing.habitat.babySquid");
        this.info(registry, NMItems.blobfish, 0, "fishing.habitat.blobfish");
        this.info(registry, NMItems.anglerfish, 0, "fishing.habitat.anglerfish");
        this.info(registry, NMItems.oarfish, 0, "fishing.habitat.oarfish");
        this.info(registry, NMItems.electricEel, 0, "fishing.habitat.electricEel");
        this.info(registry, NMItems.pufferfish, 0, "fishing.habitat.pufferfish");
        this.info(registry, NMItems.sunfish, 0, "fishing.habitat.sunfish");
        this.info(registry, NMItems.stonefish, 0, "fishing.habitat.stonefish");
        this.info(registry, NMItems.lionfish, 0, "fishing.habitat.lionfish");
        this.info(registry, NMItems.giantSquidMantle, 0, "fishing.habitat.giantSquidMantle");
        this.info(registry, NMItems.pearl, 0, "fishing.habitat.pearl");
        this.info(registry, NMItems.nickelFishingPole, 0, "fishing.rod.nickelFishingPole");
        this.info(registry, NMItems.nickelFishingPoleBaited, 0, "fishing.rod.nickelFishingPole");
        this.info(registry, NMItems.ironFishingPole, 0, "fishing.rod.ironFishingPole");
        this.info(registry, NMItems.ironFishingPoleBaited, 0, "fishing.rod.ironFishingPole");
        this.info(registry, NMItems.diamondFishingPole, 0, "fishing.rod.diamondFishingPole");
        this.info(registry, NMItems.diamondFishingPoleBaited, 0, "fishing.rod.diamondFishingPole");
        this.info(registry, NMItems.steelFishingPole, 0, "fishing.rod.steelFishingPole");
        this.info(registry, NMItems.steelFishingPoleBaited, 0, "fishing.rod.steelFishingPole");
        this.info(registry, NMItems.netherFishingRod, 0, "fishing.rod.netherFishingRod");
        this.info(registry, NMItems.netherFishingRodBaited, 0, "fishing.rod.netherFishingRod");
        this.info(registry, NMItems.tungstenFishingRod, 0, "fishing.rod.tungstenFishingRod");
        this.info(registry, NMItems.tungstenFishingRodBaited, 0, "fishing.rod.tungstenFishingRod");
        this.info(registry, Item.fishingRod, 0, "fishing.rod.vanilla");
        this.info(registry, BTWItems.baitedFishingRod, 0, "fishing.rod.vanilla");
        this.info(registry, NMItems.fishingBellUpgrade, 0, "fishing.upgrade.bell");
        this.info(registry, NMItems.fishingLureUpgrade, 0, "fishing.upgrade.lure");
        this.info(registry, NMItems.fishingAutoReelUpgrade, 0, "fishing.upgrade.reel");
        this.info(registry, NMItems.rareFishLureUpgrade, 0, "fishing.upgrade.rare");
        this.info(registry, NMItems.twinHookUpgrade, 0, "fishing.upgrade.twin");
        this.info(registry, NMItems.depthWinchUpgrade, 0, "fishing.upgrade.winch");
        this.info(registry, NMItems.wideHookUpgrade, 0, "fishing.upgrade.wide_hook");
        this.info(registry, NMItems.fishingSkimmerUpgrade, 0, "fishing.upgrade.skimmer");
        this.info(registry, NMItems.botanicalSieve, 0, "journey.botany_filter");
        this.info(registry, NMItems.oreMesh, 0, "journey.ore_filter");
        this.info(registry, NMItems.slagGrate, 0, "journey.slag_filter");
        this.info(registry, NMItems.cinderStalkSeeds, 0, "journey.cinder_stalk");
        this.info(registry, NMItems.soulBulbSeeds, 0, "journey.soul_bulb");
        this.info(registry, NMItems.paleSap, 0, "journey.sap.pale");
        this.info(registry, NMItems.amberResin, 0, "journey.sap.amber");
        this.info(registry, NMItems.frostGum, 0, "journey.sap.frost");
        this.info(registry, NMItems.tempersteelFlux, 0, "journey.tempersteel_flux");
        this.info(registry, Item.monsterPlacer, 94, "fishing.habitat.blueSquid");
        this.info(registry, Item.monsterPlacer, 2368, "fishing.habitat.giantSquid");

        this.info(registry, NMItems.templeLocator, 0, "nm.ancientsand.info");
        this.info(registry, NMItems.witherSoul, 0, "nm.withersoul.info");
        this.info(registry, NMItems.obsidianShard, 0, "nm.obsidianshard.info");
        this.info(registry, NMItems.heatResistantHelmet, 0, "nm.heatResistantArmor.info");
        this.info(registry, BTWItems.potash, 0, "nm.potash.info");
        this.info(registry, NMItems.oxygenMask, 0, "nm.oxygenMask.info");
        this.info(registry, NMItems.oxygenTank, 0, "nm.oxygenTank.info");
        this.info(registry, NMItems.divingMask, 0, "nm.divingMask.info");
        this.info(registry, NMItems.divingTank, 0, "nm.divingTank.info");
        this.info(registry, NMItems.sunVisor, 0, "nm.sunVisor.info");
        this.info(registry, NMItems.sunReservoir, 0, "nm.sunReservoir.info");
        this.info(registry, NMItems.saturatedCoresteelCharge, 0, "nm.coresteelCooling.info");
        this.info(registry, NMItems.coresteelChestplate, 0, "nm.coresteelArmor.info");
        this.info(registry, NMItems.deadzoneChestplate, 0, "nm.deadzoneArmor.info");
        this.info(registry, NMItems.sunChestplate, 0, "nm.sunArmor.info");
        this.info(registry, NMItems.refinedPrismaChestplate, 0, "nm.refinedPrismaArmor.info");
        this.info(registry, NMItems.verdantChestplate, 0, "nm.verdantArmor.info");
        this.info(registry, NMItems.glassChestplate, 0, "nm.glassArmor.info");
        this.info(registry, NMItems.blackglassChestplate, 0, "nm.blackglassArmor.info");
        this.info(registry, NMItems.quartzglassChestplate, 0, "nm.quartzglassArmor.info");
        this.info(registry, NMItems.darkChestplate, 0, "nm.darkArmor.info");
        this.info(registry, NMItems.quicksilverChestplate, 0, "nm.quicksilverArmor.info");
        this.info(registry, NMItems.endstoneChest, 0, "nm.anchorArmor.info");

        // blocks

        this.info(registry, NMBlocks.steelOre, 0, "nm.steelOre.info");
        this.info(registry, NMBlocks.blockBloodIngot, 0, "nm.bloodIngotBlock.info");
        this.info(registry, NMBlocks.blockRefinedDiamondIngot, 0, "nm.refinedDiamondBlock.info");
        this.info(registry, NMBlocks.bloodChest, 0, "nm.bloodChest.info");
        this.info(registry, NMBlocks.steelLocker, 0, "nm.steelLocker.info");
        this.info(registry, NMBlocks.blockRoad, 0, "nm.blockRoad.info");
        this.info(registry, NMBlocks.blockAsphalt, 0, "nm.blockAsphalt.info");
        this.info(registry, NMBlocks.stoneLadder, 0, "nm.upgradedLadder.info");
        this.info(registry, NMBlocks.ironLadder, 0, "nm.upgradedLadder.info");
        this.info(registry, NMBlocks.hellforge, 0, "nm.hellforge.info");
        this.info(registry, NMBlocks.tungstenForge, 0, "tile.ifhyTungstenForge.info");
        this.info(registry, NMBlocks.deadzoneForge, 0, "nm.deadzoneForge.info");
        this.info(registry, NMBlocks.enderForge, 0, "nm.enderForge.info");
        this.info(registry, NMItems.netherResonanceGem, 0, "nm.netherResonanceGem.info");
        this.info(registry, NMItems.emeraldApple, 0, "nm.emeraldApple.info");
        this.info(registry, NMBlocks.chunkLoader, 0, "nm.chunkLoader.info");
        this.info(registry, NMBlocks.asphaltLayer, 0, "nm.blockAsphalt.info");
        this.info(registry, NMBlocks.platinumSaw, 0, "nm.platinumSaw.info");
        this.info(registry, NMBlocks.diamondSaw, 0, "nm.diamondSaw.info");
        this.info(registry, NMBlocks.bloodSaw, 0, "nm.bloodSaw.info");
        this.info(registry, NMBlocks.steelSaw, 0, "nm.steelSaw.info");
        this.info(registry, NMBlocks.deadzoneSaw, 0, "nm.deadzoneSaw.info");
        this.info(registry, NMBlocks.enderSaw, 0, "nm.enderSaw.info");
        this.info(registry, NMBlocks.obsidianMillstone, 0, "nm.obsidianMillstone.info");
        this.info(registry, NMBlocks.platinumMillstone, 0, "nm.platinumMillstone.info");
        this.info(registry, NMBlocks.refinedPrismaticMillstone, 0, "nm.refinedPrismaticMillstone.info");
        this.info(registry, NMBlocks.enderMillstone, 0, "nm.enderMillstone.info");
        this.info(registry, NMBlocks.reinforcedGearBox, 0, "nm.reinforcedGearBox.info");
        this.info(registry, NMBlocks.platinumCistern, 0, "nm.platinumCistern.info");
        this.info(registry, NMBlocks.refinedDiamondCistern, 0, "nm.refinedDiamondCistern.info");
        this.info(registry, NMBlocks.bloodCistern, 0, "nm.bloodCistern.info");
        this.info(registry, NMBlocks.steelCistern, 0, "nm.steelCistern.info");
        this.info(registry, NMBlocks.phaseSteelCistern, 0, "nm.phaseSteelCistern.info");
        this.info(registry, NMBlocks.coresteelCauldron, 0, "nm.coresteelCauldron.info");
        this.info(registry, NMBlocks.soulforgedCauldron, 0, "nm.soulforgedCauldron.info");
        this.info(registry, NMBlocks.phaseSteelCauldron, 0, "nm.phaseSteelCauldron.info");
        this.info(registry, NMBlocks.soulforgedCrucible, 0, "nm.soulforgedCrucible.info");
        this.info(registry, NMBlocks.enderCrucible, 0, "nm.enderCrucible.info");
        this.info(registry, NMBlocks.brewingInterface, 0, "nm.brewingInterface.info");
        this.info(registry, NMBlocks.alchemicalColumn, 0, "nm.alchemicalColumn.info");
        this.info(registry, NMBlocks.bloodCondenser, 0, "nm.bloodCondenser.info");
        this.info(registry, NMBlocks.steelBloodCondenser, 0, "nm.steelBloodCondenser.info");
        this.info(registry, NMBlocks.darkBloodCondenser, 0, "nm.darkBloodCondenser.info");
        this.info(registry, NMBlocks.eclipseCondenser, 0, "nm.eclipseCondenser.info");
        this.info(registry, NMBlocks.quicksilverEclipseCondenser, 0, "nm.quicksilverEclipseCondenser.info");
        this.info(registry, NMBlocks.phaseEclipseCondenser, 0, "nm.phaseEclipseCondenser.info");
        this.info(registry, NMBlocks.diamondSolarCabinet, 0, "nm.diamondSolarCabinet.info");
        this.info(registry, NMBlocks.disenchantmentTable, 0, "nm.disenchantmentTable.info");
        this.info(registry, Item.cauldron, 0, "nm.cistern.info");
        this.info(registry, NMBlocks.cisternInterface, 0, "nm.cisternInterface.info");
        this.info(registry, NMBlocks.cisternStirrer, 0, "nm.cisternStirrer.info");
        this.info(registry, NMBlocks.cisternDrain, 0, "nm.cisternDrain.info");
        for (com.itlesports.nightmaremode.agriculture.JourneyFlower flower
                : com.itlesports.nightmaremode.agriculture.JourneyFlower.values()) {
            this.info(registry, flower.flower, 0, "nm.flower." + flower.name);
            this.info(registry, flower.seeds, 0, "nm.flower." + flower.name);
        }
        this.info(registry, NMItems.woodCup, 0, "nm.water.cup");
        this.info(registry, NMItems.clayCup, 0, "nm.water.cup");
        this.info(registry, NMItems.ironBottle, 0, "nm.water.cup");
        this.info(registry, NMItems.diamondBottle, 0, "nm.water.diamond");
        this.info(registry, NMItems.coresteelBottle, 0, "nm.water.cup");
        this.info(registry, NMItems.tungstenHammer, 0, "nm.heavyHammer.info");
        this.info(registry, NMItems.cobaltHammer, 0, "nm.heavyHammer.info");
        this.info(registry, NMItems.platinumHammer, 0, "nm.heavyHammer.info");
        this.info(registry, NMItems.coresteelHammer, 0, "nm.heavyHammer.info");
        this.info(registry, NMItems.deadzoneHammer, 0, "nm.heavyHammer.info");
        this.info(registry, NMItems.phaseSteelHammer, 0, "nm.heavyHammer.info");
        this.info(registry, NMItems.tempersteelHammer, 0, "nm.heavyHammer.info");
        this.info(registry, NMItems.steelBottle, 0, "nm.water.infusion");
        this.info(registry, NMItems.phaseSteelBottle, 0, "nm.water.infusion");
        this.info(registry, NMItems.brewPowder, 0, "nm.brewPowder.info");
        this.info(registry, NMBlocks.terrainExtractor, 0, "nm.potassiumExtractor.info");
        this.info(registry, NMBlocks.terrainExtractor, 1, "nm.nitrogenExtractor.info");
        this.info(registry, NMBlocks.terrainExtractor, 2, "nm.moistureExtractor.info");
        this.info(registry, NMBlocks.terrainExtractor, 3, "nm.porosityExtractor.info");
        this.info(registry, NMBlocks.terrainExtractor, 4, "nm.acidityExtractor.info");
        this.info(registry, NMItems.potassiumCrystal, 0, "nm.potassiumCrystal.info");
        this.info(registry, NMItems.nitrogenCrystal, 0, "nm.nitrogenCrystal.info");
        this.info(registry, NMItems.acidCrystal, 0, "nm.acidCrystal.info");
        this.info(registry, NMItems.porosityAggregate, 0, "nm.porosityAggregate.info");
        this.info(registry, NMBlocks.platinumOre, 0, "nm.platinumOre.info");
        this.info(registry, NMItems.rawPlatinum, 0, "nm.platinumOre.info");
        this.info(registry, NMBlocks.vulcaniteOre, 0, "nm.vulcaniteOre.info");
        this.info(registry, NMItems.rawVulcanite, 0, "nm.vulcaniteOre.info");
        this.info(registry, NMBlocks.borealiteOre, 0, "nm.borealiteOre.info");
        this.info(registry, NMItems.rawBorealite, 0, "nm.borealiteOre.info");

        // vanilla blocks
        this.info(registry, Block.obsidian, 0, "nm.obsidian.info");
        this.info(registry, Block.obsidian, 1, "nm.crudeObsidian.info");
        this.info(registry, BTWBlocks.carvedPumpkin, 1, "nm.pumpkin.info");

        // vanilla items
        this.info(registry, Item.horseArmorDiamond, 0, "nm.horseArmor.info");
        this.info(registry, Item.horseArmorGold, 0, "nm.horseArmor.info");
        this.info(registry, Item.horseArmorIron, 0, "nm.horseArmor.info");
        this.info(registry, Item.appleGold, 0, "nm.goldenApple.info");
        this.info(registry, Item.appleGold, 1, "nm.goldenAppleEnchanted.info");
        this.info(registry, Item.goldenCarrot, 0, "nm.goldenCarrot.info");
        this.info(registry, BTWItems.brownMushroom, 0, "nm.brownMushroom.info");
        this.info(registry, BTWItems.carrot, 0, "nm.carrotGrowing.info");
        this.info(registry, BTWItems.carrotSeeds, 0, "nm.carrotGrowing.info");
        this.info(registry, BTWItems.wheatSeeds, 0, "nm.wheatGrowing.info");
        this.info(registry, BTWItems.hempSeeds, 0, "nm.hempGrowing.info");
        this.info(registry, Item.potato, 0, "nm.potatoGrowing.info");
        this.info(registry, Item.melonSeeds, 0, "nm.fruitStemGrowing.info");
        this.info(registry, Item.pumpkinSeeds, 0, "nm.fruitStemGrowing.info");
        this.info(registry, NMItems.paleRootSeeds, 0, "nm.paleRootGrowing.info");
        this.info(registry, NMItems.paleRoot, 0, "nm.paleRootGrowing.info");

    }
}
