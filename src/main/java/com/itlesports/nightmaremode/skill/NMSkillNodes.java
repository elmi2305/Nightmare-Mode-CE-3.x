package com.itlesports.nightmaremode.skill;

import api.achievement.AchievementHandler;
import btw.achievement.BTWAchievements;
import btw.block.BTWBlocks;
import btw.item.BTWItems;
import btw.item.BTWTags;
import com.itlesports.nightmaremode.agriculture.JourneyFlower;
import com.itlesports.nightmaremode.item.items.ItemWaterVessel;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.ItemLateGameMaterial;
import com.itlesports.nightmaremode.util.NMUtils;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.src.Block;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import net.minecraft.src.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.function.BiPredicate;

import static com.itlesports.nightmaremode.skill.SkillNodeProvider.getBuilder;

public final class NMSkillNodes {
    private static final List<PendingParents> PENDING_PARENTS = new ArrayList<>();
    private static volatile Item[] slabItems;
    private static volatile Item[] logItems;

    public static final SkillBranch MINING = new SkillBranch("Mining", Item.pickaxeIron);
    public static final SkillBranch HUSBANDRY = new SkillBranch("Husbandry", Item.wheat);
    public static final SkillBranch RITUAL = new SkillBranch("Ritual", Item.blazePowder);
    public static final SkillBranch KNOWLEDGE = new SkillBranch("Knowledge", Item.book);
    public static final SkillBranch COMBAT = new SkillBranch("Combat", Item.swordIron);

    // first-day flowers, brewing materials, and reusable drinking vessels.
    public static final SkillNode BRING_WATERLEAF_8 = bring(
            "waterleaf_8", "Waterleaf", JourneyFlower.WATERLEAF.flower, 1, 3,
            "Bring 8 Waterleaf.", JourneyFlower.WATERLEAF.flower.itemID, 0, false, 8,
            "Unlocks Waterleaf Tea.", (player, world) -> {}, HUSBANDRY, true);

    public static final SkillNode BRING_WATERLEAF_16 = deferred(bring(
            "waterleaf_16", "More Waterleaf", JourneyFlower.WATERLEAF.flower, 0, 3,
            "Bring 16 Waterleaf.", JourneyFlower.WATERLEAF.flower.itemID, 0, false, 16,
            "1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_WATERLEAF_8);

    public static final SkillNode BRING_WHITEBELL_8 = bring(
            "whitebell_8", "Whitebell", JourneyFlower.WHITEBELL.flower, 0, 2,
            "Bring 8 Whitebell.", JourneyFlower.WHITEBELL.flower.itemID, 0, false, 8,
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false);

    public static final SkillNode BRING_WHITEBELL_16 = deferred(bring(
            "whitebell_16", "More Whitebell", JourneyFlower.WHITEBELL.flower, 0, 1,
            "Bring 16 Whitebell.", JourneyFlower.WHITEBELL.flower.itemID, 0, false, 16,
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_WHITEBELL_8);

    public static final SkillNode BRING_BOG_FLOWER_8 = bring(
            "bog_flower_8", "Bog Flower", JourneyFlower.BOG_FLOWER.flower, 0, 0,
            "Bring 8 Bog Flower.", JourneyFlower.BOG_FLOWER.flower.itemID, 0, false, 8,
            "1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F), HUSBANDRY, false);

    public static final SkillNode BRING_BOG_FLOWER_16 = deferred(bring(
            "bog_flower_16", "More Bog Flower", JourneyFlower.BOG_FLOWER.flower, 0, -1,
            "Bring 16 Bog Flower.", JourneyFlower.BOG_FLOWER.flower.itemID, 0, false, 16,
            "1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BOG_FLOWER_8);

    public static final SkillNode BRING_GLOW_FLOWER_8 = bring(
            "glow_flower_8", "Glow Flower", JourneyFlower.GLOW_FLOWER.flower, 1, -1,
            "Bring 8 Glow Flower.", JourneyFlower.GLOW_FLOWER.flower.itemID, 0, false, 8,
            "Unlocks Night Vision from Glow Flowers.", (player, world) -> {}, HUSBANDRY, true);

    public static final SkillNode BRING_GLOW_FLOWER_16 = bring(
            "glow_flower_16", "More Glow Flower", JourneyFlower.GLOW_FLOWER.flower, 2, -1,
            "Bring 16 Glow Flower.", JourneyFlower.GLOW_FLOWER.flower.itemID, 0, false, 16,
            "+1% brewing speed.", SkillRewardActions.addBrewingSpeed(0.01F),
            HUSBANDRY, false, BRING_GLOW_FLOWER_8);

    public static final SkillNode BRING_SNOW_FLOWER_8 = bring(
            "snow_flower_8", "Snow Flower", JourneyFlower.SNOW_FLOWER.flower, 3, -1,
            "Bring 8 Snow Flower.", JourneyFlower.SNOW_FLOWER.flower.itemID, 0, false, 8,
            "Unlocks Long Speed from Snow Flowers.", (player, world) -> {}, HUSBANDRY, true);

    public static final SkillNode BRING_SNOW_FLOWER_16 = bring(
            "snow_flower_16", "More Snow Flower", JourneyFlower.SNOW_FLOWER.flower, 4, -1,
            "Bring 16 Snow Flower.", JourneyFlower.SNOW_FLOWER.flower.itemID, 0, false, 16,
            "+1% brewing speed.", SkillRewardActions.addBrewingSpeed(0.01F),
            HUSBANDRY, false, BRING_SNOW_FLOWER_8);

    public static final SkillNode BRING_DRY_LEAF_8 = bring(
            "dry_leaf_8", "Dry Leaf", JourneyFlower.DRY_LEAF.flower, 5, -1,
            "Bring 8 Dry Leaf.", JourneyFlower.DRY_LEAF.flower.itemID, 0, false, 8,
            "Unlocks Fire Resistance from Dry Leaves.", (player, world) -> {}, HUSBANDRY, true);

    public static final SkillNode BRING_DRY_LEAF_16 = bring(
            "dry_leaf_16", "More Dry Leaf", JourneyFlower.DRY_LEAF.flower, 5, 0,
            "Bring 16 Dry Leaf.", JourneyFlower.DRY_LEAF.flower.itemID, 0, false, 16,
            "+1% brewing speed.", SkillRewardActions.addBrewingSpeed(0.01F),
            HUSBANDRY, false, BRING_DRY_LEAF_8);

    public static final SkillNode BRING_PINKBELL_4 = deferred(bring(
            "pinkbell_4", "Pinkbell", JourneyFlower.PINKBELL.flower, 5, 1,
            "Bring 4 Pinkbell.", JourneyFlower.PINKBELL.flower.itemID, 0, false, 4,
            "Unlocks Long Speed Potion with the chemistry requirement.", (player, world) -> {}, HUSBANDRY, true),
            () -> NMSkillNodes.BRING_WHITEBELL_8, () -> NMSkillNodes.BRING_BOG_FLOWER_8);

    public static final SkillNode BRING_PINKBELL_8 = deferred(bring(
            "pinkbell_8", "More Pinkbell", JourneyFlower.PINKBELL.flower, 5, 2,
            "Bring 8 Pinkbell.", JourneyFlower.PINKBELL.flower.itemID, 0, false, 8,
            "+1% brewing speed.", SkillRewardActions.addBrewingSpeed(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_PINKBELL_4);

    public static final SkillNode BRING_ASHROOT_8 = bring(
            "ashroot_8", "Ashroot", JourneyFlower.ASHROOT.flower, -5, -4,
            "Bring 8 Ashroot.", JourneyFlower.ASHROOT.flower.itemID, 0, false, 8,
            "1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F), HUSBANDRY, false);

    public static final SkillNode BRING_ASHROOT_16 = deferred(bring(
            "ashroot_16", "More Ashroot", JourneyFlower.ASHROOT.flower, -5, -5,
            "Bring 16 Ashroot.", JourneyFlower.ASHROOT.flower.itemID, 0, false, 16,
            "1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_ASHROOT_8);

    public static final SkillNode BRING_EMBER_FLOWER_8 = deferred(bring(
            "ember_flower_8", "Ember Flower", JourneyFlower.EMBER_FLOWER.flower, -1, -6,
            "Bring 8 Ember Flower.", JourneyFlower.EMBER_FLOWER.flower.itemID, 0, false, 8,
            "Unlocks Strength Potion in Compound Brewing.", (player, world) -> {}, HUSBANDRY, true),
            () -> NMSkillNodes.BRING_ASHROOT_8, () -> NMSkillNodes.BRING_BREW_POWDER_8);

    public static final SkillNode BRING_EMBER_FLOWER_16 = deferred(bring(
            "ember_flower_16", "More Ember Flower", JourneyFlower.EMBER_FLOWER.flower, 0, -6,
            "Bring 16 Ember Flower.", JourneyFlower.EMBER_FLOWER.flower.itemID, 0, false, 16,
            "+1% brewing speed.", SkillRewardActions.addBrewingSpeed(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_EMBER_FLOWER_8);

    public static final SkillNode BRING_ASH_FERN_8 = deferred(bring(
            "ash_fern_8", "Ash Fern", JourneyFlower.ASH_FERN.flower, 7, -6,
            "Bring 8 Ash Fern.", JourneyFlower.ASH_FERN.flower.itemID, 0, false, 8,
            "Unlocks Glowstone Dust in Compound Brewing.", (player, world) -> {}, HUSBANDRY, true),
            () -> NMSkillNodes.BRING_EMBER_FLOWER_8);

    public static final SkillNode BRING_ASH_FERN_16 = deferred(bring(
            "ash_fern_16", "More Ash Fern", JourneyFlower.ASH_FERN.flower, 8, -6,
            "Bring 16 Ash Fern.", JourneyFlower.ASH_FERN.flower.itemID, 0, false, 16,
            "+1% brewing speed.", SkillRewardActions.addBrewingSpeed(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_ASH_FERN_8);

    public static final SkillNode BRING_CLAY_CUP_2 = deferred(filteredBring(
            "clay_cup_2", "Clay Cups", NMItems.clayCup, 4, 6,
            "Bring 2 empty Clay Cups.", 2, (player, stack) -> stack.getItem() == NMItems.clayCup && ItemWaterVessel.isPlainEmpty(stack),
            "Unlocks the Stone Rain Barrel.", (player, world) -> {}, HUSBANDRY, true),
            () -> NMSkillNodes.BRING_LOOSE_BRICK_OVEN_1);

    public static final SkillNode BRING_CLAY_CUP_4 = deferred(filteredBring(
            "clay_cup_4", "Hydration Discipline I", NMItems.clayCup, 3, 6,
            "Bring 4 empty Clay Cups.", 4, (player, stack) -> stack.getItem() == NMItems.clayCup && ItemWaterVessel.isPlainEmpty(stack),
            "15% slower thirst drain.", SkillRewardActions.hydrationDiscipline(15), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_CLAY_CUP_2);

    public static final SkillNode BRING_IRON_BOTTLE_1 = deferred(filteredBring(
            "iron_bottle_1", "Iron Bottle", NMItems.ironBottle, 7, 7,
            "Bring 1 empty Iron Bottle.", 1, (player, stack) -> stack.getItem() == NMItems.ironBottle && ItemWaterVessel.isPlainEmpty(stack),
            "Unlocks the Diamond Bottle.", (player, world) -> {}, HUSBANDRY, true),
            () -> NMSkillNodes.BRING_IRON_INGOT_8);

    public static final SkillNode BRING_IRON_BOTTLE_2 = deferred(filteredBring(
            "iron_bottle_2", "Hydration Discipline II", NMItems.ironBottle, 6, 7,
            "Bring 2 empty Iron Bottles.", 2, (player, stack) -> stack.getItem() == NMItems.ironBottle && ItemWaterVessel.isPlainEmpty(stack),
            "30% slower thirst drain (total).", SkillRewardActions.hydrationDiscipline(30), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_IRON_BOTTLE_1, () -> NMSkillNodes.BRING_CLAY_CUP_4);

    public static final SkillNode BRING_DIAMOND_BOTTLE_1 = deferred(filteredBring(
            "diamond_bottle_1", "Diamond Bottle", NMItems.diamondBottle, 5, -5,
            "Bring 1 empty Diamond Bottle.", 1, (player, stack) -> stack.getItem() == NMItems.diamondBottle && ItemWaterVessel.isPlainEmpty(stack),
            "Unlocks the Coresteel Bottle.", (player, world) -> {}, HUSBANDRY, true),
            () -> NMSkillNodes.BRING_IRON_BOTTLE_1);

    public static final SkillNode BRING_CORESTEEL_BOTTLE_1 = deferred(filteredBring(
            "coresteel_bottle_1", "Coresteel Bottle", NMItems.coresteelBottle, 1, -6,
            "Bring 1 empty Coresteel Bottle.", 1, (player, stack) -> stack.getItem() == NMItems.coresteelBottle && ItemWaterVessel.isPlainEmpty(stack),
            "Unlocks the Steel Bottle.", (player, world) -> {}, HUSBANDRY, true),
            () -> NMSkillNodes.BRING_DIAMOND_BOTTLE_1);

    public static final SkillNode BRING_STEEL_BOTTLE_1 = deferred(filteredBring(
            "steel_bottle_1", "Steel Bottle", NMItems.steelBottle, 9, -6,
            "Bring 1 empty Steel Bottle.", 1, (player, stack) -> stack.getItem() == NMItems.steelBottle && ItemWaterVessel.isPlainEmpty(stack),
            "Unlocks the Phase Steel Bottle.", (player, world) -> {}, HUSBANDRY, true),
            () -> NMSkillNodes.BRING_CORESTEEL_BOTTLE_1);

    public static final SkillNode BRING_PHASE_STEEL_BOTTLE_1 = deferred(filteredBring(
            "phase_steel_bottle_1", "Phase Steel Bottle", NMItems.phaseSteelBottle, 10, -2,
            "Bring 1 empty Phase Steel Bottle.", 1, (player, stack) -> stack.getItem() == NMItems.phaseSteelBottle && ItemWaterVessel.isPlainEmpty(stack),
            "Completes the bottle hand-in line.", (player, world) -> {}, HUSBANDRY, false),
            () -> NMSkillNodes.BRING_STEEL_BOTTLE_1);

    public static final SkillNode BRING_BREW_POWDER_8 = deferred(bring(
            "brew_powder_8", "Brew Powder", NMItems.brewPowder, 2, 4,
            "Bring 8 Brew Powder.", NMItems.brewPowder.itemID, 0, false, 8,
            "Unlocks Potion Base and Speed Potion.", (player, world) -> {}, RITUAL, true),
            () -> NMSkillNodes.BRING_IRON_INGOT_8);

    // Mining

    // shallow workshops prepare the cistern before any deep-cave resource is needed.
    public static final SkillNode MINE_STRATA_ONE_STONE_1000 = deferred(counter(
            "mine_strata_one_stone_1000", "Shallow Hydraulics", Block.stone, 1, -2,
            "Mine 1,000 strata-one stone.",
            (p, w) -> SkillHandler.getPlayerData(p).strataOneStoneMined >= 1000,
            "Cisterns can be used.", SkillRewardActions.unlockCisternUse(), MINING, false),
            () -> NMSkillNodes.BRING_LOOSE_BRICK_OVEN_4,
            () -> NMSkillNodes.BRING_IRON_ORE_CHUNK_32,
            () -> NMSkillNodes.BRING_BONE_CLUB_4);

    public static final SkillNode BRING_LOOSE_BRICK_OVEN_1 = deferred(bring(
            "bring_loose_brick_oven_1", "First Firing", BTWBlocks.idleLooseOven, 3, -1,
            "Bring 1 loose brick oven.", BTWBlocks.idleLooseOven.blockID, 0, false, 1,
            "Unlocks Additional Recipes. Clay cooks 1,000 ticks faster.", SkillRewardActions.addClayCookTimeReduction(1000), MINING, false),
            () -> NMSkillNodes.BRING_BRICK_32, () -> NMSkillNodes.BRING_BARK_BOX_4);

    public static final SkillNode BRING_LOOSE_BRICK_OVEN_4 = deferred(bring(
            "bring_loose_brick_oven_4", "Seasoned Kilnkeeper", BTWBlocks.idleLooseOven, -1, 1,
            "Bring 4 loose brick ovens.", BTWBlocks.idleLooseOven.blockID, 0, false, 4,
            "Unlocks Additional Recipes. Clay cooks another 1,000 ticks faster, and food spoils 10% slower.", combine(SkillRewardActions.addClayCookTimeReduction(1000), SkillRewardActions.multiplyFoodSpoilageRate(0.9f)), MINING, false),
            () -> NMSkillNodes.BRING_LOOSE_BRICK_OVEN_1, () -> NMSkillNodes.BRING_IRON_INGOT_8);

    public static final SkillNode BRING_STRATA_ONE_LOOSE_COBBLESTONE_32 = deferred(bring(
            "bring_strata_one_loose_cobblestone_32", "Rough Foundations", new ItemStack(BTWBlocks.looseCobblestone, 1, 0), 4, 1,
            "Bring 32 strata-one loose cobblestone.", BTWBlocks.looseCobblestone.blockID, 0, true, 32,
            "Unlocks Additional Recipes. +5% hammer durability preservation chance.", SkillRewardActions.addHammerDurabilitySaveChance(0.05F), MINING, false),
            () -> NMSkillNodes.BRING_LOOSE_STONE_64);

    public static final SkillNode BRING_STRATA_ONE_LOOSE_COBBLESTONE_128 = deferred(bring(
            "bring_strata_one_loose_cobblestone_128", "Stonework Stockpile", new ItemStack(BTWBlocks.looseCobblestone, 1, 0), -2, 2,
            "Bring 128 strata-one loose cobblestone.", BTWBlocks.looseCobblestone.blockID, 0, true, 128,
            "Unlocks Additional Recipes. +2% hammer durability preservation chance.", SkillRewardActions.addHammerDurabilitySaveChance(0.02F), MINING, false),
            () -> NMSkillNodes.BRING_STRATA_ONE_LOOSE_COBBLESTONE_32, () -> NMSkillNodes.BRING_IRON_INGOT_8);

    public static final SkillNode BRING_STRATA_TWO_LOOSE_COBBLESTONE_32 = deferred(bring(
            "bring_strata_two_loose_cobblestone_32", "Deepslate Masonry", new ItemStack(BTWBlocks.looseCobblestone, 1, 4), 0, -2,
            "Bring 32 strata-two loose cobblestone.", BTWBlocks.looseCobblestone.blockID, 4, true, 32,
            "Unlocks Additional Recipes. +1% hammer durability preservation chance.", SkillRewardActions.addHammerDurabilitySaveChance(0.01F), MINING, false),
            () -> NMSkillNodes.BRING_STRATA_TWO_LOOSE_STONE_128, () -> NMSkillNodes.BRING_IRON_INGOT_8);

    public static final SkillNode BRING_STRATA_TWO_LOOSE_COBBLESTONE_128 = deferred(bring(
            "bring_strata_two_loose_cobblestone_128", "Deep Foundations", new ItemStack(BTWBlocks.looseCobblestone, 1, 4), 2, -2,
            "Bring 128 strata-two loose cobblestone.", BTWBlocks.looseCobblestone.blockID, 4, true, 128,
            "Unlocks remaining strata-three ores (Iron, Lapis, Gold, Coal, Emerald). +2% hammer durability preservation chance.", combine(SkillRewardActions.unlockStrataThreeOre(), SkillRewardActions.addHammerDurabilitySaveChance(0.02F)), MINING, false),
            () -> NMSkillNodes.BRING_STRATA_TWO_LOOSE_COBBLESTONE_32);

    public static final SkillNode BRING_STRATA_THREE_LOOSE_COBBLESTONE_128 = deferred(bring(
            "bring_strata_three_loose_cobblestone_128", "Blackstone Bastion", new ItemStack(BTWBlocks.looseCobblestone, 1, 8), -4, -2,
            "Bring 128 strata-three loose cobblestone.", BTWBlocks.looseCobblestone.blockID, 8, true, 128,
            "Unlocks Additional Recipes. +2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F), MINING, false),
            () -> NMSkillNodes.BRING_BLACKSTONE_64);

    public static final SkillNode BRING_IRON_ORE_CHUNK_8 = deferred(bring(
            "bring_iron_ore_chunk_8", "Ore Sorting", BTWItems.ironOreChunk, 5, 1,
            "Bring 8 chunks of iron ore.", BTWItems.ironOreChunk.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +5% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.05F), MINING, false),
            () -> NMSkillNodes.BRING_IRON_ORE_PILE_32);

    public static final SkillNode BRING_IRON_ORE_CHUNK_32 = deferred(bring(
            "bring_iron_ore_chunk_32", "Prospector's Cache", BTWItems.ironOreChunk, -1, -1,
            "Bring 32 chunks of iron ore.", BTWItems.ironOreChunk.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F), MINING, false),
            () -> NMSkillNodes.BRING_IRON_ORE_CHUNK_8, () -> NMSkillNodes.BRING_IRON_INGOT_8);

    public static final SkillNode BRING_NICKEL_BEARING_ROCK_16 = deferred(bring(
            "bring_nickel_bearing_rock_16", "Nickel Traces", NMItems.nickelRawRock, 5, -2,
            "Bring 16 nickel-bearing rock.", NMItems.nickelRawRock.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +8% second nickel-bearing rock chance.", SkillRewardActions.addDoubleNickelRockChance(0.08F), MINING, false),
            () -> NMSkillNodes.BRING_IRON_INGOT_8, () -> NMSkillNodes.BRING_IRON_ORE_CHUNK_8);

    public static final SkillNode BRING_IRON_NUGGET_128 = deferred(bring(
            "bring_iron_nugget_128", "Forged Resolve", BTWItems.ironNugget, -4, -3,
            "Bring 128 iron nuggets.", BTWItems.ironNugget.itemID, 0, false, 128,
            "Unlocks Additional Recipes. +5% Melee damage.", SkillRewardActions.addMeleeDamage(0.05F), MINING, false),
            () -> NMSkillNodes.BRING_IRON_NUGGET_32, () -> NMSkillNodes.BRING_DIAMOND_INGOT_8);

    public static final SkillNode BRING_IRON_NUGGET_512 = deferred(bring(
            "bring_iron_nugget_512", "Iron Reserve", BTWItems.ironNugget, -4, -4,
            "Bring 512 iron nuggets.", BTWItems.ironNugget.itemID, 0, false, 512,
            "Unlocks Additional Recipes. +5% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.05F), MINING, false),
            () -> NMSkillNodes.BRING_IRON_NUGGET_128);

    public static final SkillNode BRING_BARK_BOX_4 = deferred(bringAny(
            "bring_bark_box_4", "Forest Crates", BTWBlocks.oakBarkBox, 1, -1,
            "Bring 4 bark boxes (any mixture of wood types).", 4, new Item[]{
                    Item.itemsList[BTWBlocks.oakBarkBox.blockID], Item.itemsList[BTWBlocks.spruceBarkBox.blockID],
                    Item.itemsList[BTWBlocks.birchBarkBox.blockID], Item.itemsList[BTWBlocks.jungleBarkBox.blockID]},
            "Unlocks Additional Recipes. +4% twig drop chance.", SkillRewardActions.addTwigDropChance(0.04F), MINING, false),
            () -> NMSkillNodes.BRING_BARK_16, () -> NMSkillNodes.BRING_DRIED_PLANT_FIBER_16);

    public static final SkillNode BRING_BARK_BOX_16 = deferred(bringAny(
            "bring_bark_box_16", "A Place for Everything", BTWBlocks.oakBarkBox, -1, 0,
            "Bring 16 bark boxes (any mixture of wood types).", 16, new Item[]{
                    Item.itemsList[BTWBlocks.oakBarkBox.blockID], Item.itemsList[BTWBlocks.spruceBarkBox.blockID],
                    Item.itemsList[BTWBlocks.birchBarkBox.blockID], Item.itemsList[BTWBlocks.jungleBarkBox.blockID]},
            "Unlocks Additional Recipes. +2% twig drop chance. +1 hotbar slot.", combine(SkillRewardActions.addTwigDropChance(0.02F), SkillRewardActions.addHotbarSlots(1)), MINING, false),
            () -> NMSkillNodes.BRING_BARK_BOX_4, () -> NMSkillNodes.BRING_SUGAR_CANE_16);


    public static final SkillNode BRING_CLAY_BLOCK_32 = bring(
            "clay_bulk",
            "Clay Stockpile",
            BTWBlocks.unfiredClay,
            3, 4,
            "Bring 32 clay blocks.",
            BTWBlocks.unfiredClay.blockID, 0, false, 32,
            "Clay cooks 12,000 ticks faster.", SkillRewardActions.addClayCookTimeReduction(12000),
            MINING, false);

    public static final SkillNode MINE_CLAY_BLOCK_1500 = deferred(counter(
            "clay_excavator",
            "Clay Excavator",
            Block.blockClay,
            2, 4,
            "Mine 1,500 clay blocks.",
            (p, w) -> SkillHandler.getPlayerData(p).clayMined >= 1500,
            "Clay cooks another 12,000 ticks faster.", SkillRewardActions.addClayCookTimeReduction(12000),
            MINING, false),
            () -> NMSkillNodes.BRING_CLAY_BLOCK_32);

    public static final SkillNode MINE_STONE_1000 = counter(
            "stone_marathon",
            "Stone Marathon",
            Block.stone,
            3, -2,
            "Mine 1,000 stone of any strata.",
            (p, w) -> SkillHandler.getPlayerData(p).stoneMined >= 1000,
            "+5% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.05F),
            MINING, false);

    public static final SkillNode BRING_FLINT_4 = bring(
            "flint_toolmaking",
            "Flint Toolmaking",
            Item.flint,
            4, 2,
            "Bring 4 flint.",
            Item.flint.itemID, 0, false, 4,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F),
            MINING, false);

    public static final SkillNode BRING_IRON_INGOT = bring(
            "iron_sample",
            "Iron Sample",
            Item.ingotIron,
            0, 4,
            "Bring 1 iron ingot.",
            Item.ingotIron.itemID, 0, false, 1,
            "+5% global iron-pile chance, +1 to Wood Gravity unlock, and +1 to Nether Access unlock. -3% pollution produced globally.",
            combine(SkillRewardActions.addGlobalIronPileChance(0.05F), SkillRewardActions.addWoodGravityProgress(), SkillRewardActions.addNetherAccessProgress(), SkillRewardActions.addGlobalPollutionReduction(0.03F)),
            MINING, true);

    public static final SkillNode BRING_IRON_ORE_PILE_8 = deferred(bring(
            "iron_pile_cache",
            "Pile Preference",
            BTWItems.ironOrePile,
            4, -1,
            "Bring 8 iron ore piles.",
            BTWItems.ironOrePile.itemID, 0, false, 8,
            "+5% iron-pile chance.", SkillRewardActions.addIronPileChance(0.05F),
            MINING, false),
            () -> NMSkillNodes.BRING_SHARP_STONE_4);

    public static final SkillNode BRING_RAW_LITHIUM_64 = bring(
            "lithium_crafting",
            "Lithium Tempering",
            NMItems.lithiumRaw,
            -2, 1,
            "Bring 64 raw lithium.",
            NMItems.lithiumRaw.itemID, 0, false, 64,
            "+5% iron-pile chance.", SkillRewardActions.addIronPileChance(0.05F),
            MINING, false);

    public static final SkillNode BRING_REFINED_LITHIUM_256 = deferred(bring(
            "lithium_doubling",
            "Lithium Prospector",
            NMItems.lithiumRefined,
            -2, -3,
            "Bring 256 refined lithium.",
            NMItems.lithiumRefined.itemID, 0, false, 256,
            "Lithium ore drops twice as much raw lithium.", SkillRewardActions.doubleLithiumDrops(),
            MINING, false),
            () -> NMSkillNodes.BRING_RAW_LITHIUM_64);

    public static final SkillNode BRING_BLACKSTONE_64 = deferred(bring(
            "blackstone_authority",
            "Blackstone Authority",
            BTWTags.looseCobblestones.getItems().get(2).copy(),
            -4, -1,
            "Bring 64 loose blackstone (strata-three cobblestone, mined with a diamond pickaxe).",
            BTWTags.looseCobblestones.getItems().get(2).itemID, 8, true, 64,
            "+5% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.05F),
            MINING, false),
            () -> NMSkillNodes.MINE_STONE_1000,
            () -> NMSkillNodes.BRING_DIAMOND_INGOT_8,
            () -> NMSkillNodes.MINE_DIAMOND_ORE_100,
            () -> NMSkillNodes.BRING_DIAMOND_BRICK_4);

    public static final SkillNode BRING_REFINED_DIAMOND_INGOT = bring(
            "perfect_diamond_yield",
            "Perfect Diamond Yield",
            NMItems.refinedDiamondIngot,
            3, -5,
            "Bring 1 refined diamond ingot.",
            NMItems.refinedDiamondIngot.itemID, 0, false, 1,
            "Diamond ore always drops diamond-bearing rock.", SkillRewardActions.guaranteeDiamondRockDrop(),
            MINING, false);

    public static final SkillNode MINE_NICKEL_ORE_500 = deferred(counter(
            "nickel_duplication",
            "Nickel Duplication",
            NMBlocks.nickelOre,
            -5, 1,
            "Mine 500 nickel ore.",
            (p, w) -> SkillHandler.getPlayerData(p).nickelOreMined >= 500,
            "Nickel ore gains a 10% chance to drop a second rock.", SkillRewardActions.addDoubleNickelRockChance(0.10F),
            MINING, false),
            () -> NMSkillNodes.BRING_BLACKSTONE_64);

    public static final SkillNode BRING_REFINED_LITHIUM = bring(
            "diamond_lithium",
            "Lithium Diamond Theory",
            NMItems.lithiumRefined,
            -2, -2,
            "Bring 1 refined lithium.",
            NMItems.lithiumRefined.itemID, 0, false, 1,
            "+1 to Diamond Extraction unlock.", SkillRewardActions.addDiamondHarvestProgress(),
            MINING, false,
            BRING_RAW_LITHIUM_64
    );

    public static final SkillNode BRING_CRUDE_OBSIDIAN_16 = bring(
            "nether_obsidian",
            "Crude Portal Theory",
            new ItemStack(Block.obsidian, 1, 1),
            -2, -4,
            "Bring 16 crude obsidian.",
            Block.obsidian.blockID, 1, true, 16,
            "+1 to Nether Access unlock",
            SkillRewardActions.addNetherAccessProgress(),
            MINING, true);

    public static final SkillNode BRING_POLISHED_CRYSTAL_SHARD_4 = bring(
            "diamond_crystals",
            "Crystal Diamond Theory",
            NMItems.crystalPolishedShard,
            -1, -3,
            "Bring 4 polished crystal shards.",
            NMItems.crystalPolishedShard.itemID, 0, false, 4,
            "+1 to Diamond Extraction unlock.", SkillRewardActions.addDiamondHarvestProgress(),
            MINING, false);

    public static final SkillNode BRING_IRON_ANVIL = bring(
            "diamond_anvil",
            "Anvil Diamond Theory",
            NMBlocks.ironAnvil,
            -3, 1,
            "Bring 1 iron anvil.",
            NMBlocks.ironAnvil.blockID, 0, false, 1,
            "+1 to Diamond Extraction unlock.", SkillRewardActions.addDiamondHarvestProgress(),
            MINING, false);

    public static final SkillNode MINE_STRATA_ONE_STONE_3000 = deferred(counter(
            "hammer_preservation",
            "Hammer Preservation",
            Block.stone,
            4, -2,
            "Mine 3,000 strata-one stone.",
            (p, w) -> SkillHandler.getPlayerData(p).strataOneStoneMined >= 3000,
            "10% chance not to consume hammer durability.", SkillRewardActions.addHammerDurabilitySaveChance(0.10F),
            MINING, false),
            () -> NMSkillNodes.MINE_STONE_1000);

    public static final SkillNode BRING_REFINEMENT_WASTE_32 = bring(
            "waste_efficiency",
            "Waste Efficiency",
            NMItems.refinementWaste,
            7, -3,
            "Bring 32 refinement waste.",
            NMItems.refinementWaste.itemID, 0, false, 32,
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F),
            MINING, false);

    public static final SkillNode BRING_FAILED_DIAMOND_REFINEMENT_16 = bring(
            "failed_refinement",
            "Failure Analysis",
            NMItems.failedDiamondRefinement,
            8, 1,
            "Bring 16 failed diamond refinement.",
            NMItems.failedDiamondRefinement.itemID, 0, false, 16,
            "+10% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.10F),
            MINING, false);

    public static final SkillNode BRING_DIAMOND_BEARING_ROCK_16 = bring(
            "cave_oxygen",
            "Cave Breathing",
            NMItems.diamondBearingRock,
            -3, -1,
            "Bring 16 diamond-bearing rock.",
            NMItems.diamondBearingRock.itemID, 0, false, 16,
            "10% less oxygen loss in caves. +10% second nickel-bearing rock chance.", combine(SkillRewardActions.addOxygenLossReduction(0.10F), SkillRewardActions.addDoubleNickelRockChance(0.10F)),
            MINING, false);

    public static final SkillNode BRING_NICKEL_PLATE_4 = bring(
            "nickel_heat_recipe",
            "Nickel Heatwork",
            NMItems.nickelPlate,
            -2, -1,
            "Bring 4 nickel plates.",
            NMItems.nickelPlate.itemID, 0, false, 4,
            "Unlocks Additional Recipes. +10% second nickel-bearing rock chance.", SkillRewardActions.addDoubleNickelRockChance(0.10F),
            MINING, false);

    public static final SkillNode BRING_COAL_DUST_64 = deferred(bring(
            "coal_recipe",
            "Coal Reconstitution",
            BTWItems.coalDust,
            5, 2,
            "Bring 64 coal dust.",
            BTWItems.coalDust.itemID, 0, false, 64,
            "Unlocks Additional Recipes. +1% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.01F),
            MINING, false),
            () -> NMSkillNodes.BRING_COAL_DUST_32);

    public static final SkillNode BRING_LITHIUM_SALT_16 = bring(
            "lithium_cistern",
            "Lithium Brine Control",
            NMItems.lithiumSalt,
            7, -2,
            "Bring 16 lithium salt.",
            NMItems.lithiumSalt.itemID, 0, false, 16,
            "+10% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.10F),
            MINING, false,
            BRING_RAW_LITHIUM_64);

    public static final SkillNode BRING_IRON_BLOOM_8 = bring(
            "iron_bloom_recipe",
            "Bloom Consolidation",
            NMItems.ironBloom,
            5, 0,
            "Bring 8 iron bloom items.",
            NMItems.ironBloom.itemID, 0, false, 8,
            "+1 to Iron Ingot Recipe unlock.", SkillRewardActions.addIronIngotRecipeProgress(),
            MINING, false);

    public static final SkillNode BRING_DIAMOND_HAMMER = bring(
            "nether_diamond_hammer",
            "Diamond Metalworking",
            NMItems.diamondHammer,
            8, 4,
            "Bring 1 diamond hammer.",
            NMItems.diamondHammer.itemID, 0, false, 1,
            "+5% global iron-pile chance.", SkillRewardActions.addGlobalIronPileChance(0.05F),
            MINING, true);

    public static final SkillNode BRING_UNCLEANED_CRYSTAL_SHARD_32 = bring(
            "crystal_pocket_skill",
            "Pocket Appraisal",
            NMItems.crystalUncleanedShard,
            6, 5,
            "Bring 32 uncleaned crystal shards.",
            NMItems.crystalUncleanedShard.itemID, 0, false, 32,
            "+10% crystal-pocket shard chance.", SkillRewardActions.addCrystalDropChance(0.10F),
            MINING, false);

    public static final SkillNode BRING_STEEL_HAMMER = bring(
            "steel_hammer_damage",
            "Steel-Driven Violence",
            NMItems.steelHammer,
            2, 8,
            "Bring 1 steel hammer.",
            NMItems.steelHammer.itemID, 0, false, 1,
            "+5% melee damage.", SkillRewardActions.addMeleeDamage(0.05F),
            MINING, false);

    public static final SkillNode BRING_GRAVEL_64 = bring(
            "gravel_shovel",
            "Gravel Familiarity",
            Block.gravel,
            2, 3,
            "Bring 64 gravel.",
            Block.gravel.blockID, 0, false, 64,
            "Shovels mine 5% faster.", SkillRewardActions.addShovelSpeed(0.05F),
            MINING, false);

    public static final SkillNode BRING_CLAY_64 = deferred(bring(
            "clay_shovel",
            "Clay Familiarity",
            Item.clay,
            1, 3,
            "Bring 64 clay.",
            Item.clay.itemID, 0, false, 64,
            "Shovels mine 5% faster.", SkillRewardActions.addShovelSpeed(0.05F),
            MINING, false),
            () -> NMSkillNodes.BRING_GRAVEL_64);

    public static final SkillNode BRING_NICKEL_BEARING_ROCK_64 = bring(
            "nickel_blaze",
            "Nickel Pyrology",
            NMItems.nickelRawRock,
            6, -2,
            "Bring 64 nickel-bearing rock.",
            NMItems.nickelRawRock.itemID, 0, false, 64,
            "+5% blaze-rod drop chance.", SkillRewardActions.addBlazeRodDropChance(0.05F),
            MINING, false);

    public static final SkillNode BRING_DENSE_NETHERRACK_CORE_16 = deferred(bring(
            "dense_core_metallurgy",
            "Dense-Core Metallurgy",
            NMItems.denseNetherrackCore,
            -2, -5,
            "Bring 16 dense netherrack cores.",
            NMItems.denseNetherrackCore.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F),
            MINING, false),
            () -> NMSkillNodes.BRING_TUNGSTEN_ARMOR_SET,
            () -> NMSkillNodes.BRING_NETHERRACK_TIER_TWO_64);

    public static final SkillNode BRING_FLINT_CHIP = bring(
            "flint_chip_notes",
            "Flint-Chip Notes",
            NMItems.flintChip,
            3, 2,
            "Bring 1 flint chip.",
            NMItems.flintChip.itemID, 0, false, 1,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F),
            MINING, false);

    public static final SkillNode JUMP_500 = counter(
            "jump_cut_slabs",
            "Repeated Compression",
            BTWBlocks.dirtSlab,
            0, 2,
            "Jump 500 times.",
            (p, w) -> SkillHandler.getPlayerData(p).jumps >= 500,
            "Unlocks Additional Recipes. +5% movement speed.", SkillRewardActions.addMovementSpeed(0.05F),
            MINING, false);

    public static final SkillNode BRING_DIAMOND_INGOT_2 = deferred(bring(
            "diamond_toolmaking",
            "Diamond Toolmaking",
            BTWItems.diamondIngot,
            -3, -3,
            "Bring 2 diamond ingots.",
            BTWItems.diamondIngot.itemID, 0, false, 2,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F),
            MINING, false),
            () -> NMSkillNodes.BRING_POLISHED_CRYSTAL_SHARD_4,
            () -> NMSkillNodes.BRING_PRECISION_CRYSTAL_GEAR,
            () -> NMSkillNodes.BRING_NICKEL_PLATE_4,
            () -> NMSkillNodes.BRING_DIAMOND_8);

    public static final SkillNode BRING_HEAT_RESISTANT_NICKEL_COMPONENT_2 = deferred(bring(
            "thermal_engineering",
            "Thermal Engineering",
            NMItems.nickelHeatComponent,
            1, 6,
            "Bring 2 heat-resistant nickel components.",
            NMItems.nickelHeatComponent.itemID, 0, false, 2,
            "Unlocks Additional Recipes. 1% less heat damage. +1 to Nether Access unlock", combine(SkillRewardActions.addHeatDamageReduction(0.01F), SkillRewardActions.addNetherAccessProgress()),
            MINING, true),
            () -> NMSkillNodes.BRING_NICKEL_PLATE_4,
            () -> NMSkillNodes.CRAFT_CAULDRON);

    public static final SkillNode BRING_DEADZONE_SHARD_64 = deferred(bring(
            "deadzone_foundry",
            "Deadzone Foundry",
            NMItems.deadzoneShard,
            9, 1,
            "Bring 64 deadzone shards.",
            NMItems.deadzoneShard.itemID, 0, false, 64,
            "Unlocks Additional Recipes. +2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F),
            MINING, false),
            () -> NMSkillNodes.BRING_DENSE_NETHERRACK_CORE_16,
            () -> NMSkillNodes.BRING_NETHERRACK_TIER_THREE_64);

    public static final SkillNode BRING_CARBON_RICH_IRON_MIX_16 = bring(
            "carbon_consolidation", "Carbon Consolidation", NMItems.carbonRichIronMix, 5, 3,
            "Bring 16 carbon-rich iron mix.", NMItems.carbonRichIronMix.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.01F), MINING, false);

    public static final SkillNode BRING_REINFORCED_IRON_INGOT_32 = bring(
            "lithium_reinforcement", "Lithium Reinforcement", NMItems.reinforcedIronIngot, 7, 4,
            "Bring 32 reinforced iron ingots.", NMItems.reinforcedIronIngot.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +1% block breaking speed. +1 to Nether Access unlock", combine(SkillRewardActions.addBlockBreakSpeed(0.01F), SkillRewardActions.addNetherAccessProgress()), MINING, true);

    public static final SkillNode BRING_CARBON_IRON_PLATE_8 = bring(
            "carbon_iron_lamination", "Carbon Iron Lamination", NMItems.carbonIronPlate, 5, 4,
            "Bring 8 Carbon Iron plates.", NMItems.carbonIronPlate.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), MINING, false,
            BRING_CARBON_RICH_IRON_MIX_16);

    public static final SkillNode BRING_REINFORCED_IRON_PLATE_32 = bring(
            "reinforced_iron_lamination", "Reinforced Iron Lamination", NMItems.reinforcedIronPlate, -5, 7,
            "Bring 32 Reinforced Iron plates.", NMItems.reinforcedIronPlate.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F), MINING, false,
            BRING_REINFORCED_IRON_INGOT_32);

    public static final SkillNode BRING_THERMAL_LAMINATE_4 = bring(
            "thermal_suiting", "Thermal Suiting", NMItems.thermalLaminate, -1, 8,
            "Bring 4 thermal laminates.", NMItems.thermalLaminate.itemID, 0, false, 4,
            "Unlocks Additional Recipes. 1% less heat damage.", SkillRewardActions.addHeatDamageReduction(0.01F), MINING, false);

    public static final SkillNode BRING_QUARTZGLASS_INGOT_8 = bring(
            "quartz_lamination", "Quartz Lamination", NMItems.quartzglassIngot, 7, -4,
            "Bring 8 quartzglass ingots.", NMItems.quartzglassIngot.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), MINING, false);

    public static final SkillNode BRING_QUARTZGLASS_PLATE_8 = bring(
            "quartzglass_pressure_lamination", "Quartzglass Pressure Lamination", NMItems.quartzglassPlate, 8, -1,
            "Bring 8 quartzglass plates.", NMItems.quartzglassPlate.itemID, 0, false, 8,
            "Unlocks Additional Recipes. 5% less oxygen loss.", SkillRewardActions.addOxygenLossReduction(0.05F), MINING, false,
            BRING_QUARTZGLASS_INGOT_8);

    public static final SkillNode BRING_TUNGSTEN_PLATE_8 = bring(
            "tungsten_armory", "Tungsten Armory", NMItems.tungstenPlate, -3, 7,
            "Bring 8 tungsten plates.", NMItems.tungstenPlate.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F), MINING, false);

    public static final SkillNode BRING_TEMPERSTEEL_INGOT_4 = deferred(bring(
            "tempersteel_tempering", "Tempersteel Tempering", NMItems.tempersteelIngot, 1, -5,
            "Bring 4 tempersteel ingots.", NMItems.tempersteelIngot.itemID, 0, false, 4,
            "Unlocks Tempersteel tools and armor. +1% block breaking speed.",
            SkillRewardActions.addBlockBreakSpeed(0.01F), MINING, false),
            () -> NMSkillNodes.BRING_TUNGSTEN_PLATE_8,
            () -> NMSkillNodes.BRING_DENSE_NETHERRACK_CORE_16);

    public static final SkillNode BRING_TEMPERSTEEL_INGOT_8 = bring(
            "tempersteel_fieldwork", "Tempersteel Fieldwork", NMItems.tempersteelIngot, 2, -5,
            "Bring 8 tempersteel ingots.", NMItems.tempersteelIngot.itemID, 0, false, 8,
            "+2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F),
            MINING, false, BRING_TEMPERSTEEL_INGOT_4);

    public static final SkillNode BRING_CORESTEEL_INGOT_8 = bring(
            "coresteel_heat_sinks", "Coresteel Heat Sinks", NMItems.coresteelIngot, 8, -5,
            "Bring 8 coresteel ingots.", NMItems.coresteelIngot.itemID, 0, false, 8,
            "Unlocks Additional Recipes. 1% less heat damage. +4% carcass harvesting speed. +1 permanent hotbar slot as an alternative to XP.", combine(SkillRewardActions.addHeatDamageReduction(0.01F), SkillRewardActions.addCarcassHarvestSpeed(0.04F), SkillRewardActions.addPermanentXpHotbarSlots(1)), MINING, false);

    public static final SkillNode BRING_CORESTEEL_PLATE_8 = bring(
            "coresteel_lamination", "Coresteel Lamination", NMItems.coresteelPlate, 9, -5,
            "Bring 8 Coresteel plates.", NMItems.coresteelPlate.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F), MINING, false,
            BRING_CORESTEEL_INGOT_8);

    public static final SkillNode BRING_UNSTABLE_DEADZONE_CHARGE_4 = bring(
            "deadzone_armory", "Deadzone Armory", NMItems.unstableDeadzoneCharge, 9, 8,
            "Bring 4 unstable deadzone charges.", NMItems.unstableDeadzoneCharge.itemID, 0, false, 4,
            "Unlocks Additional Recipes. 1% less heat damage.", SkillRewardActions.addHeatDamageReduction(0.01F), MINING, false);

    public static final SkillNode BRING_DEADZONE_ALLOY_PLATE_8 = bring(
            "deadzone_lamination", "Deadzone Lamination", NMItems.deadzoneAlloyPlate, 6, 8,
            "Bring 8 Deadzone Alloy plates.", NMItems.deadzoneAlloyPlate.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F), MINING, false,
            BRING_UNSTABLE_DEADZONE_CHARGE_4);

    public static final SkillNode BRING_PRESSURE_REGULATOR_2 = bring(
            "pressure_engineering", "Pressure Engineering", NMItems.pressureRegulator, -4, 7,
            "Bring 2 pressure regulators.", NMItems.pressureRegulator.itemID, 0, false, 2,
            "Unlocks Additional Recipes. 5% less oxygen loss.", SkillRewardActions.addOxygenLossReduction(0.05F), MINING, false);

    public static final SkillNode BRING_BLACKGLASS_PLATE_4 = bring(
            "blackglass_lamination", "Blackglass Lamination", NMItems.blackglassPlate, -4, 6,
            "Bring 4 blackglass plates.", NMItems.blackglassPlate.itemID, 0, false, 4,
            "Unlocks Additional Recipes. 5% less oxygen loss.", SkillRewardActions.addOxygenLossReduction(0.05F), MINING, false);

    public static final SkillNode BRING_VERDANT_PLATE_4 = bring(
            "verdant_lamination", "Verdant Lamination", NMItems.verdantPlate, 7, 3,
            "Bring 4 verdant plates.", NMItems.verdantPlate.itemID, 0, false, 4,
            "Unlocks Additional Recipes. 5% less oxygen loss.", SkillRewardActions.addOxygenLossReduction(0.05F), MINING, false);

    public static final SkillNode BRING_SOLAR_CLOTH_4 = bring(
            "solar_expedition", "Solar Expedition", NMItems.solarCloth, -3, 8,
            "Bring 4 solar cloth.", NMItems.solarCloth.itemID, 0, false, 4,
            "Unlocks Additional Recipes. 1% less heat damage.", SkillRewardActions.addHeatDamageReduction(0.01F), MINING, false);

    public static final SkillNode BRING_SIGNAL_ALLOY_INGOT_8 = bring(
            "signal_metallurgy", "Signal Metallurgy", NMItems.signalAlloyIngot, -2, -1,
            "Bring 8 Signal Alloy ingots.", NMItems.signalAlloyIngot.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F), KNOWLEDGE, false);
    public static final SkillNode BRING_SIGNAL_ALLOY_PLATE_8 = bring(
            "signal_lamination", "Signal Lamination", NMItems.signalAlloyPlate, -2, -2,
            "Bring 8 Signal Alloy plates.", NMItems.signalAlloyPlate.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F), KNOWLEDGE, false,
            BRING_SIGNAL_ALLOY_INGOT_8);
    public static final SkillNode BRING_AZURE_CERAMIC_INGOT_8 = bring(
            "azure_ceramics", "Azure Ceramics", NMItems.azureCeramicIngot, 4, -3,
            "Bring 8 Azure Ceramic ingots.", NMItems.azureCeramicIngot.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F), KNOWLEDGE, false);
    public static final SkillNode BRING_AZURE_CERAMIC_PLATE_8 = bring(
            "azure_ceramic_lamination", "Azure Ceramic Lamination", NMItems.azureCeramicPlate, 6, -3,
            "Bring 8 Azure Ceramic plates.", NMItems.azureCeramicPlate.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F), KNOWLEDGE, false,
            BRING_AZURE_CERAMIC_INGOT_8);
    public static final SkillNode BRING_PRISMATIC_INGOT_8 = bring(
            "prismatic_lamination", "Prismatic Lamination", NMItems.prismaticIngot, 6, 2,
            "Bring 8 Prismatic ingots.", NMItems.prismaticIngot.itemID, 0, false, 8,
            "Unlocks Additional Recipes. 1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F), KNOWLEDGE, false);
    public static final SkillNode BRING_PRISMATIC_PLATE_8 = bring(
            "prismatic_plate_lamination", "Prismatic Plate Lamination", NMItems.prismaticPlate, 2, 5,
            "Bring 8 Prismatic plates.", NMItems.prismaticPlate.itemID, 0, false, 8,
            "Unlocks Additional Recipes. 1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F), KNOWLEDGE, false,
            BRING_PRISMATIC_INGOT_8);
    public static final SkillNode BRING_REFINED_PRISMA_ARMOR = itemSet(
            "refined_prisma", "Refined Prisma Wardrobe", NMItems.refinedPrismaChestplate, -3, -1,
            "Bring a full Refined Prisma armor set.", new Item[]{
                    NMItems.refinedPrismaHelmet, NMItems.refinedPrismaChestplate,
                    NMItems.refinedPrismaLeggings, NMItems.refinedPrismaBoots},
            "Unlocks Additional Recipes. 1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F), KNOWLEDGE, false);
    public static final SkillNode BRING_GLASS_ARMOR = itemSet(
            "glass_armor", "Glass Wardrobe", NMItems.glassChestplate, 5, -2,
            "Bring a full Glass armor set.", new Item[]{
                    NMItems.glassHelmet, NMItems.glassChestplate,
                    NMItems.glassLeggings, NMItems.glassBoots},
            "Unlocks Additional Recipes. 1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F), KNOWLEDGE, false);
    public static final SkillNode BRING_DARK_INGOT_8 = bring(
            "dark_armory", "Dark Armory", NMItems.darkIngot, -1, -1,
            "Bring 8 Dark Ingots.", NMItems.darkIngot.itemID, 0, false, 8,
            "Unlocks Additional Recipes. 1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F), RITUAL, false);
    public static final SkillNode BRING_SEALED_QUICKSILVER_INGOT_4 = bring(
            "mercury_sealing", "Mercury Sealing", NMItems.sealedQuicksilverIngot, 8, 1,
            "Bring 4 Sealed Quicksilver ingots.", NMItems.sealedQuicksilverIngot.itemID, 0, false, 4,
            "+2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F), KNOWLEDGE, false);
    public static final SkillNode BRING_SEALED_QUICKSILVER_PLATE_4 = bring(
            "mercury_lamination", "Quicksilver Lamination", NMItems.sealedQuicksilverPlate, 8, 3,
            "Bring 4 Sealed Quicksilver plates.", NMItems.sealedQuicksilverPlate.itemID, 0, false, 4,
            "+2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F), KNOWLEDGE, false,
            BRING_SEALED_QUICKSILVER_INGOT_4);
    public static final SkillNode BRING_ENDSTONE_CERAMIC_PLATE_8 = bring(
            "endstone_ceramic_lamination", "Endstone Ceramic Lamination", NMItems.endstonePlate, 8, 5,
            "Bring 8 Endstone Ceramic plates.", NMItems.endstonePlate.itemID, 0, false, 8,
            "1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F), KNOWLEDGE, false);
    public static final SkillNode BRING_ENDSTONE_ANCHOR_ARMOR = itemSet(
            "endstone_anchor", "Endstone Anchor Wardrobe", NMItems.endstoneChest, 8, 6,
            "Bring a full Endstone Anchor armor set.", new Item[]{
                    NMItems.endstoneHelmet, NMItems.endstoneChest,
                    NMItems.endstoneLeggings, NMItems.endstoneBoots},
            "1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F), KNOWLEDGE, false);

    public static final SkillNode BRING_ROAD_BLOCK_64 = deferred(bring(
            "road_engineering",
            "Road Engineering",
            NMBlocks.blockRoad,
            -3, 5,
            "Bring 64 road blocks.",
            NMBlocks.blockRoad.blockID, 0, false, 64,
            "Unlocks Additional Recipes. +5% movement speed.", SkillRewardActions.addMovementSpeed(0.05F),
            MINING, false),
            () -> NMSkillNodes.BRING_HEAT_RESISTANT_NICKEL_COMPONENT_2,
            () -> NMSkillNodes.BRING_PRECISION_CRYSTAL_GEAR_2);

    public static final SkillNode BRING_PLATINUM_INGOT_4 = deferred(bring(
            "platinum_ingot_4", "Platinum Tools", NMItems.platinumIngot, 4, -5,
            "Bring 4 platinum ingots.", NMItems.platinumIngot.itemID, 0, false, 4,
            "Unlocks platinum armor and tools.", (player, world) -> {}, MINING, false),
            () -> NMSkillNodes.MINE_DIAMOND_ORE_100,
            () -> NMSkillNodes.BRING_DIAMOND_INGOT_8);

    public static final SkillNode BRING_PLATINUM_INGOT_8 = bring(
            "platinum_ingot_8", "Platinum Stockpile", NMItems.platinumIngot, 5, -5,
            "Bring 8 platinum ingots.", NMItems.platinumIngot.itemID, 0, false, 8,
            "Unlocks the Soulforged Armory hand-in.", (player, world) -> {}, MINING, false, BRING_PLATINUM_INGOT_4);

    public static final SkillNode BRING_SOULFORGED_STEEL_INGOT_8 = deferred(bring(
            "soulforged_armory",
            "Soulforged Armory",
            BTWItems.soulforgedSteelIngot,
            9, 2,
            "Bring 8 soulforged steel ingots.",
            BTWItems.soulforgedSteelIngot.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F),
            MINING, false),
            () -> NMSkillNodes.BRING_REFINED_DIAMOND_INGOT_AFTER_WITHER,
            () -> NMSkillNodes.BRING_PLATINUM_INGOT_8,
            () -> NMSkillNodes.BRING_DENSE_NETHERRACK_CORE_16);

    public static final SkillNode BRING_STEEL_BUNCH_8 = deferred(bring(
            "steel_logistics",
            "Steel Logistics",
            NMItems.steelBunch,
            9, 6,
            "Bring 8 steel bunches.",
            NMItems.steelBunch.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F),
            MINING, false),
            () -> NMSkillNodes.BRING_SOULFORGED_STEEL_INGOT_8,
            () -> NMSkillNodes.BRING_BLOOD_ORB_128_II,
            () -> NMSkillNodes.BRING_DEADZONE_SHARD_64);

    public static final SkillNode BRING_LOOSE_STONE_2 = deferred(bring(
            "loose_stones_2",
            "Loose Stone Sampling",
            BTWItems.stone,
            3, 1,
            "Bring 2 loose stones.",
            BTWItems.stone.itemID, 0, true, 2,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F),
            MINING, false),
            () -> NMSkillNodes.BRING_STICK_4);

    public static final SkillNode BRING_LOOSE_STONE_64 = deferred(bring(
            "loose_stones_64",
            "Cobble Consolidation",
            BTWItems.stone,
            4, 0,
            "Bring 64 loose stones.",
            BTWItems.stone.itemID, 0, true, 64,
            "Unlocks Additional Recipes. +1% hammer durability preservation chance.", SkillRewardActions.addHammerDurabilitySaveChance(0.01F),
            MINING, false),
            () -> NMSkillNodes.BRING_LOOSE_STONE_2);

    public static final SkillNode BRING_STRATA_TWO_LOOSE_STONE_128 = deferred(bring(
            "mid_strata_stones_128",
            "Mid-Strata Consolidation",
            new ItemStack(BTWItems.stone, 1, 1),
            -1, -2,
            "Bring 128 loose stones from strata two.",
            BTWItems.stone.itemID, 1, true, 128,
            "Unlocks Additional Recipes. +1% hammer durability preservation chance.", SkillRewardActions.addHammerDurabilitySaveChance(0.01F),
            MINING, false),
            () -> NMSkillNodes.BRING_LOOSE_STONE_64);

    public static final SkillNode BRING_STRATA_THREE_LOOSE_STONE_256 = deferred(bring(
            "deep_strata_stones_256",
            "Deep-Strata Consolidation",
            new ItemStack(BTWItems.stone, 1, 2),
            2, -3,
            "Bring 256 loose stones from strata three.",
            BTWItems.stone.itemID, 2, true, 256,
            "Unlocks Additional Recipes. +1% hammer durability preservation chance.", SkillRewardActions.addHammerDurabilitySaveChance(0.01F),
            MINING, false),
            () -> NMSkillNodes.BRING_STRATA_TWO_LOOSE_STONE_128);

    public static final SkillNode BRING_MAIL_16 = bring(
            "mail_16",
            "Mail Assembly",
            BTWItems.mail,
            -5, 4,
            "Bring 16 mail.",
            BTWItems.mail.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F),
            MINING, false);

    public static final SkillNode BRING_CLAY_PILE_16 = bring(
            "clay_piles_16",
            "Clay Consolidation",
            BTWItems.clayPile,
            1, 1,
            "Bring 16 clay piles.",
            BTWItems.clayPile.itemID, 0, false, 16,
            "Unlocks Additional Recipes. Clay cooks 1,000 ticks faster.", SkillRewardActions.addClayCookTimeReduction(1000),
            MINING, false);

    public static final SkillNode BRING_CLAY_BALL_32 = deferred(bring(
            "clay_balls_32",
            "Potter's Feedstock",
            Item.clay,
            3, 3,
            "Bring 32 clay balls.",
            Item.clay.itemID, 0, false, 32,
            "Unlock Experience gain", SkillRewardActions.unlockExperienceGain(),
            MINING, false),
            () -> NMSkillNodes.BRING_CLAY_PILE_16);



    public static final SkillNode BRING_STONE_BRICK_32 = bring(
            "stone_bricks_32",
            "Stone Architecture",
            BTWItems.stoneBrick,
            4, 5,
            "Bring 32 stone brick items.",
            BTWItems.stoneBrick.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +1% hammer durability preservation chance.", SkillRewardActions.addHammerDurabilitySaveChance(0.01F),
            MINING, false);

    public static final SkillNode BRING_SNOWBALL_32 = bring(
            "snowballs_32",
            "Snow Packing",
            Item.snowball,
            1, 0,
            "Bring 32 snowballs.",
            Item.snowball.itemID, 0, false, 32,
            "+10% shovel speed.", SkillRewardActions.addShovelSpeed(0.10F),
            MINING, false);

    public static final SkillNode BRING_DIRT_PILE_32 = bring(
            "dirt_piles_32",
            "Earth Packing",
            BTWItems.dirtPile,
            1, 2,
            "Bring 32 dirt piles.",
            BTWItems.dirtPile.itemID, 0, false, 32,
            "+10% shovel speed.", SkillRewardActions.addShovelSpeed(0.10F),
            MINING, false);

    public static final SkillNode BRING_SAND_PILE_32 = bring(
            "sand_piles_32",
            "Sand Packing",
            BTWItems.sandPile,
            2, 1,
            "Bring 32 sand piles.",
            BTWItems.sandPile.itemID, 0, false, 32,
            "+10% shovel speed.", SkillRewardActions.addShovelSpeed(0.10F),
            MINING, false);

    public static final SkillNode BRING_GRAVEL_PILE_32 = bring(
            "gravel_piles_32",
            "Gravel Packing",
            BTWItems.gravelPile,
            2, 2,
            "Bring 32 gravel piles.",
            BTWItems.gravelPile.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +10% shovel speed.", SkillRewardActions.addShovelSpeed(0.10F),
            MINING, false);

    public static final SkillNode BRING_UNFIRED_CRUDE_BRICK_16 = bring(
            "unfired_crude_bricks_16",
            "Crude Kiln Load",
            BTWItems.unfiredCrudeBrick,
            0, 3,
            "Bring 16 unfired crude bricks.",
            BTWItems.unfiredCrudeBrick.itemID, 0, false, 16,
            "Clay cooks 1,000 ticks faster.", SkillRewardActions.addClayCookTimeReduction(1000),
            MINING, false,
            BRING_CLAY_64,
            BRING_GRAVEL_PILE_32,
            BRING_DIRT_PILE_32,
            BRING_SAND_PILE_32);

    public static final SkillNode BRING_BRICK_32 = bring(
            "bricks_32",
            "Brick Architecture",
            Item.brick,
            2, -1,
            "Bring 32 bricks.",
            Item.brick.itemID, 0, false, 32,
            "Unlocks Additional Recipes. Clay cooks 1,000 ticks faster.", SkillRewardActions.addClayCookTimeReduction(1000),
            MINING, false,
            BRING_UNFIRED_CRUDE_BRICK_16);
    public static final SkillNode BRING_IRON_ORE_PILE_32 = bring(
            "iron_ore_piles_32",
            "Iron Ore Packing",
            BTWItems.ironOrePile,
            5, -1,
            "Bring 32 iron ore piles.",
            BTWItems.ironOrePile.itemID, 0, false, 32,
            "+1% iron-pile chance.", SkillRewardActions.addIronPileChance(0.01F),
            MINING, false);

    public static final SkillNode BRING_EMERALD_16 = bring(
            "emeralds_16",
            "Emerald Reclamation",
            Item.emerald,
            7, 2,
            "Bring 16 emeralds.",
            Item.emerald.itemID, 0, false, 16,
            "+10% XP gain.", SkillRewardActions.addXpGain(0.10F),
            MINING, false);

    public static final SkillNode BRING_DIAMOND_16 = bring(
            "diamonds_16",
            "Diamond Reclamation",
            Item.diamond,
            7, 7,
            "Bring 16 diamonds.",
            Item.diamond.itemID, 0, false, 16,
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F),
            MINING, false);

    public static final SkillNode BRING_IRON_INGOT_8 = bring(
            "iron_ingots_16",
            "Iron Toolmaking",
            Item.ingotIron,
            -1, 2,
            "Bring 8 iron ingots.",
            Item.ingotIron.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +5% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.05F),
            MINING, false);

    public static final SkillNode BRING_DIAMOND_INGOT_8 = bring(
            "diamond_ingots_8",
            "Diamond Industry",
            BTWItems.diamondIngot,
            -4, 2,
            "Bring 8 diamond ingots.",
            BTWItems.diamondIngot.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F),
            MINING, false);

    public static final SkillNode BRING_STEEL_NUGGET_32 = bring(
            "steel_nuggets_32",
            "Steel Consolidation",
            BTWItems.steelNugget,
            9, 7,
            "Bring 32 steel nuggets.",
            BTWItems.steelNugget.itemID, 0, false, 32,
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F),
            MINING, false);

    public static final SkillNode BRING_SOULFORGED_STEEL_INGOT_16 = bring(
            "soulforged_ingots_16",
            "Soulforged Toolmaking",
            BTWItems.soulforgedSteelIngot,
            4, 8,
            "Bring 16 soulforged steel ingots.",
            BTWItems.soulforgedSteelIngot.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% block breaking speed. +10% carcass harvesting speed.", combine(SkillRewardActions.addBlockBreakSpeed(0.01F), SkillRewardActions.addCarcassHarvestSpeed(0.10F)),
            MINING, false);

    public static final SkillNode BRING_STEEL_ARMOR_PLATE_16 = deferred(bring(
            "steel_armor_plates_16",
            "Plate Armoring",
            BTWItems.steelArmorPlate,
            3, 8,
            "Bring 16 steel armor plates.",
            BTWItems.steelArmorPlate.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F),
            MINING, false),
            () -> NMSkillNodes.BRING_SOULFORGED_STEEL_INGOT_16);

    public static final SkillNode SMELT_IRON_NUGGET_128 = deferred(counter(
            "kiln_iron_128",
            "Kiln Ironmaster",
            BTWItems.ironNugget,
            -2, 0,
            "Smelt 128 iron nuggets in a kiln.",
            (p, w) -> SkillHandler.getPlayerData(p).ironNuggetsKilned >= 128,
            "Unlocks Additional Recipes. +5% kiln processing speed.", SkillRewardActions.addKilnSpeed(0.05F),
            MINING, false),
            () -> NMSkillNodes.BRING_IRON_INGOT_8);

    // Husbandry

    public static final SkillNode HARVEST_TALL_GRASS_1000 = counter(
            "grass_harvest",
            "Grass Reaper",
            Block.tallGrass,
            3, -2,
            "Harvest 1,000 tall grass.",
            (p, w) -> SkillHandler.getPlayerData(p).tallGrassMined >= 1000,
            "+2% hemp-seed chance when hoeing grass.", SkillRewardActions.addHempSeedChance(0.02F),
            HUSBANDRY, false);


    public static final SkillNode BRING_DRIED_PLANT_FIBER_16 = bring(
            "dried_fiber_hemp",
            "Fiber Seed Lore",
            NMItems.driedPlantFiber,
            4, -2,
            "Bring 16 dried plant fibers.",
            NMItems.driedPlantFiber.itemID, 0, false, 16,
            "+2% hemp-seed chance.", SkillRewardActions.addHempSeedChance(0.02F),
            HUSBANDRY, false);

    public static final SkillNode PLANT_SAPLING_100 = counter(
            "sapling_planter",
            "Forest Planter",
            Block.sapling,
            2, 6,
            "Plant 100 saplings.",
            (p, w) -> SkillHandler.getPlayerData(p).saplingsPlanted >= 100,
            "+5% twig drop chance.", SkillRewardActions.addTwigDropChance(0.05F),
            HUSBANDRY, false);

    public static final SkillNode BRING_GRASS_BLOCK = deferred(bring(
            "grass_block_hemp",
            "Sod Examination",
            Block.grass,
            1, 5,
            "Bring 1 grass block.",
            Block.grass.blockID, 0, false, 1,
            "+2% hemp-seed chance.", SkillRewardActions.addHempSeedChance(0.02F),
            HUSBANDRY, false),
            () -> NMSkillNodes.HARVEST_TALL_GRASS_1000);


    public static final SkillNode TAME_ANIMAL_1 = counter(
            "nether_tamer",
            "Tamer",
            Item.leash,
            3, 0,
            "Tame 1 animal.",
            (p, w) -> SkillHandler.getPlayerData(p).animalsTamed >= 1,
            "Food spoils globally 5% slower. -3% pollution produced globally.", combine(SkillRewardActions.slowFoodSpoilageGlobally(), SkillRewardActions.addGlobalPollutionReduction(0.03F)),
            HUSBANDRY, true);

    public static final SkillNode TAME_ANIMAL_8 = counter(
            "nether_tamer_8",
            "Portal Animal Offering",
            Item.leash,
            -3, 1,
            "Tame 8 animals.",
            (p, w) -> SkillHandler.getPlayerData(p).animalsTamed >= 8,
            "+1 to Nether Access unlock. -3% pollution produced globally.", combine(SkillRewardActions.addNetherAccessProgress(), SkillRewardActions.addGlobalPollutionReduction(0.03F)),
            HUSBANDRY, true,
            TAME_ANIMAL_1);
    public static final SkillNode REMOVE_WEED_500 = counter(
            "xp_cap_removal",
            "Weed Transcendence",
            BTWItems.hempSeeds,
            -3, 0,
            "Remove weeds 500 times.",
            (p, w) -> SkillHandler.getPlayerData(p).weedsRemoved >= 500,
            "Experience level can exceed 30.", SkillRewardActions.unlockXpAboveThirty(),
            HUSBANDRY, false);

    public static final SkillNode CATCH_FISH_50 = counter(
            "rare_fishing",
            "Rare Angler",
            Item.fishingRod,
            6, 3,
            "Catch 50 fish.",
            (p, w) -> SkillHandler.getPlayerData(p).fishCaught >= 50,
            "+5% rare-fish chance.", SkillRewardActions.addRareFishChance(0.05F),
            HUSBANDRY, false);

    public static final SkillNode COOK_FOOD_200 = counter(
            "cooked_preservation",
            "Preserving Cook",
            Item.beefCooked,
            2, -2,
            "Cook 200 food items.",
            (p, w) -> SkillHandler.getPlayerData(p).foodCooked >= 200,
            "Raw food globally spoils 5% slower. +1 to Wood Gravity unlock. -3% pollution produced globally.", combine(SkillRewardActions.slowFoodSpoilageGlobally(), SkillRewardActions.addWoodGravityProgress(), SkillRewardActions.addGlobalPollutionReduction(0.03F)),
            HUSBANDRY, true);

    public static final SkillNode BREAK_DIRT_1000 = counter(
            "dirt_shovel",
            "Dirt Familiarity",
            Block.dirt,
            6, -2,
            "Break 1,000 dirt.",
            (p, w) -> SkillHandler.getPlayerData(p).dirtMined >= 1000,
            "Shovels mine 5% faster.", SkillRewardActions.addShovelSpeed(0.05F),
            HUSBANDRY, false);

    public static final SkillNode BREAK_DIRT_2000 = deferred(counter(
            "dirt_fiber",
            "Soil Fiber Mastery",
            Block.dirt,
            0, 5,
            "Break 2,000 dirt.",
            (p, w) -> SkillHandler.getPlayerData(p).dirtMined >= 2000,
            "Tall grass always drops plant fiber.", SkillRewardActions.alwaysDropPlantFiberFromTallGrass(),
            HUSBANDRY, false),
            () -> NMSkillNodes.BREAK_DIRT_1000);

    public static final SkillNode BRING_LOG_64 = deferred(bringAny(
            "log_twigs",
            "Logged Branches",
            Block.wood,
            5, 4,
            "Bring 64 logs (any mixture of wood types).",
            64, NMSkillNodes::getLogItems,
            "+5% twig drop chance.", SkillRewardActions.addTwigDropChance(0.05F),
            HUSBANDRY, false), () -> NMSkillNodes.BRING_LOG_16);

    public static final SkillNode BRING_CALAMARI_16 = bring(
            "calamari_loot",
            "Calamari Tribute",
            NMItems.calamari,
            6, 4,
            "Bring 16 calamari.",
            NMItems.calamari.itemID, 0, false, 16,
            "+5% mob drops.", SkillRewardActions.addMobLootChance(0.05F),
            HUSBANDRY, false);

    public static final SkillNode PLANT_CROP_200 = counter(
            "crop_hemp",
            "Crop Rotation",
            Block.crops,
            6, 1,
            "Plant 200 crops.",
            (p, w) -> SkillHandler.getPlayerData(p).cropsPlanted >= 200,
            "+5% hemp-seed chance when hoeing grass.", SkillRewardActions.addHempSeedChance(0.05F),
            HUSBANDRY, false);

    public static final SkillNode BRING_WOOL_128 = bring(
            "bedroll_recipe",
            "Portable Bedding",
            BTWItems.wool,
            -3, -4,
            "Bring 128 wool.",
            BTWItems.wool.itemID, 0, false, 128,
            "Unlocks Additional Recipes. 1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F),
            HUSBANDRY, false);

    public static final SkillNode BRING_FEATHER_64 = bring(
            "chicken_feed_recipe",
            "Feathered Nutrition",
            Item.feather,
            -3, 4,
            "Bring 64 feathers.",
            Item.feather.itemID, 0, false, 64,
            "Unlocks Additional Recipes. 1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F),
            HUSBANDRY, false);

    public static final SkillNode BREED_ANIMAL_50 = counter(
            "leather_breeding",
            "Breeder's Leather",
            Item.leather,
            9, 2,
            "Breed 50 animals.",
            (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).animalsBred) >= 50,
            "+10% mob drops.", SkillRewardActions.addMobLootChance(0.1f),
            HUSBANDRY, false);

    public static final SkillNode BRING_SUGAR_CANE_256 = bring(
            "better_lithium_salt",
            "Sweet Lithium",
            Item.reed,
            6, -5,
            "Bring 256 sugar cane.",
            Item.reed.itemID, 0, false, 256,
            "Unlocks Additional Recipes. +2% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.02F),
            HUSBANDRY, false);

    public static final SkillNode MILK_COW_100 = counter(
            "cake_recipe",
            "Dairy Patissier",
            Item.bucketMilk,
            -3, 2,
            "Milk cows 100 times.",
            (p, w) -> SkillHandler.getPlayerData(p).cowsMilked >= 100,
            "Unlocks Additional Recipes. 1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F),
            HUSBANDRY, false);

    public static final SkillNode BRING_PUMPKIN_64 = bring(
            "pumpkin_fiber",
            "Pumpkin Mulch",
            BTWBlocks.freshPumpkin,
            -2, 6,
            "Bring 64 pumpkins.",
            BTWBlocks.freshPumpkin.blockID, 0, false, 64,
            "+10% tall-grass plant-fiber chance.", SkillRewardActions.addTallGrassPlantFiberChance(0.10F),
            HUSBANDRY, false);

    public static final SkillNode BRING_PLANT_FIBER_1024 = bring(
            "fiber_to_straw",
            "Fiber Compression",
            NMItems.plantFiber,
            5, -2,
            "Bring 1,024 plant fibers.",
            NMItems.plantFiber.itemID, 0, false, 1024,
            "Unlocks Additional Recipes. +1% plant-fiber chance from tall grass.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F),
            HUSBANDRY, false);

    public static final SkillNode BRING_RARE_FISH_32 = deferred(specialBring(
            "rare_fish_trophies",
            "Trophy Angler",
            NMItems.swordfish,
            6, 5,
            "Bring 32 rare fish.",
            32,
            "+5% rare-fish chance.", SkillRewardActions.addRareFishChance(0.05F),
            HUSBANDRY, false),
            () -> NMSkillNodes.CATCH_FISH_50);

    public static final SkillNode BRING_DRIED_PLANT_FIBER_300 = bring(
            "oxygen_mask_recipe",
            "Fiber Filtration",
            NMItems.driedPlantFiber,
            3, -5,
            "Bring 300 dried plant fiber.",
            NMItems.driedPlantFiber.itemID, 0, false, 300,
            "Unlocks Additional Recipes. +1% plant-fiber chance from tall grass.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F),
            HUSBANDRY, false);

    public static final SkillNode BREAK_LEAF_500 = counter(
            "leaf_twigs",
            "Leaf Sifter",
            Block.leaves,
            4, 4,
            "Break 500 leaves.",
            (p, w) -> SkillHandler.getPlayerData(p).leavesMined >= 500,
            "+5% twig drop chance.", SkillRewardActions.addTwigDropChance(0.05F),
            HUSBANDRY, false);

    public static final SkillNode BRING_MELON_BLOCK_64 = bring(
            "melon_damage",
            "Melon Musculature",
            Block.melon,
            -3, 6,
            "Bring 64 melon blocks.",
            Block.melon.blockID, 0, false, 64,
            "+1% melee damage.", SkillRewardActions.addMeleeDamage(0.01F),
            HUSBANDRY, false);

    public static final SkillNode HARVEST_MATURE_CROP_500 = deferred(counter(
            "mature_crop_hemp",
            "Mature Harvest",
            Block.crops,
            6, 2,
            "Harvest 500 fully-grown crops.",
            (p, w) -> SkillHandler.getPlayerData(p).fullyGrownCropsHarvested >= 500,
            "+2% hemp-seed chance.", SkillRewardActions.addHempSeedChance(0.02F),
            HUSBANDRY, false),
            () -> NMSkillNodes.PLANT_CROP_200);

    public static final SkillNode BRING_CURED_MEAT_16 = deferred(bring(
            "cured_preservation",
            "Cured Example",
            BTWItems.curedMeat,
            6, -1,
            "Bring 16 cured meat.",
            BTWItems.curedMeat.itemID, 0, false, 16,
            "Raw food spoils 5% slower.", SkillRewardActions.slowFoodSpoilage(),
            HUSBANDRY, false),
            () -> NMSkillNodes.KILL_MOB_16);

    public static final SkillNode BRING_BONEMEAL_256 = bring(
            "bonemeal_fiber",
            "Bonemeal Fiber",
            new ItemStack(Item.dyePowder, 1, 15),
            9, -1,
            "Bring 256 bonemeal.",
            Item.dyePowder.itemID, 15, true, 256,
            "+10% tall-grass plant-fiber chance. +12% millstone processing speed.", combine(SkillRewardActions.addTallGrassPlantFiberChance(0.10F), SkillRewardActions.addMillstoneSpeed(0.12F)),
            HUSBANDRY, false);

    public static final SkillNode REMOVE_WEED_1000 = deferred(counter(
            "nether_wart_farming",
            "Weed Sovereignty",
            Item.netherStalkSeeds,
            -3, -1,
            "Remove weeds 1,000 times.",
            (p, w) -> SkillHandler.getPlayerData(p).weedsRemoved >= 1000,
            "Nether wart can be farmed.", SkillRewardActions.unlockNetherWartFarming(),
            HUSBANDRY, false),
            () -> NMSkillNodes.REMOVE_WEED_500);

    public static final SkillNode BRING_FOUL_FOOD_256 = deferred(bring(
            "foul_preservation",
            "Spoilage Autopsy",
            BTWItems.foulFood,
            6, 0,
            "Bring 256 foul food.",
            BTWItems.foulFood.itemID, 0, false, 256,
            "Raw food spoils 5% slower.", SkillRewardActions.slowFoodSpoilage(),
            HUSBANDRY, false),
            () -> NMSkillNodes.BRING_CURED_MEAT_16);

    public static final SkillNode BRING_DANDELION_16 = bring(
            "dandelion_notes_i",
            "Dandelion Notes I",
            Block.plantYellow,
            2, 1,
            "Bring 16 dandelions.",
            Block.plantYellow.blockID, 0, false, 16,
            "+1% plant-fiber chance from tall grass.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F),
            HUSBANDRY, false);

    public static final SkillNode BRING_ANOTHER_DANDELION_16 = deferred(bring(
            "dandelion_notes_ii",
            "Dandelion Notes II",
            Block.plantYellow,
            5, 3,
            "Bring another 16 dandelions.",
            Block.plantYellow.blockID, 0, false, 16,
            "+1% plant-fiber chance from tall grass.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F),
            HUSBANDRY, false),
            () -> NMSkillNodes.BRING_DANDELION_16);

    public static final SkillNode BRING_SUGAR_CANE = bring(
            "sugar_cane_notes",
            "Sugar-Cane Notes",
            Item.reed,
            3, 1,
            "Bring 1 sugar cane.",
            Item.reed.itemID, 0, false, 1,
            "Unlocks Additional Recipes. +1% plant-fiber chance from tall grass.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F),
            HUSBANDRY, false);

    public static final SkillNode BRING_POPPY_16 = bring(
            "poppy_notes",
            "Poppy Notes",
            Block.plantRed,
            3, 2,
            "Bring 16 poppies.",
            Block.plantRed.blockID, 0, false, 16,
            "Unlocks Additional Recipes. +1% plant-fiber chance from tall grass.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F),
            HUSBANDRY, false);

    public static final SkillNode BRING_SPIDER_SILK_2 = bring(
            "spider_silk_string",
            "Spider-Silk Twisting",
            NMItems.spiderSilk,
            2, 2,
            "Bring 2 spider silk.",
            NMItems.spiderSilk.itemID, 0, false, 2,
            "Unlocks Additional Recipes. +1% rare-fish chance.", SkillRewardActions.addRareFishChance(0.01F),
            HUSBANDRY, false);

    public static final SkillNode BRING_RAW_PORKCHOP_16 = bring(
            "pork_oven_pattern",
            "Pork Roasting",
            Item.porkRaw,
            1, 2,
            "Bring 16 raw porkchops.",
            Item.porkRaw.itemID, 0, false, 16,
            "Unlocks Additional Recipes. 1% slower food spoilage. +2% carcass harvesting speed.", combine(SkillRewardActions.multiplyFoodSpoilageRate(0.99F), SkillRewardActions.addCarcassHarvestSpeed(0.02F)),
            HUSBANDRY, false);

    public static final SkillNode BRING_RED_MUSHROOM_32 = bring(
            "mushroom_hotbar",
            "Mushroom Foraging",
            BTWItems.redMushroom,
            1, 1,
            "Bring 32 red mushrooms.",
            BTWItems.redMushroom.itemID, 0, false, 32,
            "+1 hotbar slot.", SkillRewardActions.addHotbarSlots(1),
            HUSBANDRY, false);

    public static final SkillNode BRING_SAWDUST_16 = bring(
            "sawdust_campfire",
            "Dry Tinder",
            BTWItems.sawDust,
            1, 0,
            "Bring 16 sawdust.",
            BTWItems.sawDust.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% plant-fiber chance from tall grass.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F),
            HUSBANDRY, false);

    public static final SkillNode VISIT_UNIQUE_BIOME_10 = deferred(counter(
            "biome_nether_progress",
            "Portal Site Survey",
            Item.map,
            4, -5,
            "Visit 10 unique biomes.",
            (p, w) -> SkillHandler.getPlayerData(p).getVisitedBiomeCount() >= 10,
            "+1 to Nether Access unlock. -3% pollution produced globally.", combine(SkillRewardActions.addNetherAccessProgress(), SkillRewardActions.addGlobalPollutionReduction(0.03F)),
            HUSBANDRY, true),
            () -> NMSkillNodes.VISIT_UNIQUE_BIOME_4);

    public static final SkillNode BRING_DRILL_1 = deferred(bring(
            "bring_drill",
            "Driller",
            NMItems.drill,
            3, 4,
            "Bring 1 Drill.",
            NMItems.drill.itemID, 0, false, 1,
            "Food spoils 10% faster.", SkillRewardActions.multiplyFoodSpoilageRate(1.1f),
            HUSBANDRY, false),
            () -> NMSkillNodes.BRING_SAWDUST_16);

    public static final SkillNode BRING_BARK_16 = bring(
            "bark_64",
            "Bark Bundling",
            BTWItems.bark,
            2, 0,
            "Bring 16 bark.",
            BTWItems.bark.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% plant-fiber chance from tall grass.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F),
            HUSBANDRY, false);

    public static final SkillNode BRING_BONE_CARVING_16 = bring(
            "bone_carvings_16",
            "Hook Carving",
            BTWItems.boneCarving,
            2, 4,
            "Bring 16 bone carvings.",
            BTWItems.boneCarving.itemID, 0, false, 16,
            "+10% rare fish chance. +2% carcass harvesting speed.", combine(SkillRewardActions.addRareFishChance(0.1f), SkillRewardActions.addCarcassHarvestSpeed(0.02F)),
            HUSBANDRY, false);

    public static final SkillNode BRING_BONE_FISH_HOOK_8 = deferred(bring(
            "bone_hooks_8",
            "Primitive Angling",
            BTWItems.boneFishHook,
            1, 4,
            "Bring 8 bone fish hooks.",
            BTWItems.boneFishHook.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +1% rare-fish chance.", SkillRewardActions.addRareFishChance(0.01F),
            HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_CARVING_16);

    public static final SkillNode BRING_BAT_WING_16 = deferred(bring(
            "bat_wings_16",
            "Nocturnal Baiting",
            BTWItems.batWing,
            0, 4,
            "Bring 16 bat wings.",
            BTWItems.batWing.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% rare-fish chance.", SkillRewardActions.addRareFishChance(0.01F),
            HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_HEMP_FIBER_32 = bring(
            "hemp_fibers_32",
            "Ropework",
            BTWItems.hempFibers,
            9, 4,
            "Bring 32 hemp fibers.",
            BTWItems.hempFibers.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +2% hemp-seed chance.", SkillRewardActions.addHempSeedChance(0.02F),
            HUSBANDRY, false);

    public static final SkillNode BRING_HEMP_32 = bring(
            "hemp_32",
            "Hemp Textile Stockpile",
            BTWItems.hemp,
            9, 3,
            "Bring 32 hemp.",
            BTWItems.hemp.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +2% hemp-seed chance.", SkillRewardActions.addHempSeedChance(0.02F),
            HUSBANDRY, false);

    public static final SkillNode BRING_LEATHER_STRAP_16 = bring(
            "leather_straps_16",
            "Strapped Joinery",
            BTWItems.leatherStrap,
            5, 8,
            "Bring 16 leather straps.",
            BTWItems.leatherStrap.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% armor durability preservation. +1 to Nether Access unlock", combine(SkillRewardActions.addArmorDurabilitySaveChance(0.02F), SkillRewardActions.addNetherAccessProgress()),
            HUSBANDRY, true);

    public static final SkillNode BRING_WOOL_16 = bring(
            "wool_16_needles",
            "Knitting Materials",
            BTWItems.wool,
            -3, -3,
            "Bring 16 wool.",
            BTWItems.wool.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% hemp-seed chance.", SkillRewardActions.addHempSeedChance(0.02F),
            HUSBANDRY, false);

    public static final SkillNode BRING_KNITTING_NEEDLE_4 = deferred(bring(
            "knitting_needles_4",
            "Needlework Practice",
            BTWItems.knittingNeedles,
            7, -5,
            "Bring 4 knitting needles.",
            BTWItems.knittingNeedles.itemID, 0, false, 4,
            "Unlocks Additional Recipes. +2% hemp-seed chance.", SkillRewardActions.addHempSeedChance(0.02F),
            HUSBANDRY, false),
            () -> NMSkillNodes.BRING_WOOL_16);

    public static final SkillNode BRING_WOOL_KNIT_16 = deferred(bring(
            "wool_knit_16",
            "Knitted Protection",
            BTWItems.woolKnit,
            8, -5,
            "Bring 16 wool knit.",
            BTWItems.woolKnit.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F),
            HUSBANDRY, false),
            () -> NMSkillNodes.BRING_KNITTING_NEEDLE_4);

    public static final SkillNode BRING_PADDING_16 = deferred(bring(
            "padding_16",
            "Padded Protection",
            BTWItems.padding,
            9, 7,
            "Bring 16 padding.",
            BTWItems.padding.itemID, 0, false, 16,
            "Unlocks Additional Recipes. Villagers starve 2% slower.", SkillRewardActions.slowVillagerStarvationGlobally(0.98F),
            HUSBANDRY, true),
            () -> NMSkillNodes.BRING_FABRIC_16);

    public static final SkillNode BRING_TANNED_LEATHER_16 = bring(
            "tanned_leather_16",
            "Tanned Armoring",
            BTWItems.tannedLeather,
            7, 8,
            "Bring 16 tanned leather.",
            BTWItems.tannedLeather.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F),
            HUSBANDRY, false);

    public static final SkillNode BRING_SUGAR_CANE_16 = bring(
            "sugar_cane_16_wicker",
            "Wicker Supply",
            Item.reed,
            -3, 5,
            "Bring 16 sugar cane.",
            Item.reed.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% plant-fiber chance from tall grass.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F),
            HUSBANDRY, false);

    public static final SkillNode BRING_WICKER_PANE_16 = deferred(bring(
            "wicker_panes_16",
            "Wicker Architecture",
            BTWItems.wickerPane,
            1, 8,
            "Bring 16 wicker panes.",
            BTWItems.wickerPane.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% hemp-seed chance.", SkillRewardActions.addHempSeedChance(0.02F),
            HUSBANDRY, false),
            () -> NMSkillNodes.BRING_SUGAR_CANE_16);

    public static final SkillNode BRING_STRAW_32 = bring(
            "straw_32",
            "Thatching Stockpile",
            BTWItems.straw,
            0, 6,
            "Bring 32 straw.",
            BTWItems.straw.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +1% plant-fiber chance from tall grass.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F),
            HUSBANDRY, false);

    public static final SkillNode BRING_POTASH_16 = bring(
            "potash_16",
            "Alkaline Chemistry",
            BTWItems.potash,
            -2, 8,
            "Bring 16 potash.",
            BTWItems.potash.itemID, 0, false, 16,
            "+1% plant-fiber chance from tall grass.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F),
            HUSBANDRY, false);

    public static final SkillNode BRING_DUNG_16 = bring(
            "dung_16",
            "Tanning Reagent",
            BTWItems.dung,
            -1, 6,
            "Bring 16 dung.",
            BTWItems.dung.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% plant-fiber chance from tall grass.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F),
            HUSBANDRY, false);

    public static final SkillNode BRING_SCOURED_LEATHER_16 = bring(
            "scoured_leather_16",
            "Whole-Hide Tanning",
            BTWItems.scouredLeather,
            9, 8,
            "Bring 16 scoured leather.",
            BTWItems.scouredLeather.itemID, 0, false, 16,
            "+1% plant-fiber chance from tall grass.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F),
            HUSBANDRY, false);

    public static final SkillNode BRING_CUT_SCOURED_LEATHER_16 = bring(
            "cut_scoured_leather_16",
            "Cut-Hide Tanning",
            BTWItems.cutScouredLeather,
            8, 8,
            "Bring 16 cut scoured leather.",
            BTWItems.cutScouredLeather.itemID, 0, false, 16,
            "+1% plant-fiber chance from tall grass.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F),
            HUSBANDRY, false);

    public static final SkillNode BRING_TALLOW_16 = bring(
            "tallow_16",
            "Chandler's Reserve",
            BTWItems.tallow,
            0, 8,
            "Bring 16 tallow.",
            BTWItems.tallow.itemID, 0, false, 16,
            "Unlocks Additional Recipes. 1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F),
            HUSBANDRY, false);

    public static final SkillNode BRING_FLOUR_32 = bring(
            "flour_32",
            "Milled Flour Reserve",
            BTWItems.flour,
            9, -3,
            "Bring 32 flour.",
            BTWItems.flour.itemID, 0, false, 32,
            "Unlocks Additional Recipes. 1% slower food spoilage. +16% millstone processing speed.", combine(SkillRewardActions.multiplyFoodSpoilageRate(0.99F), SkillRewardActions.addMillstoneSpeed(0.16F)),
            HUSBANDRY, false);

    public static final SkillNode BRING_BREAD_DOUGH_16 = deferred(bring(
            "bread_dough_16",
            "Baker's Batch",
            BTWItems.breadDough,
            9, -2,
            "Bring 16 bread dough.",
            BTWItems.breadDough.itemID, 0, false, 16,
            "1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F),
            HUSBANDRY, false),
            () -> NMSkillNodes.BRING_FLOUR_32);

    public static final SkillNode BRING_RAW_EGG_16 = bring(
            "raw_eggs_16",
            "Egg Cookery",
            BTWItems.rawEgg,
            -3, 3,
            "Bring 16 raw eggs.",
            BTWItems.rawEgg.itemID, 0, false, 16,
            "Unlocks Additional Recipes. 1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F),
            HUSBANDRY, false);

    public static final SkillNode BRING_COCOA_BEAN_16 = bring(
            "cocoa_beans_16",
            "Chocolate Cookery",
            BTWItems.cocoaBeans,
            -3, -2,
            "Bring 16 cocoa beans.",
            BTWItems.cocoaBeans.itemID, 0, false, 16,
            "1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F),
            HUSBANDRY, false);

    public static final SkillNode BRING_CHOCOLATE_16 = deferred(bring(
            "chocolate_16",
            "Cookie Dough Cookery",
            BTWItems.chocolate,
            9, 1,
            "Bring 16 chocolate.",
            BTWItems.chocolate.itemID, 0, false, 16,
            "Unlocks Additional Recipes. 1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F),
            HUSBANDRY, false),
            () -> NMSkillNodes.BRING_COCOA_BEAN_16);

    public static final SkillNode BRING_PUMPKIN_8 = bring(
            "pumpkins_16",
            "Pumpkin Cookery",
            BTWBlocks.freshPumpkin,
            4, 5,
            "Bring 8 pumpkins.",
            BTWBlocks.freshPumpkin.blockID, 0, false, 8,
            "Unlocks Additional Recipes. 1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F),
            HUSBANDRY, false);

    public static final SkillNode BRING_BROWN_MUSHROOM_32 = bring(
            "brown_mushrooms_32",
            "Mushroom Cookery",
            BTWItems.brownMushroom,
            3, 5,
            "Bring 32 brown mushrooms.",
            BTWItems.brownMushroom.itemID, 0, false, 32,
            "Unlocks Additional Recipes. 1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F),
            HUSBANDRY, false);

    public static final SkillNode BRING_RAW_MUTTON_16 = deferred(bring(
            "raw_mutton_16",
            "Kebab Butchery",
            BTWItems.rawMutton,
            2, 5,
            "Bring 16 raw mutton.",
            BTWItems.rawMutton.itemID, 0, false, 16,
            "Unlocks Additional Recipes. 1% slower food spoilage. +2% carcass harvesting speed.", combine(SkillRewardActions.multiplyFoodSpoilageRate(0.99F), SkillRewardActions.addCarcassHarvestSpeed(0.02F)),
            HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BROWN_MUSHROOM_32);

    public static final SkillNode BRING_TANNED_LEATHER_ARMOR_SET = deferred(armorSet(
            "tanned_armor_set",
            "Complete Tanned Harness",
            BTWItems.tannedLeatherChest,
            6, 8,
            "Bring a full set of tanned leather armor.",
            "Unlocks Additional Recipes. +2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F),
            HUSBANDRY, false),
            () -> NMSkillNodes.BRING_TANNED_LEATHER_16);

    // Ritual

    public static final SkillNode BRING_WITCH_WART_64 = bring(
            "brewing_stand_use",
            "Witch Wart Alchemy",
            BTWItems.witchWart,
            1, 0,
            "Bring 64 witch warts.",
            BTWItems.witchWart.itemID, 0, false, 64,
            "Brewing stands can be used.", SkillRewardActions.unlockBrewingStandUse(),
            RITUAL, false);

    public static final SkillNode BRING_ENCHANTMENT_TABLE = bring(
            "nether_enchant_table",
            "Portal Enchantment Experimentation",
            Block.enchantmentTable,
            0, 4,
            "Bring 1 enchantment table.",
            Block.enchantmentTable.blockID, 0, false, 1,
            "+1 to Nether Access unlock", SkillRewardActions.addNetherAccessProgress(),
            RITUAL, true);

    public static final SkillNode BRING_BLOOD_ORB_64 = bring(
            "nether_blood_orbs",
            "Blood Portal Offering",
            NMItems.bloodOrb,
            4, 0,
            "Bring 64 blood orbs.",
            NMItems.bloodOrb.itemID, 0, false, 64,
            "+1 to Nether Access unlock -3% pollution produced globally.", combine(SkillRewardActions.addNetherAccessProgress(), SkillRewardActions.addGlobalPollutionReduction(0.03F)),
            RITUAL, true);

    public static final SkillNode BRING_POTION_8 = deferred(bring(
            "potions_8_xp",
            "Tasted Experience",
            Item.potion,
            5, 3,
            "Bring 8 potions of any kind.",
            Item.potion.itemID, 0, false, 8,
            "+10% experience gained.", SkillRewardActions.addXpGain(0.10F),
            RITUAL, false),
            () -> NMSkillNodes.BRING_WITCH_WART_64);

    public static final SkillNode BRING_BLAZE_POWDER_16 = bring(
            "blaze_powder_rods",
            "Blaze Distillation",
            Item.blazePowder,
            4, 3,
            "Bring 16 blaze powder.",
            Item.blazePowder.itemID, 0, false, 16,
            "+10% blaze-rod drop chance.", SkillRewardActions.addBlazeRodDropChance(0.10F),
            RITUAL, false);

    public static final SkillNode BRING_VESSEL_OF_THE_DRAGON = bring(
            "nether_dragon_vessel",
            "Vessel Portal Offering",
            BTWBlocks.dragonVessel,
            0, -2,
            "Bring 1 Vessel of the Dragon.",
            BTWBlocks.dragonVessel.blockID, 0, false, 1,
            "+1 to Nether Access unlock", SkillRewardActions.addNetherAccessProgress(),
            RITUAL, true);

    public static final SkillNode BRING_NETHER_WART_64 = deferred(bring(
            "netherwart_brew_speed",
            "Wart Fermentation",
            Item.netherStalkSeeds,
            4, 2,
            "Bring 64 nether wart.",
            Item.netherStalkSeeds.itemID, 0, false, 64,
            "+10% brewing speed.", SkillRewardActions.addBrewingSpeed(0.10F),
            RITUAL, false),
            () -> NMSkillNodes.BRING_WITCH_WART_64);

    public static final SkillNode CRAFT_CAULDRON = counter(
            "lithium_stabilizer_recipe",
            "Cauldron Stabilization",
            BTWBlocks.cauldron,
            1, 2,
            "Craft a cauldron and complete its achievement.",
            (p, w) -> AchievementHandler.hasUnlocked(p, BTWAchievements.CRAFT_CAULDRON),
            "Unlocks Additional Recipes. +1% brewing speed.", SkillRewardActions.addBrewingSpeed(0.01F),
            RITUAL, false);

    public static final SkillNode BRING_POTION_40 = deferred(bring(
            "potions_40_damage",
            "Combat Draughts",
            Item.potion,
            5, 4,
            "Bring 40 potions of any kind.",
            Item.potion.itemID, 0, false, 40,
            "+2% melee damage.", SkillRewardActions.addMeleeDamage(0.02F),
            RITUAL, false),
            () -> NMSkillNodes.BRING_POTION_8);

    public static final SkillNode BRING_BLOOD_ORB_128_I = deferred(bring(
            "blood_orbs_128_damage",
            "Blood Strength",
            NMItems.bloodOrb,
            -1, 1,
            "Bring 128 blood orbs.",
            NMItems.bloodOrb.itemID, 0, false, 128,
            "+5% melee damage.", SkillRewardActions.addMeleeDamage(0.05F),
            RITUAL, false),
            () -> NMSkillNodes.BRING_BLOOD_ORB_64);

    public static final SkillNode BRING_BLOOD_INGOT_16 = deferred(bring(
            "blood_armory",
            "Blood Armory",
            NMItems.bloodIngot,
            -1, 0,
            "Bring 16 blood ingots.",
            NMItems.bloodIngot.itemID, 0, false, 16,
            "Unlocks Additional Recipes. 1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F),
            RITUAL, false),
            () -> NMSkillNodes.BRING_BLOOD_ORB_64);

    public static final SkillNode BRING_SPIDER_EYE_64 = bring(
            "spider_eye_loot",
            "Arachnid Offering",
            Item.spiderEye,
            1, 1,
            "Bring 64 spider eyes.",
            Item.spiderEye.itemID, 0, false, 64,
            "+5% mob drops.", SkillRewardActions.addMobLootChance(0.05F),
            RITUAL, false);

    public static final SkillNode BRING_END_ACCORD = bring(
            "end_accord",
            "End Accord",
            NMItems.endAccord,
            2, -2,
            "Bring the accord assembled from all four Tier 3 commissions.",
            NMItems.endAccord.itemID, 0, false, 1,
            "Unlock End access.", SkillRewardActions.addEndAccessProgress(),
            RITUAL, true);

    public static final SkillNode BRING_NETHER_INVOCATION_SEAL = bring(
            "nether_invocation_seal",
            "Nether Invocation",
            NMItems.invocationSeal,
            3, -2,
            "Bring the seal assembled from all four Tier 2 commissions.",
            NMItems.invocationSeal.itemID, 0, false, 1,
            "+1 to Wither Summoning unlock. -4% pollution produced globally.", combine(SkillRewardActions.addWitherSummonProgress(), SkillRewardActions.addGlobalPollutionReduction(0.04F)),
            RITUAL, true);

    public static final SkillNode BRING_GHAST_TEAR_16 = bring(
            "ghast_brew_speed",
            "Tear Catalyst",
            Item.ghastTear,
            3, 3,
            "Bring 16 ghast tears.",
            Item.ghastTear.itemID, 0, false, 16,
            "+20% brewing speed.", SkillRewardActions.addBrewingSpeed(0.20F),
            RITUAL, false);

    public static final SkillNode BRING_GUNPOWDER_64 = bring(
            "powder_keg_recipe",
            "Powder Keg",
            Item.gunpowder,
            1, -1,
            "Bring 64 gunpowder.",
            Item.gunpowder.itemID, 0, false, 64,
            "Unlocks Additional Recipes. +1% brewing speed.", SkillRewardActions.addBrewingSpeed(0.01F),
            RITUAL, false);

    public static final SkillNode BRING_RUNED_WITHER_SKELETON_SKULL = bring(
            "wither_skull_progress",
            "Runed Skull Invocation",
            new ItemStack(Item.skull, 1, 1),
            -1, 4,
            "Bring 1 wither skeleton (runed) skull.",
            Item.skull.itemID, 1, true, 1,
            "+10% global mob drops and +1 to Wither Summoning unlock. -4% pollution produced globally.", combine(SkillRewardActions.addGlobalMobLootChance(0.10F), SkillRewardActions.addWitherSummonProgress(), SkillRewardActions.addGlobalPollutionReduction(0.04F)),
            RITUAL, true);

    public static final SkillNode BRING_BLOOD_ORB = bring(
            "diamond_blood_orb",
            "Blood Diamond Theory",
            NMItems.bloodOrb,
            -1, 2,
            "Bring 1 blood orb.",
            NMItems.bloodOrb.itemID, 0, false, 1,
            "+1 to Diamond Extraction unlock.", SkillRewardActions.addDiamondHarvestProgress(),
            RITUAL, false);

    public static final SkillNode BRING_VESSEL_OF_THE_DRAGON_2 = deferred(bring(
            "wither_vessels",
            "Twin Vessel Invocation",
            BTWBlocks.dragonVessel,
            1, -2,
            "Bring 2 Vessels of the Dragon.",
            BTWBlocks.dragonVessel.blockID, 0, false, 2,
            "+1 to Wither Summoning unlock and +10% global XP gained.", combine(SkillRewardActions.addWitherSummonProgress(), SkillRewardActions.addGlobalXpGain(0.10F)),
            RITUAL, true),
            () -> NMSkillNodes.BRING_VESSEL_OF_THE_DRAGON);

    public static final SkillNode BRING_SOUL_SAND_512 = bring(
            "soul_sand_xp",
            "Soul Accounting",
            Block.slowSand,
            0, 3,
            "Bring 512 soul sand.",
            Block.slowSand.blockID, 0, false, 512,
            "+1% experience gained.", SkillRewardActions.addXpGain(0.01F),
            RITUAL, false);

    public static final SkillNode BRING_REFINED_DIAMOND_INGOT_AFTER_WITHER = deferred(bring(
            "soulforge_engineering",
            "Soulforge Engineering",
            NMItems.refinedDiamondIngot,
            -1, 3,
            "Bring 1 refined diamond ingot after defeating the Wither.",
            NMItems.refinedDiamondIngot.itemID, 0, false, 1,
            "Unlocks Additional Recipes. 1% lower enchanting cost. +10% carcass harvesting speed.", combine(SkillRewardActions.addEnchantCostReduction(0.01F), SkillRewardActions.addCarcassHarvestSpeed(0.10F)),
            RITUAL, false),
            () -> NMSkillNodes.BRING_DEADZONE_SHARD_64,
            () -> NMSkillNodes.KILL_WITHER);

    public static final SkillNode BRING_GUNPOWDER_256 = deferred(bring(
            "explosives_engineering",
            "Explosives Engineering",
            Item.gunpowder,
            1, 4,
            "Bring 256 gunpowder.",
            Item.gunpowder.itemID, 0, false, 256,
            "Unlocks Additional Recipes. +1% brewing speed.", SkillRewardActions.addBrewingSpeed(0.01F),
            RITUAL, false),
            () -> NMSkillNodes.BRING_GUNPOWDER_64,
            () -> NMSkillNodes.BRING_POLISHED_CRYSTAL_SHARD_4);

    public static final SkillNode BRING_BLOOD_ORB_128_II = deferred(bring(
            "blood_storage",
            "Blood Storage",
            NMBlocks.bloodChest,
            -1, -2,
            "Bring 128 blood orbs.",
            NMItems.bloodOrb.itemID, 0, false, 128,
            "Unlocks Additional Recipes. 1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F),
            RITUAL, false),
            () -> NMSkillNodes.BRING_BLOOD_INGOT_16,
            () -> NMSkillNodes.BRING_BLOOD_ORB_128_I,
            () -> NMSkillNodes.BRING_ITEM_FRAME_27);

    public static final SkillNode BRING_SILK_16 = bring(
            "silk_16_stakes",
            "Stake Binding",
            Item.silk,
            3, 2,
            "Bring 16 string.",
            Item.silk.itemID, 0, false, 16,
            "Unlocks Additional Recipes. 1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F),
            RITUAL, false);

    public static final SkillNode BRING_UNFIRED_NETHER_BRICK_16 = bring(
            "unfired_nether_bricks_16",
            "Infernal Kiln Load",
            BTWItems.unfiredNetherBrick,
            4, -1,
            "Bring 16 unfired nether bricks.",
            BTWItems.unfiredNetherBrick.itemID, 0, false, 16,
            "+5% kiln processing speed.", SkillRewardActions.addKilnSpeed(0.05F),
            RITUAL, false);

    public static final SkillNode BRING_NETHER_BRICK_32 = deferred(bring(
            "nether_bricks_32",
            "Infernal Architecture",
            BTWItems.netherBrick,
            5, -1,
            "Bring 32 nether bricks.",
            BTWItems.netherBrick.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +5% kiln processing speed.", SkillRewardActions.addKilnSpeed(0.05F),
            RITUAL, false),
            () -> NMSkillNodes.BRING_UNFIRED_NETHER_BRICK_16);

    public static final SkillNode BRING_SOUL_SAND_PILE_32 = bring(
            "soul_sand_piles_32",
            "Soul Sand Packing",
            BTWItems.soulSandPile,
            2, 3,
            "Bring 32 soul sand piles.",
            BTWItems.soulSandPile.itemID, 0, false, 32,
            "+5% kiln processing speed.", SkillRewardActions.addKilnSpeed(0.05F),
            RITUAL, false);

    public static final SkillNode BRING_CREEPER_OYSTER_16 = bring(
            "creeper_oysters_16",
            "Volatile Alloying",
            BTWItems.creeperOysters,
            5, 1,
            "Bring 16 creeper oysters.",
            BTWItems.creeperOysters.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% brewing speed.", SkillRewardActions.addBrewingSpeed(0.02F),
            RITUAL, false);

    public static final SkillNode BRING_SOUL_URN_16 = bring(
            "soul_urns_16",
            "Soul Mechanisms",
            BTWItems.soulUrn,
            1, 3,
            "Bring 16 soul urns.",
            BTWItems.soulUrn.itemID, 0, false, 16,
            "Unlocks Additional Recipes. 1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F),
            RITUAL, false);

    public static final SkillNode BRING_ENDER_PEARL_16 = bring(
            "ender_pearls_16",
            "Ender Optics",
            Item.enderPearl,
            5, 2,
            "Bring 16 ender pearls.",
            Item.enderPearl.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% brewing speed.", SkillRewardActions.addBrewingSpeed(0.01F),
            RITUAL, false);

    public static final SkillNode BRING_NITRE_16 = bring(
            "nitre_16",
            "Nitre Proportioning",
            BTWItems.nitre,
            0, 2,
            "Bring 16 nitre.",
            BTWItems.nitre.itemID, 0, false, 16,
            "+1% brewing speed.", SkillRewardActions.addBrewingSpeed(0.01F),
            RITUAL, false);

    public static final SkillNode BRING_BRIMSTONE_16 = bring(
            "brimstone_16",
            "Brimstone Proportioning",
            BTWItems.brimstone,
            0, 1,
            "Bring 16 brimstone.",
            BTWItems.brimstone.itemID, 0, false, 16,
            "+1% brewing speed.", SkillRewardActions.addBrewingSpeed(0.01F),
            RITUAL, false);

    public static final SkillNode BRING_COAL_DUST_32 = deferred(bring(
            "coal_dust_32",
            "Carbon Proportioning",
            BTWItems.coalDust,
            2, 1,
            "Bring 32 coal dust.",
            BTWItems.coalDust.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +1 coal dust per coal ore mined with a stone-or-better pickaxe.", SkillRewardActions.addCoalDustDrops(1),
            RITUAL, false),
            () -> NMSkillNodes.BRING_SHARP_STONE_4);

    public static final SkillNode BRING_GUNPOWDER_16 = bring(
            "gunpowder_16",
            "Fuse Chemistry",
            Item.gunpowder,
            0, 0,
            "Bring 16 gunpowder.",
            Item.gunpowder.itemID, 0, false, 16,
            "+1% brewing speed.", SkillRewardActions.addBrewingSpeed(0.01F),
            RITUAL, false);

    public static final SkillNode BRING_FUSE_16 = deferred(bring(
            "fuse_16",
            "Ordnance Fusing",
            BTWItems.fuse,
            0, -1,
            "Bring 16 fuse.",
            BTWItems.fuse.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% brewing speed.", SkillRewardActions.addBrewingSpeed(0.01F),
            RITUAL, false),
            () -> NMSkillNodes.BRING_GUNPOWDER_16);

    public static final SkillNode BRING_BLASTING_OIL_16 = bring(
            "blasting_oil_16",
            "Blasting Oil Reserve",
            BTWItems.blastingOil,
            5, 0,
            "Bring 16 blasting oil.",
            BTWItems.blastingOil.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% brewing speed.", SkillRewardActions.addBrewingSpeed(0.01F),
            RITUAL, false);

    public static final SkillNode BRING_HELLFIRE_DUST_32 = bring(
            "hellfire_dust_32",
            "Hellfire Chemistry",
            BTWItems.hellfireDust,
            2, -1,
            "Bring 32 hellfire dust.",
            BTWItems.hellfireDust.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +1% brewing speed. +20% millstone processing speed.", combine(SkillRewardActions.addBrewingSpeed(0.01F), SkillRewardActions.addMillstoneSpeed(0.20F)),
            RITUAL, false);

    public static final SkillNode BRING_GROUND_NETHERRACK_32 = bring(
            "ground_netherrack_32",
            "Netherrack Reagent",
            BTWItems.groundNetherrack,
            3, -1,
            "Bring 32 ground netherrack.",
            BTWItems.groundNetherrack.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +1% brewing speed. +20% millstone processing speed.", combine(SkillRewardActions.addBrewingSpeed(0.01F), SkillRewardActions.addMillstoneSpeed(0.20F)),
            RITUAL, false);

    public static final SkillNode BRING_CANDLE_16 = bring(
            "candles_16",
            "Infernal Illumination",
            BTWItems.candle,
            4, 1,
            "Bring 16 candles.",
            BTWItems.candle.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% brewing speed.", SkillRewardActions.addBrewingSpeed(0.02F),
            RITUAL, false);

    // Knowledge

    public static final SkillNode BRING_BOOK = bring(
            "experience_primer",
            "Experience Primer",
            Item.book,
            4, 2,
            "Bring 1 book.",
            Item.book.itemID, 0, false, 1,
            "+10% Experience gained.", SkillRewardActions.addXpGain(0.1f),
            KNOWLEDGE, false);

    public static final SkillNode BRING_BOOK_16 = deferred(bring(
            "wood_gravity_books",
            "Structural Library",
            Item.book,
            2, 3,
            "Bring 16 books.",
            Item.book.itemID, 0, false, 16,
            "+1 to Wood Gravity unlock. -2% pollution produced globally.", combine(SkillRewardActions.addWoodGravityProgress(), SkillRewardActions.addGlobalPollutionReduction(0.02F)),
            KNOWLEDGE, true),
            () -> NMSkillNodes.BRING_BOOK);

    public static final SkillNode BRING_BOOK_32 = deferred(bring(
            "enchant_books_32",
            "Enchanting Margins",
            Item.book,
            0, 1,
            "Bring 32 books.",
            Item.book.itemID, 0, false, 32,
            "2% enchantment-cost reduction. Permanently unlock the second inventory row.", combine(SkillRewardActions.addEnchantCostReduction(0.02F), SkillRewardActions.unlockSecondInventoryRow()),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_BOOK_16);

    public static final SkillNode BRING_BOOK_128 = deferred(bring(
            "hotbar_books",
            "Indexed Hotbar",
            Item.book,
            2, 4,
            "Bring 128 books.",
            Item.book.itemID, 0, false, 128,
            "+1 hotbar slot.", SkillRewardActions.addHotbarSlots(1),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_BOOK_32);

    public static final SkillNode BRING_REDSTONE_16 = bring(
            "cistern_use",
            "Redstone Hydraulics",
            Item.redstone,
            3, -1,
            "Bring 16 redstone.",
            Item.redstone.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.02F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_PRECISION_CRYSTAL_GEAR = bring(
            "diamond_precision_gear",
            "Precision Diamond Theory",
            NMItems.crystalPrecisionGear,
            6, -2,
            "Bring 1 precision crystal gear.",
            NMItems.crystalPrecisionGear.itemID, 0, false, 1,
            "+1 to Diamond Extraction unlock.", SkillRewardActions.addDiamondHarvestProgress(),
            KNOWLEDGE, false);

    public static final SkillNode REACH_XP_LEVEL_30 = deferred(counter(
            "third_inventory_row",
            "Expanded Studies",
            BTWBlocks.chest,
            0, 2,
            "Reach 30 XP levels.",
            (p, w) -> p.experienceLevel >= 30,
            "Permanently unlock the third inventory row. Reduce item loss on death to 50%.", combine(SkillRewardActions.unlockThirdInventoryRow(), SkillRewardActions.setDeathItemLossChance(0.50F)),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_BOOK);

    public static final SkillNode TRADE_100 = counter(
            "trade_100",
            "Market Observer",
            Item.emerald,
            4, 5,
            "Trade 100 times.",
            (p, w) -> SkillHandler.getPlayerData(p).tradesCompleted >= 100,
            "Villager profession-change chance falls to 30%. +1 permanent hotbar slot as an alternative to XP.", combine(SkillRewardActions.setVillagerProfessionChangeChance(0.30F), SkillRewardActions.addPermanentXpHotbarSlots(1)),
            KNOWLEDGE, false);

    public static final SkillNode TRADE_250 = deferred(counter(
            "trade_250",
            "Market Analyst",
            Item.emerald,
            3, 5,
            "Trade 250 times.",
            (p, w) -> SkillHandler.getPlayerData(p).tradesCompleted >= 250,
            "Villager profession-change chance falls to 10%.", SkillRewardActions.setVillagerProfessionChangeChance(0.10F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.TRADE_100);

    public static final SkillNode BRING_ANCIENT_MANUSCRIPT = bring(
            "enchantment_table_use",
            "Ancient Enchanting",
            Item.enchantedBook,
            5, 1,
            "Bring 1 ancient manuscript.",
            Item.enchantedBook.itemID, 0, false, 1,
            "The enchantment table can be used.", SkillRewardActions.unlockEnchantmentTableUse(),
            KNOWLEDGE, false);

    public static final SkillNode BRING_BOTTLE_OF_ENCHANTING_64 = bring(
            "wither_xp_bottles",
            "Bottle Invocation",
            Item.expBottle,
            5, 3,
            "Bring 64 bottles of enchanting.",
            Item.expBottle.itemID, 0, false, 64,
            "+1 to Wither Summoning unlock.", SkillRewardActions.addWitherSummonProgress(),
            KNOWLEDGE, true);

    public static final SkillNode REACH_XP_LEVEL_50 = deferred(counter(
            "wither_xp_levels",
            "Experience Invocation",
            Item.expBottle,
            4, 4,
            "Reach 50 XP levels.",
            (p, w) -> p.experienceLevel >= 50,
            "+1 to Wither Summoning unlock.", SkillRewardActions.addWitherSummonProgress(),
            KNOWLEDGE, true),
            () -> NMSkillNodes.REMOVE_WEED_500);

    public static final SkillNode BRING_ANCIENT_MANUSCRIPT_10 = deferred(bring(
            "enchant_manuscripts_10",
            "Manuscript Corpus",
            Item.enchantedBook,
            5, 4,
            "Bring 10 ancient manuscripts.",
            Item.enchantedBook.itemID, 0, false, 10,
            "10% enchantment-cost reduction. +1 permanent hotbar slot as an alternative to XP.", combine(SkillRewardActions.addEnchantCostReduction(0.10F), SkillRewardActions.addPermanentXpHotbarSlots(1)),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_ANCIENT_MANUSCRIPT);

    public static final SkillNode TRADE_500 = deferred(counter(
            "trade_500",
            "Market Certainty",
            Item.emerald,
            -2, -4,
            "Trade 500 times.",
            (p, w) -> SkillHandler.getPlayerData(p).tradesCompleted >= 500,
            "Villagers never change profession on level-up.", SkillRewardActions.setVillagerProfessionChangeChance(0.0F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.TRADE_250);

    public static final SkillNode CRAFT_BOOKSHELF_64 = counter(
            "bookshelf_xp",
            "Shelf Scholar",
            Block.bookShelf,
            -2, 4,
            "Craft 64 bookshelves.",
            (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).bookshelvesCrafted) >= 64,
            "+10% experience gained.", SkillRewardActions.addXpGain(0.10F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_LAPIS_LAZULI_64 = bring(
            "lapis_64",
            "Lapis Notes",
            new ItemStack(Item.dyePowder, 1, 4),
            -2, -3,
            "Bring 64 lapis lazuli.",
            Item.dyePowder.itemID, 4, true, 64,
            "2% enchantment-cost reduction.", SkillRewardActions.addEnchantCostReduction(0.02F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_LAPIS_LAZULI_512 = deferred(bring(
            "lapis_512",
            "Lapis Thesis",
            new ItemStack(Item.dyePowder, 1, 4),
            -1, -3,
            "Bring 512 lapis lazuli.",
            Item.dyePowder.itemID, 4, true, 512,
            "3% enchantment-cost reduction.", SkillRewardActions.addEnchantCostReduction(0.03F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_LAPIS_LAZULI_64);

    public static final SkillNode BRING_REDSTONE_256 = deferred(bring(
            "nickel_machine_recipe",
            "Redstone Machining",
            Item.redstone,
            5, 2,
            "Bring 256 redstone.",
            Item.redstone.itemID, 0, false, 256,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_REDSTONE_16);

    public static final SkillNode BRING_ENCHANTED_GOLDEN_APPLE = bring(
            "enchanted_apple_xp",
            "Enchanted Nutrition",
            new ItemStack(Item.appleGold, 1, 1),
            -1, 2,
            "Bring 1 enchanted golden apple.",
            Item.appleGold.itemID, 1, true, 1,
            "+10% experience gained.", SkillRewardActions.addXpGain(0.10F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_GOLDEN_APPLE_4 = bring(
            "villager_curing",
            "Golden Cure",
            new ItemStack(Item.appleGold, 1, 0),
            -1, 3,
            "Bring 4 regular golden apples.",
            Item.appleGold.itemID, 0, true, 4,
            "Villagers can be cured.", SkillRewardActions.unlockVillagerCuring(),
            KNOWLEDGE, false);

    public static final SkillNode BRING_GLASS_64 = bring(
            "crystal_lens_recipe",
            "Glass Optics",
            Block.glass,
            4, -2,
            "Bring 64 glass.",
            Block.glass.blockID, 0, false, 64,
            "Unlocks Additional Recipes. +2% cistern processing speed. +1 to Nether Access unlock", combine(SkillRewardActions.addCisternSpeed(0.02F), SkillRewardActions.addNetherAccessProgress()),
            KNOWLEDGE, true);

    public static final SkillNode BREAK_GLASS_ANVIL_10 = counter(
            "break_glass_anvil_10", "Stress Test", NMBlocks.glassAnvil, 3, -4,
            "Shatter 10 Glass Anvils by right-clicking them with a hammer recipe input.",
            (p, w) -> SkillHandler.getPlayerData(p).glassAnvilsBroken >= 10,
            "1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F),
            KNOWLEDGE, false, BRING_GLASS_64);

    public static final SkillNode BREAK_GLASS_ANVIL_100 = counter(
            "break_glass_anvil_100", "Shattered Expectations", NMBlocks.glassAnvil, 4, -4,
            "Shatter 100 Glass Anvils by right-clicking them with a hammer recipe input.",
            (p, w) -> SkillHandler.getPlayerData(p).glassAnvilsBroken >= 100,
            "+1 to Wither Summoning unlock.", SkillRewardActions.addWitherSummonProgress(),
            KNOWLEDGE, true, BREAK_GLASS_ANVIL_10);

    public static final SkillNode BRING_PRECISION_CRYSTAL_GEAR_4 = deferred(bring(
            "calibrated_cistern",
            "Calibrated Hydraulics",
            NMItems.crystalPrecisionGear,
            6, 0,
            "Bring 4 precision crystal gears.",
            NMItems.crystalPrecisionGear.itemID, 0, false, 4,
            "Unlocks Additional Recipes. +2% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.02F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_GLASS_64,
            () -> NMSkillNodes.BRING_REDSTONE_256);

    public static final SkillNode BRING_ITEM_FRAME_27 = bring(
            "chest_recipe",
            "Framed Storage",
            Item.itemFrame,
            1, -1,
            "Bring 27 item frames.",
            Item.itemFrame.itemID, 0, false, 27,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_WRITTEN_BOOK_3 = bring(
            "bookshelf_recipe",
            "Authored Shelving",
            Item.writtenBook,
            4, 3,
            "Bring 3 written books.",
            Item.writtenBook.itemID, 0, false, 3,
            "Unlocks Additional Recipes. +10% XP gain. +1 permanent hotbar slot as an alternative to XP.", combine(SkillRewardActions.addXpGain(0.10F), SkillRewardActions.addPermanentXpHotbarSlots(1)),
            KNOWLEDGE, false);

    public static final SkillNode BRING_PAPER_64 = bring(
            "book_quill_recipe",
            "Paperwork",
            Item.paper,
            3, 2,
            "Bring 64 paper.",
            Item.paper.itemID, 0, false, 64,
            "Unlocks Additional Recipes. +10% XP gain.", SkillRewardActions.addXpGain(0.10F),
            KNOWLEDGE, false);

    public static final SkillNode VISIT_UNIQUE_BIOME_4 = counter(
            "biome_field_notes",
            "Biome Field Notes",
            Item.map,
            2, 1,
            "Visit 4 unique biomes.",
            (p, w) -> SkillHandler.getPlayerData(p).getVisitedBiomeCount() >= 4,
            "Unlocks Additional Recipes. +10% XP gain.", SkillRewardActions.addXpGain(0.10F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_BURNING_CRUDE_TORCH = bring(
            "burning_torch_bow_drill",
            "Carried Flame",
            BTWBlocks.finiteBurningTorch,
            1, 3,
            "Bring 1 burning crude torch.",
            BTWBlocks.finiteBurningTorch.blockID, 0, false, 1,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F),
            KNOWLEDGE, false,
            BRING_FLINT_CHIP,
            BRING_GRAVEL_PILE_32,
            BRING_DRILL_1,
            BRING_COAL_DUST_64);

    public static final SkillNode BRING_PRECISION_CRYSTAL_GEAR_2 = deferred(bring(
            "precision_mechanics",
            "Precision Mechanics",
            NMItems.crystalPrecisionGear,
            6, -1,
            "Bring 2 precision crystal gears.",
            NMItems.crystalPrecisionGear.itemID, 0, false, 2,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_PRECISION_CRYSTAL_GEAR,
            () -> NMSkillNodes.BRING_REDSTONE_256,
            () -> NMSkillNodes.BRING_GLASS_64);

    public static final SkillNode BRING_WOODEN_GEAR_12 = deferred(bring(
            "mechanical_apprenticeship",
            "Mechanical Apprenticeship",
            BTWItems.gear,
            -1, 1,
            "Bring 12 wooden gears.",
            BTWItems.gear.itemID, 0, false, 12,
            "Unlocks Additional Recipes. +2% machine processing speed. +20% millstone processing speed.", combine(SkillRewardActions.addMachineSpeed(0.02F), SkillRewardActions.addMillstoneSpeed(0.20F)),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_FLINT_4);

    public static final SkillNode BRING_WINDMILL_BLADE_8 = deferred(bring(
            "wind_engineering",
            "Wind Engineering",
            BTWItems.windMillBlade,
            -1, -2,
            "Bring 8 windmill blades.",
            BTWItems.windMillBlade.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +2% machine processing speed. +16% millstone processing speed.", combine(SkillRewardActions.addMachineSpeed(0.02F), SkillRewardActions.addMillstoneSpeed(0.16F)),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_WOODEN_GEAR_12);

    public static final SkillNode BRING_GOLD_ORE_PILE_32 = deferred(bring(
            "gold_assaying",
            "Gold Assaying",
            BTWItems.goldOrePile,
            5, 0,
            "Bring 32 gold ore piles.",
            BTWItems.goldOrePile.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +10% XP gain.", SkillRewardActions.addXpGain(0.10F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_IRON_INGOT,
            () -> NMSkillNodes.BRING_REDSTONE_16);

    public static final SkillNode BRING_REFINED_REDSTONE_16 = deferred(bring(
            "signal_engineering",
            "Signal Engineering",
            NMItems.refinedRedstone,
            6, 1,
            "Bring 16 refined redstone.",
            NMItems.refinedRedstone.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_GOLD_ORE_PILE_32,
            () -> NMSkillNodes.BRING_PRECISION_CRYSTAL_GEAR_4,
            () -> NMSkillNodes.BRING_GLASS_64);

    public static final SkillNode BRING_ANCIENT_MANUSCRIPT_16 = deferred(bring(
            "infernal_scholarship",
            "Infernal Scholarship",
            BTWBlocks.infernalEnchanter,
            -3, 1,
            "Bring 16 ancient manuscripts.",
            Item.enchantedBook.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +10% XP gain.", SkillRewardActions.addXpGain(0.10F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_ANCIENT_MANUSCRIPT_10,
            () -> NMSkillNodes.BRING_SOULFORGED_STEEL_INGOT_8,
            () -> NMSkillNodes.BRING_DEADZONE_SHARD_64);

    public static final SkillNode BRING_STICK_4 = bring(
            "stick_primitives",
            "Primitive Stockpile",
            Item.stick,
            3, 1,
            "Bring 4 sticks.",
            Item.stick.itemID, 0, false, 4,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_SHARP_STONE_4 = deferred(bring(
            "sharp_stones_4",
            "Friction Fire Kit",
            BTWItems.sharpStone,
            2, 2,
            "Bring 4 sharp stones.",
            BTWItems.sharpStone.itemID, 0, false, 4,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_LOOSE_STONE_2);

    public static final SkillNode BRING_GLUE_16 = bring(
            "glue_16",
            "Adhesive Joinery",
            BTWItems.glue,
            1, -3,
            "Bring 16 glue.",
            BTWItems.glue.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_ROPE_8 = deferred(bring(
            "rope_8",
            "Heavy Cordage",
            BTWItems.rope,
            9, 5,
            "Bring 8 rope.",
            BTWItems.rope.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +1% rare-fish chance.", SkillRewardActions.addRareFishChance(0.01F),
            HUSBANDRY, false),
            () -> NMSkillNodes.BRING_HEMP_FIBER_32);

    public static final SkillNode BRING_FABRIC_16 = deferred(bring(
            "fabric_16",
            "Structural Fabric",
            BTWItems.fabric,
            9, 6,
            "Bring 16 fabric.",
            BTWItems.fabric.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% hemp-seed chance. +1 to Nether Access unlock", combine(SkillRewardActions.addHempSeedChance(0.02F), SkillRewardActions.addNetherAccessProgress()),
            HUSBANDRY, true),
            () -> NMSkillNodes.BRING_HEMP_32);

    public static final SkillNode BRING_BELT_8 = deferred(bring(
            "belts_8",
            "Transmission Belting",
            BTWItems.belt,
            1, -2,
            "Bring 8 belts.",
            BTWItems.belt.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_LEATHER_STRAP_16);

    public static final SkillNode BRING_WOODEN_BLADE_16 = deferred(bring(
            "wooden_blades_16",
            "Waterwheel Vanes",
            BTWItems.woodenBlade,
            2, -3,
            "Bring 16 wooden blades.",
            BTWItems.woodenBlade.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_GLUE_16);

    public static final SkillNode BRING_GEAR_64 = bring(
            "gears_64",
            "Automation Stockpile",
            BTWItems.gear,
            2, -2,
            "Bring 64 gears.",
            BTWItems.gear.itemID, 0, false, 64,
            "Unlocks Additional Recipes. +2% machine processing speed. +16% millstone processing speed.", combine(SkillRewardActions.addMachineSpeed(0.02F), SkillRewardActions.addMillstoneSpeed(0.16F)),
            KNOWLEDGE, false);

    public static final SkillNode BRING_SCREW_16 = deferred(bring(
            "screws_16",
            "Pump Fasteners",
            BTWItems.screw,
            3, -2,
            "Bring 16 screws.",
            BTWItems.screw.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_GEAR_64);

    public static final SkillNode BRING_SCREW_PUMP_4 = deferred(bring(
            "screw_pumps_4",
            "Hydraulic Automation",
            BTWBlocks.screwPump,
            7, 2,
            "Bring 4 screw pumps.",
            BTWBlocks.screwPump.blockID, 0, false, 4,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_SCREW_16);

    public static final SkillNode BRING_WINDMILL_4 = deferred(bring(
            "wind_mills_4",
            "Vertical Windworks",
            BTWItems.windMill,
            0, -2,
            "Bring 4 windmills.",
            BTWItems.windMill.itemID, 0, false, 4,
            "Unlocks Additional Recipes. +2% machine processing speed. +20% millstone processing speed. +1 to Nether Access unlock", combine(combine(SkillRewardActions.addMachineSpeed(0.02F), SkillRewardActions.addMillstoneSpeed(0.20F)), SkillRewardActions.addNetherAccessProgress()),
            KNOWLEDGE, true),
            () -> NMSkillNodes.BRING_WINDMILL_BLADE_8);

    public static final SkillNode BRING_IRON_NUGGET_32 = bring(
            "iron_nuggets_32",
            "Fine Ironwork",
            BTWItems.ironNugget,
            0, 0,
            "Bring 32 iron nuggets.",
            BTWItems.ironNugget.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_GOLD_NUGGET_32 = bring(
            "gold_nuggets_32",
            "Fine Goldwork",
            Item.goldNugget,
            2, -1,
            "Bring 32 gold nuggets.",
            Item.goldNugget.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_GOLD_INGOT_16 = bring(
            "gold_ingots_16",
            "Gold Engineering",
            Item.ingotGold,
            4, -1,
            "Bring 16 gold ingots.",
            Item.ingotGold.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_DIAMOND_8 = bring(
            "diamonds_8_precision",
            "Diamond Optics",
            Item.diamond,
            -3, 2,
            "Bring 8 diamonds.",
            Item.diamond.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +10% XP gain.", SkillRewardActions.addXpGain(0.10F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_STEEL_PRESSURE_PLATE_8 = bring(
            "steel_pressure_plates_8",
            "Steel Detection",
            BTWBlocks.steelPressurePlate,
            -3, -4,
            "Bring 8 steel pressure plates.",
            BTWBlocks.steelPressurePlate.blockID, 0, false, 8,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_REDSTONE_LATCH_16 = bring(
            "redstone_latches_16",
            "Latched Logic",
            BTWItems.redstoneLatch,
            6, 6,
            "Bring 16 redstone latches.",
            BTWItems.redstoneLatch.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_REDSTONE_EYE_16 = deferred(bring(
            "redstone_eyes_16",
            "Visual Logic",
            BTWItems.redstoneEye,
            1, 6,
            "Bring 16 redstone eyes.",
            BTWItems.redstoneEye.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_REDSTONE_LATCH_16);

    public static final SkillNode BRING_COMPARATOR_8 = deferred(bring(
            "comparators_8",
            "Comparative Detection",
            Item.comparator,
            0, 6,
            "Bring 8 comparators.",
            Item.comparator.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_REDSTONE_EYE_16);

    public static final SkillNode BRING_OCULAR_OF_ENDER_8 = deferred(bring(
            "oculars_8",
            "Binocular Ender Optics",
            BTWItems.ocularOfEnder,
            7, 0,
            "Bring 8 oculars of ender.",
            BTWItems.ocularOfEnder.itemID, 0, false, 8,
            "Unlocks Additional Recipes. 1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_ENDER_PEARL_16);

    public static final SkillNode BRING_POCKET_SUNDIAL_8 = bring(
            "sundials_8",
            "Timed Logic",
            Item.pocketSundial,
            5, 5,
            "Bring 8 pocket sundials.",
            Item.pocketSundial.itemID, 0, false, 8,
            "Unlocks Additional Recipes. 1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_COMPASS_8 = bring(
            "compasses_8",
            "Cartographic Orientation",
            Item.compass,
            6, 5,
            "Bring 8 compasses.",
            Item.compass.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +5% movement speed.", SkillRewardActions.addMovementSpeed(0.05F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_RAIL_32 = bring(
            "rails_32",
            "Rail Logistics",
            Block.rail,
            6, 3,
            "Bring 32 rails.",
            Block.rail.blockID, 0, false, 32,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_MINECART_8 = deferred(bring(
            "minecarts_8",
            "Crated Transit",
            Item.minecartEmpty,
            6, 4,
            "Bring 8 minecarts.",
            Item.minecartEmpty.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_RAIL_32);

    public static final SkillNode BRING_WOODEN_SIDING_32 = bring(
            "wood_sidings_32",
            "Sawn Household Joinery",
            Item.itemsList[BTWItems.woodSidingStubID],
            -1, 5,
            "Bring 32 wooden sidings.",
            BTWItems.woodSidingStubID, 0, false, 32,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_SOAP_16 = bring(
            "soap_16",
            "Industrial Cleaning",
            BTWItems.soap,
            1, 5,
            "Bring 16 soap.",
            BTWItems.soap.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.02F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_LIBRARIAN_ENDER_TREATISE = bring(
            "librarian_ender_treatise",
            "Forbidden Ender Treatise",
            NMItems.librarianEnderTreatise,
            -3, 0,
            "Bring the Librarian's Ender Treatise.",
            NMItems.librarianEnderTreatise.itemID, 0, false, 1,
            "Unlocks Additional Recipes. 1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F),
            KNOWLEDGE, false);

    public static final SkillNode BRING_MUSIC_RECORD_16 = recordBring(
            "music_records_16",
            "Discographic Metallurgy",
            Item.record13,
            -3, -3,
            "Bring 16 music records.",
            "Unlocks Additional Recipes. +10% XP gain.", SkillRewardActions.addXpGain(0.10F),
            KNOWLEDGE, false);

    public static final SkillNode CRAFT_UNIQUE_RECIPE_OUTPUT_64 = counter(
            "unique_recipes_64",
            "Improvised Curriculum",
            Block.workbench,
            0, 3,
            "Craft 64 unique recipe outputs.",
            (p, w) -> SkillHandler.getPlayerData(p).getUniqueCraftedOutputCount() >= 64,
            "Unlocks Additional Recipes. +10% XP gain.", SkillRewardActions.addXpGain(0.10F),
            KNOWLEDGE, false);

    public static final SkillNode CRAFT_UNIQUE_RECIPE_OUTPUT_256 = counter(
            "unique_recipes_256",
            "EMI Fixed Your Game",
            Block.workbench,
            7, 3,
            "Craft 256 unique recipe outputs.",
            (p, w) -> SkillHandler.getPlayerData(p).getUniqueCraftedOutputCount() >= 256,
            "Unlocks Additional Recipes. +10% XP gain.", SkillRewardActions.addXpGain(0.10F),
            KNOWLEDGE, false,
            CRAFT_UNIQUE_RECIPE_OUTPUT_64);


    public static final SkillNode COMPLETE_TURNTABLE_ROTATION_128 = deferred(counter(
            "turntable_rotations_128",
            "Production Potter",
            BTWBlocks.turntable,
            7, 1,
            "Complete 128 turntable rotations.",
            (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).turntableRotations) >= 128,
            "+10% XP gain.", SkillRewardActions.addXpGain(0.10F),
            KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_CLAY_BALL_32);

    public static final SkillNode COMPLETE_IRON_AGE_ACHIEVEMENTS = counter(
            "automation_achievements",
            "Iron Age Completionist",
            BTWBlocks.blockDispenser,
            -3, -2,
            "Complete every achievement in the Iron Age category.",
            (p, w) -> BTWAchievements.TAB_IRON_AGE.achievementList.stream()
                    .allMatch(achievement -> AchievementHandler.hasUnlocked(p, achievement)),
            "Unlocks Additional Recipes. +10% XP gain.", SkillRewardActions.addXpGain(0.10F),
            KNOWLEDGE, false);

    // Combat

    // Optional mob-farm milestones: Nether Tier 2 entry, Nether Tier 3 capstones.
    // Packed drops use the existing nine-to-one blocks; rare drops stay modest.
    // These optional chains grant personal stats only and must not gate core recipes.

    public static final SkillNode BRING_ROTTEN_FLESH_BLOCK_128 = deferred(bring(
            "farm_rotten_flesh_block_128", "Rotworks", BTWBlocks.rottenFleshBlock, -2, -1,
            "Bring 128 rotten-flesh blocks (1,152 rotten flesh).", BTWBlocks.rottenFleshBlock.blockID, 0, false, 128,
            "+5% melee damage.", SkillRewardActions.addMeleeDamage(0.05F), COMBAT, false),
            () -> NMSkillNodes.BRING_ROTTEN_FLESH_BLOCK_64, () -> NMSkillNodes.BRING_NETHERRACK_TIER_TWO_64);

    public static final SkillNode BRING_ROTTEN_FLESH_BLOCK_256 = deferred(bring(
            "farm_rotten_flesh_block_256", "Rotworks Mastery", BTWBlocks.rottenFleshBlock, -2, -2,
            "Bring 256 rotten-flesh blocks (2,304 rotten flesh).", BTWBlocks.rottenFleshBlock.blockID, 0, false, 256,
            "+8% melee damage.", SkillRewardActions.addMeleeDamage(0.08F), COMBAT, false),
            () -> NMSkillNodes.BRING_ROTTEN_FLESH_BLOCK_128, () -> NMSkillNodes.BRING_NETHERRACK_TIER_THREE_64);

    public static final SkillNode BRING_BONE_BLOCK_64 = deferred(bring(
            "farm_bone_block_64", "Ossuary", new ItemStack(BTWBlocks.aestheticOpaque, 1, 15), -2, -3,
            "Bring 64 bone blocks (576 bones).", BTWBlocks.aestheticOpaque.blockID, 15, true, 64,
            "+5% ranged damage.", SkillRewardActions.addRangedDamage(0.05F), COMBAT, false),
            () -> NMSkillNodes.BRING_BONE_128, () -> NMSkillNodes.BRING_NETHERRACK_TIER_TWO_64);

    public static final SkillNode BRING_BONE_BLOCK_256 = deferred(bring(
            "farm_bone_block_256", "Grand Ossuary", new ItemStack(BTWBlocks.aestheticOpaque, 1, 15), -1, -3,
            "Bring 256 bone blocks (2,304 bones).", BTWBlocks.aestheticOpaque.blockID, 15, true, 256,
            "+8% ranged damage.", SkillRewardActions.addRangedDamage(0.08F), COMBAT, false),
            () -> NMSkillNodes.BRING_BONE_BLOCK_64, () -> NMSkillNodes.BRING_NETHERRACK_TIER_THREE_64);

    public static final SkillNode BRING_CREEPER_OYSTER_BLOCK_64 = deferred(bring(
            "farm_creeper_oyster_block_64", "Oyster Foundry", BTWBlocks.creeperOysterBlock, 1, -3,
            "Bring 64 creeper-oyster blocks (576 oysters).", BTWBlocks.creeperOysterBlock.blockID, 0, false, 64,
            "+5% armor durability-save chance.", SkillRewardActions.addArmorDurabilitySaveChance(0.05F), COMBAT, false),
            () -> NMSkillNodes.BRING_CREEPER_OYSTER_64, () -> NMSkillNodes.BRING_NETHERRACK_TIER_TWO_64);

    public static final SkillNode BRING_CREEPER_OYSTER_BLOCK_256 = deferred(bring(
            "farm_creeper_oyster_block_256", "Oyster Foundry Mastery", BTWBlocks.creeperOysterBlock, 3, -3,
            "Bring 256 creeper-oyster blocks (2,304 oysters).", BTWBlocks.creeperOysterBlock.blockID, 0, false, 256,
            "+8% armor durability-save chance.", SkillRewardActions.addArmorDurabilitySaveChance(0.08F), COMBAT, false),
            () -> NMSkillNodes.BRING_CREEPER_OYSTER_BLOCK_64, () -> NMSkillNodes.BRING_NETHERRACK_TIER_THREE_64);

    public static final SkillNode BRING_SPIDER_SILK_512 = deferred(bring(
            "farm_spider_silk_512", "Silkworks", NMItems.spiderSilk, 4, -3,
            "Bring 512 spider silk.", NMItems.spiderSilk.itemID, 0, false, 512,
            "+2% movement speed.", SkillRewardActions.addMovementSpeed(0.02F), COMBAT, false),
            () -> NMSkillNodes.BRING_SPIDER_SILK_2, () -> NMSkillNodes.BRING_NETHERRACK_TIER_TWO_64);

    public static final SkillNode BRING_SPIDER_SILK_2048 = deferred(bring(
            "farm_spider_silk_2048", "Silkworks Mastery", NMItems.spiderSilk, 6, -3,
            "Bring 2,048 spider silk.", NMItems.spiderSilk.itemID, 0, false, 2048,
            "+3% movement speed.", SkillRewardActions.addMovementSpeed(0.03F), COMBAT, false),
            () -> NMSkillNodes.BRING_SPIDER_SILK_512, () -> NMSkillNodes.BRING_NETHERRACK_TIER_THREE_64);

    public static final SkillNode BRING_STRING_512 = deferred(bring(
            "farm_string_512", "Reinforced Bowstrings", Item.silk, 2, -3,
            "Bring 512 string.", Item.silk.itemID, 0, false, 512,
            "+5% ranged damage.", SkillRewardActions.addRangedDamage(0.05F), COMBAT, false),
            () -> NMSkillNodes.BRING_STRING_32, () -> NMSkillNodes.BRING_NETHERRACK_TIER_TWO_64);

    public static final SkillNode BRING_SPIDER_EYE_128 = deferred(bring(
            "farm_spider_eye_128", "Arachnid Insight", Item.spiderEye, 7, -2,
            "Bring 128 spider eyes.", Item.spiderEye.itemID, 0, false, 128,
            "+10% XP gained.", SkillRewardActions.addXpGain(0.10F), COMBAT, false),
            () -> NMSkillNodes.BRING_SPIDER_EYE_64, () -> NMSkillNodes.BRING_NETHERRACK_TIER_TWO_64);

    public static final SkillNode BRING_VENOM_SAC_64 = deferred(bring(
            "farm_venom_sac_64", "Venom Distillery", Item.fermentedSpiderEye, 7, -1,
            "Bring 64 venom sacs.", Item.fermentedSpiderEye.itemID, 0, false, 64,
            "+15% brewing speed.", SkillRewardActions.addBrewingSpeed(0.15F), COMBAT, false),
            () -> NMSkillNodes.BRING_SPIDER_EYE_128, () -> NMSkillNodes.BRING_NETHERRACK_TIER_TWO_64);

    public static final SkillNode BRING_MYSTERIOUS_GLAND_128 = deferred(bring(
            "farm_mysterious_gland_128", "Deepwater Reserve", BTWItems.mysteriousGland, 7, -3,
            "Bring 128 mysterious squid glands.", BTWItems.mysteriousGland.itemID, 0, false, 128,
            "+15% oxygen-loss reduction.", SkillRewardActions.addOxygenLossReduction(0.15F), COMBAT, false),
            () -> NMSkillNodes.BRING_MYSTERIOUS_GLAND_64, () -> NMSkillNodes.BRING_NETHERRACK_TIER_TWO_64);

    public static final SkillNode BRING_BLAZE_ROD_128 = deferred(bring(
            "farm_blaze_rod_128", "Blaze Battery", Item.blazeRod, 7, 0,
            "Bring 128 blaze rods.", Item.blazeRod.itemID, 0, false, 128,
            "+5% heat-damage reduction.", SkillRewardActions.addHeatDamageReduction(0.05F), COMBAT, false),
            () -> NMSkillNodes.BRING_BLAZE_ROD_16, () -> NMSkillNodes.BRING_NETHERRACK_TIER_TWO_64);

    public static final SkillNode BRING_BLAZE_ROD_512 = deferred(bring(
            "farm_blaze_rod_512", "Infernal Battery", Item.blazeRod, 7, 3,
            "Bring 512 blaze rods.", Item.blazeRod.itemID, 0, false, 512,
            "+10% heat-damage reduction.", SkillRewardActions.addHeatDamageReduction(0.10F), COMBAT, false),
            () -> NMSkillNodes.BRING_BLAZE_ROD_128, () -> NMSkillNodes.BRING_NETHERRACK_TIER_THREE_64);

    public static final SkillNode BRING_GHAST_TEAR_64 = deferred(bring(
            "farm_ghast_tear_64", "Reservoir of Tears", Item.ghastTear, 7, 1,
            "Bring 64 ghast tears.", Item.ghastTear.itemID, 0, false, 64,
            "5% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.05F), COMBAT, false),
            () -> NMSkillNodes.BRING_GHAST_TEAR_16, () -> NMSkillNodes.BRING_NETHERRACK_TIER_TWO_64);

    public static final SkillNode BRING_SLIME_BALL_128 = deferred(bring(
            "farm_slime_ball_128", "Slime Reservoir", Item.slimeBall, 7, 2,
            "Bring 128 slime balls.", Item.slimeBall.itemID, 0, false, 128,
            "+5% machine speed.", SkillRewardActions.addMachineSpeed(0.05F), COMBAT, false),
            () -> NMSkillNodes.KILL_SLIME_64, () -> NMSkillNodes.BRING_NETHERRACK_TIER_TWO_64);

    public static final SkillNode BRING_SLIME_BALL_512 = deferred(bring(
            "farm_slime_ball_512", "Slimeworks Mastery", Item.slimeBall, 7, 4,
            "Bring 512 slime balls.", Item.slimeBall.itemID, 0, false, 512,
            "+10% machine speed.", SkillRewardActions.addMachineSpeed(0.10F), COMBAT, false),
            () -> NMSkillNodes.BRING_SLIME_BALL_128, () -> NMSkillNodes.BRING_NETHERRACK_TIER_THREE_64);

    public static final SkillNode BRING_GUNPOWDER_512 = deferred(bring(
            "farm_gunpowder_512", "Powder Reserve", Item.gunpowder, 7, 5,
            "Bring 512 gunpowder.", Item.gunpowder.itemID, 0, false, 512,
            "+5% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.05F), COMBAT, false),
            () -> NMSkillNodes.BRING_GUNPOWDER_64, () -> NMSkillNodes.BRING_NETHERRACK_TIER_TWO_64);

    public static final SkillNode BRING_WITCH_WART_128 = deferred(bring(
            "farm_witch_wart_128", "Witchfarm Harvest", BTWItems.witchWart, 7, 6,
            "Bring 128 witch warts.", BTWItems.witchWart.itemID, 0, false, 128,
            "+10% XP gained.", SkillRewardActions.addXpGain(0.10F), COMBAT, false),
            () -> NMSkillNodes.KILL_WITCH_30, () -> NMSkillNodes.BRING_NETHERRACK_TIER_TWO_64);

    public static final SkillNode KILL_WITCH_4 = counter(
            "witch_hunter",
            "Witch Hunter",
            BTWItems.witchWart,
            2, 4,
            "Kill 4 witches.",
            (p, w) -> SkillHandler.getPlayerData(p).witchesKilled >= 4,
            "Crystal pockets can be mined.", SkillRewardActions.unlockCrystalMining(),
            COMBAT, false);

    public static final SkillNode KILL_MOB_250 = counter(
            "nether_mob_kills",
            "Portal Soul Harvest",
            Item.swordIron,
            0, 1,
            "Kill 250 mobs.",
            (p, w) -> SkillHandler.getPlayerData(p).mobsKilled >= 250,
            "+1 to Nether Access unlock", SkillRewardActions.addNetherAccessProgress(),
            COMBAT, true);

    public static final SkillNode KILL_MOB_1000 = deferred(counter(
            "blaze_mob_kills",
            "Thousand-Kill Pyrology",
            Item.blazeRod,
            -1, 3,
            "Kill 1,000 mobs.",
            (p, w) -> SkillHandler.getPlayerData(p).mobsKilled >= 1000,
            "+10% blaze-rod drop chance.", SkillRewardActions.addBlazeRodDropChance(0.10F),
            COMBAT, false),
            () -> NMSkillNodes.KILL_MOB_250);

    public static final SkillNode BRING_ENDER_PEARL = bring(
            "wood_gravity_pearl",
            "Ender Architecture",
            Item.enderPearl,
            6, 1,
            "Bring 1 ender pearl.",
            Item.enderPearl.itemID, 0, false, 1,
            "+1 to Wood Gravity unlock.", SkillRewardActions.addWoodGravityProgress(),
            COMBAT, true);

    public static final SkillNode BRING_ROTTEN_FLESH_BLOCK_64 = bring(
            "rotten_block_spoilage",
            "Rotten Preservation",
            BTWBlocks.rottenFleshBlock,
            6, 5,
            "Bring 64 rotten-flesh blocks.",
            BTWBlocks.rottenFleshBlock.blockID, 0, false, 64,
            "Raw food spoils 5% slower.", SkillRewardActions.slowFoodSpoilage(),
            COMBAT, false);

    public static final SkillNode BRING_CREEPER_OYSTER_64 = bring(
            "oyster_diamond",
            "Oyster Abrasives",
            BTWItems.creeperOysters,
            1, -2,
            "Bring 64 creeper oysters.",
            BTWItems.creeperOysters.itemID, 0, false, 64,
            "Villagers starve 5% slower..", SkillRewardActions.slowVillagerStarvationGlobally(0.95f),
            COMBAT, true);

    public static final SkillNode BRING_MYSTERIOUS_GLAND_64 = bring(
            "gland_brew_speed",
            "Glandular Catalyst",
            BTWItems.mysteriousGland,
            5, 5,
            "Bring 64 mysterious glands.",
            BTWItems.mysteriousGland.itemID, 0, false, 64,
            "+15% brewing speed.", SkillRewardActions.addBrewingSpeed(0.15F),
            COMBAT, false);

    public static final SkillNode BRING_LEATHER_16 = bring(
            "leather_handin",
            "Leather Armorer",
            Item.leather,
            2, 2,
            "Bring 16 leather.",
            Item.leather.itemID, 0, false, 16,
            "+1 to Leather Armor unlock. +2% carcass harvesting speed.", combine(SkillRewardActions.addLeatherArmorProgress(), SkillRewardActions.addCarcassHarvestSpeed(0.02F)),
            COMBAT, false);

    public static final SkillNode BRING_IRON_SHOVEL = bring(
            "iron_shovel_recipe",
            "Shovel Pattern",
            Item.shovelIron,
            5, 0,
            "Bring 1 iron shovel.",
            Item.shovelIron.itemID, 0, false, 1,
            "Unlocks Additional Recipes. +10% shovel speed.", SkillRewardActions.addShovelSpeed(0.10F),
            COMBAT, false);

    public static final SkillNode BRING_IRON_SWORD = bring(
            "iron_sword_recipe",
            "Sword Pattern",
            Item.swordIron,
            3, 4,
            "Bring 1 iron sword.",
            Item.swordIron.itemID, 0, false, 1,
            "Unlocks Additional Recipes. +0.5% melee damage.", SkillRewardActions.addMeleeDamage(0.005F),
            COMBAT, false);
    // INTENTIONAL: iron armor and ingots are locked behind bringing the armor, sword and shovel
    // the armor, sword and shovel are dropped by zombies and do not need to be crafted in order to be redeemed
    public static final SkillNode BRING_IRON_HELMET = bring(
            "iron_helmet_progress",
            "Helmet Metallurgy",
            Item.helmetIron,
            1, 4,
            "Bring 1 iron helmet.",
            Item.helmetIron.itemID, 0, false, 1,
            "+1 to Iron Ingot Recipe unlock.", SkillRewardActions.addIronIngotRecipeProgress(),
            COMBAT, false);

    public static final SkillNode BRING_IRON_CHESTPLATE = bring(
            "iron_chest_progress",
            "Chestplate Metallurgy",
            Item.plateIron,
            5, 3,
            "Bring 1 iron chestplate.",
            Item.plateIron.itemID, 0, false, 1,
            "+1 to Iron Ingot Recipe unlock.", SkillRewardActions.addIronIngotRecipeProgress(),
            COMBAT, false);

    public static final SkillNode BRING_IRON_LEGGINGS = bring(
            "iron_legs_progress",
            "Leggings Metallurgy",
            Item.legsIron,
            5, 2,
            "Bring 1 iron leggings.",
            Item.legsIron.itemID, 0, false, 1,
            "+1 to Iron Ingot Recipe unlock.", SkillRewardActions.addIronIngotRecipeProgress(),
            COMBAT, false);

    public static final SkillNode BRING_IRON_BOOTS = bring(
            "iron_boots_progress",
            "Boot Metallurgy",
            Item.bootsIron,
            5, 4,
            "Bring 1 iron boots.",
            Item.bootsIron.itemID, 0, false, 1,
            "+1 to Iron Ingot Recipe unlock.", SkillRewardActions.addIronIngotRecipeProgress(),
            COMBAT, false);

    public static final SkillNode KILL_ENDERMAN_50 = counter(
            "wither_endermen",
            "Enderman Invocation",
            Item.enderPearl,
            6, 0,
            "Kill 50 Endermen.",
            (p, w) -> SkillHandler.getPlayerData(p).endermenKilled >= 50,
            "+1 to Wither Summoning unlock.", SkillRewardActions.addWitherSummonProgress(),
            COMBAT, true);

    public static final SkillNode KILL_SPIDER_100 = counter(
            "spider_loot",
            "Spider Exterminator",
            Item.spiderEye,
            0, -1,
            "Kill 100 spiders.",
            (p, w) -> SkillHandler.getPlayerData(p).spidersKilled >= 100,
            "+2% mob drops.", SkillRewardActions.addMobLootChance(0.02F),
            COMBAT, false);

    public static final SkillNode KILL_WITCH_30 = deferred(counter(
            "witch_brew_speed",
            "Witch Exterminator",
            BTWItems.witchWart,
            -1, 1,
            "Kill 30 witches.",
            (p, w) -> SkillHandler.getPlayerData(p).witchesKilled >= 30,
            "+10% brewing speed.", SkillRewardActions.addBrewingSpeed(0.10F),
            COMBAT, false),
            () -> NMSkillNodes.KILL_WITCH_4);

    public static final SkillNode KILL_SLIME_64 = counter(
            "slime_shovel",
            "Slime Lubrication",
            Item.slimeBall,
            6, -1,
            "Kill 64 slimes.",
            (p, w) -> SkillHandler.getPlayerData(p).slimesKilled >= 64,
            "Shovels mine 5% faster.", SkillRewardActions.addShovelSpeed(0.05F),
            COMBAT, false);

    public static final SkillNode BRING_BONE_128 = bring(
            "bone_hemp",
            "Bone Seed Divination",
            Item.bone,
            2, 3,
            "Bring 128 bones.",
            Item.bone.itemID, 0, false, 128,
            "+2% hemp-seed chance.", SkillRewardActions.addHempSeedChance(0.02F),
            COMBAT, false);

    public static final SkillNode KILL_WITHER = counter(
            "wither_kill_loot",
            "Wither Victor",
            Item.netherStar,
            0, -3,
            "Kill the Wither.",
            (p, w) -> SkillHandler.getPlayerData(p).withersKilled >= 1,
            "+2% mob drops. +10% carcass harvesting speed. -10% pollution produced globally.", combine(SkillRewardActions.addMobLootChance(0.02F), SkillRewardActions.addCarcassHarvestSpeed(0.10F), SkillRewardActions.addGlobalPollutionReduction(0.10F)),
            COMBAT, true);

    public static final SkillNode BRING_BLAZE_ROD_16 = bring(
            "netherrack_mining",
            "Blaze-Hardened Pick",
            Item.blazeRod,
            2, -2,
            "Bring 16 blaze rods.",
            Item.blazeRod.itemID, 0, false, 16,
            "+10% blaze-rod drop chance.", SkillRewardActions.addBlazeRodDropChance(0.1f),
            COMBAT, false);

    public static final SkillNode BRING_ROTTEN_FLESH = bring(
            "rotten_flesh_notes",
            "Rotten-Flesh Notes",
            Item.rottenFlesh,
            3, 1,
            "Bring 1 rotten flesh.",
            Item.rottenFlesh.itemID, 0, false, 1,
            "+10% mob loot chance.", SkillRewardActions.addMobLootChance(0.10F),
            COMBAT, false);

    public static final SkillNode BRING_STICK_16 = bring(
            "stick_club_patterns",
            "Stick Club Patterns",
            Item.stick,
            3, 2,
            "Bring 16 sticks.",
            Item.stick.itemID, 0, false, 16,
            "Food spoils 10% slower.", SkillRewardActions.multiplyFoodSpoilageRate(0.9f),
            COMBAT, false);

    public static final SkillNode KILL_MOB_16 = counter(
            "mob_club_patterns",
            "Practical Bludgeoning",
            BTWItems.woodenClub,
            2, 1,
            "Kill 16 Hostile mobs (Land the final hit)",
            (p, w) -> SkillHandler.getPlayerData(p).mobsKilled >= 16,
            "+10% Experience Gained.", SkillRewardActions.addXpGain(0.1f),
            COMBAT, false);

    public static final SkillNode BRING_BONE_CLUB_4 = bring(
            "bone_club_sword_pattern",
            "Bone-Club Sword Pattern",
            BTWItems.boneClub,
            1, 3,
            "Bring 4 bone clubs.",
            BTWItems.boneClub.itemID, 0, false, 4,
            "Unlocks Additional Recipes. +0.5% melee damage.", SkillRewardActions.addMeleeDamage(0.005F),
            COMBAT, false);

    public static final SkillNode BRING_WOODEN_CLUB_4 = bring(
            "wood_club_sword_pattern",
            "Wood-Club Sword Pattern",
            BTWItems.woodenClub,
            1, 0,
            "Bring 4 wooden clubs.",
            BTWItems.woodenClub.itemID, 0, false, 4,
            "Unlocks Additional Recipes. +0.5% melee damage.", SkillRewardActions.addMeleeDamage(0.005F),
            COMBAT, false);

    public static final SkillNode BRING_FLINT_64 = bring(
            "flint_64_arrows",
            "Flint Fletching",
            Item.flint,
            1, 2,
            "Bring 64 flint.",
            Item.flint.itemID, 0, false, 64,
            "Unlocks Additional Recipes. +1% ranged damage.", SkillRewardActions.addRangedDamage(0.01F),
            COMBAT, false);

    public static final SkillNode BRING_FEATHER_32 = bring(
            "feathers_32_arrows",
            "Feather Fletching",
            Item.feather,
            2, 0,
            "Bring 32 feathers.",
            Item.feather.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +1% ranged damage.", SkillRewardActions.addRangedDamage(0.01F),
            COMBAT, false);

    public static final SkillNode BRING_STRING_32 = bring(
            "string_32_arrows",
            "String Fletching",
            Item.silk,
            1, -1,
            "Bring 32 string.",
            Item.silk.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +1% ranged damage.", SkillRewardActions.addRangedDamage(0.01F),
            COMBAT, false);

    public static final SkillNode BRING_ARROW_64 = deferred(bring(
            "arrows_64",
            "Archery Stockpile",
            Item.arrow,
            4, 0,
            "Bring 64 arrows.",
            Item.arrow.itemID, 0, false, 64,
            "Unlocks Additional Recipes. +1% ranged damage.", SkillRewardActions.addRangedDamage(0.01F),
            COMBAT, false),
            () -> NMSkillNodes.BRING_FLINT_64);

    public static final SkillNode BRING_BOW_36 = deferred(bring(
            "bows_36",
            "Bowyer's Ordeal",
            Item.bow,
            4, 1,
            "Bring 36 bows.",
            Item.bow.itemID, 0, false, 36,
            "Unlocks Additional Recipes. +1% ranged damage.", SkillRewardActions.addRangedDamage(0.01F),
            COMBAT, false),
            () -> NMSkillNodes.BRING_ARROW_64);

    public static final SkillNode BRING_BONE_16 = deferred(bring(
            "bones_16_composite",
            "Composite Bone Lamination",
            Item.bone,
            4, 2,
            "Bring 16 bones.",
            Item.bone.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% ranged damage.", SkillRewardActions.addRangedDamage(0.01F),
            COMBAT, false),
            () -> NMSkillNodes.BRING_ARROW_64);

    public static final SkillNode BRING_SINEW_16 = deferred(bring(
            "sinew_16",
            "Sinew Backing",
            BTWItems.sinew,
            3, 3,
            "Bring 16 sinew.",
            BTWItems.sinew.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% ranged damage. +2% carcass harvesting speed.", combine(SkillRewardActions.addRangedDamage(0.01F), SkillRewardActions.addCarcassHarvestSpeed(0.02F)),
            COMBAT, false),
            () -> NMSkillNodes.BRING_BONE_16);

    public static final SkillNode BRING_BROADHEAD_ARROWHEAD_16 = deferred(bring(
            "broadheads_16",
            "Broadhead Assembly",
            BTWItems.broadheadArrowHead,
            4, -1,
            "Bring 16 broadhead arrowheads.",
            BTWItems.broadheadArrowHead.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% ranged damage.", SkillRewardActions.addRangedDamage(0.01F),
            COMBAT, false),
            () -> NMSkillNodes.BRING_BOW_36);

    public static final SkillNode BRING_ROTTEN_ARROW_16 = bring(
            "rotten_arrows_16",
            "Arrow Reclamation",
            BTWItems.rottenArrow,
            3, 0,
            "Bring 16 rotten arrows.",
            BTWItems.rottenArrow.itemID, 0, false, 16,
            "+1% ranged damage.", SkillRewardActions.addRangedDamage(0.01F),
            COMBAT, false);

    public static final SkillNode FIRE_ARROW_256 = deferred(counter(
            "arrows_fired_256",
            "Practiced Archer",
            Item.bow,
            4, 3,
            "Fire 256 arrows.",
            (p, w) -> SkillHandler.getPlayerData(p).arrowsFired >= 256,
            "Unlocks Additional Recipes. +1% ranged damage.", SkillRewardActions.addRangedDamage(0.01F),
            COMBAT, false),
            () -> NMSkillNodes.BRING_ARROW_64);

    public static final SkillNode KILL_HOSTILE_MOB_10000 = counter(
            "mobs_killed_10000",
            "Apocalyptic Census",
            Item.swordDiamond,
            5, -3,
            "Kill 10,000 hostile mobs.",
            (p, w) -> SkillHandler.getPlayerData(p).mobsKilled >= 10000,
            "Unlocks Additional Recipes. +0.5% melee damage.", SkillRewardActions.addMeleeDamage(0.005F),
            COMBAT, false);





    // back to mining

    public static final SkillNode MINE_BLOCK_1000 = counter(
            "mine_blocks_1000", "Working Rhythm", Block.stone, -1, 4,
            "Mine 1,000 blocks.",
            (p, w) -> SkillHandler.getPlayerData(p).blocksMined >= 1000,
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), MINING, false);

    public static final SkillNode MINE_BLOCK_10000 = counter(
            "mine_blocks_10000", "Industrial Rhythm", Item.pickaxeDiamond, -2, 4,
            "Mine 10,000 blocks.",
            (p, w) -> SkillHandler.getPlayerData(p).blocksMined >= 10000,
            "+2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F), MINING, false,
            MINE_BLOCK_1000);

    public static final SkillNode MINE_COAL_ORE_256 = counter(
            "mine_coal_ore_256", "Coal Survey", Block.oreCoal, -2, 3,
            "Mine 256 coal ore.",
            (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).coalOreMined) >= 256,
            "+1 coal dust per coal ore mined with a stone-or-better pickaxe.", SkillRewardActions.addCoalDustDrops(1), MINING, false);

    public static final SkillNode MINE_IRON_ORE_256 = counter(
            "mine_iron_ore_256", "Iron Survey", Block.oreIron, 6, 2,
            "Mine 256 iron ore.",
            (p, w) -> SkillHandler.getPlayerData(p).ironOreMined >= 256,
            "+1 iron dust per iron ore mined with a stone-or-better pickaxe.", SkillRewardActions.addIronDustDrops(1), MINING, false);

    public static final SkillNode MINE_IRON_ORE_1000 = counter(
            "mine_iron_ore_1000", "Iron Census", Block.oreIron, 6, 3,
            "Mine 1,000 iron ore.",
            (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).ironOreMined) >= 1000,
            "+1 iron dust per iron ore mined with a stone-or-better pickaxe.", SkillRewardActions.addIronDustDrops(1), MINING, false,
            MINE_IRON_ORE_256);

    public static final SkillNode MINE_DIAMOND_ORE_100 = counter(
            "mine_diamond_ore_100", "Diamond Census", Block.oreDiamond, -4, 3,
            "Mine 64 diamond ore.",
            (p, w) -> SkillHandler.getPlayerData(p).diamondOreMined >= 64,
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), MINING, false);

    public static final SkillNode BRING_STONE_STICK_64 = bring(
            "stone_sticks_64", "Stone Shafts", NMItems.stoneStick, 1, 5,
            "Bring 64 stone sticks.", NMItems.stoneStick.itemID, 0, false, 64,
            "Unlocks Additional Recipes. +1% hammer durability preservation chance.", SkillRewardActions.addHammerDurabilitySaveChance(0.01F), MINING, false);

    public static final SkillNode BRING_IRON_STICK_64 = bring(
            "iron_sticks_64", "Iron Shafts", NMItems.ironStick, 0, 5,
            "Bring 64 iron sticks.", NMItems.ironStick.itemID, 0, false, 64,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), MINING, false, BRING_STONE_STICK_64);

    public static final SkillNode BRING_DIAMOND_STICK_16 = bring(
            "diamond_sticks_16", "Diamond Shafts", NMItems.diamondStick, 6, -3,
            "Bring 16 diamond sticks.", NMItems.diamondStick.itemID, 0, false, 16,
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), MINING, false,
            BRING_IRON_STICK_64);

    public static final SkillNode BRING_STONE_BRICK_64 = bring(
            "stone_bricks_64", "Masonry Stockpile", BTWItems.stoneBrick, 3, 5,
            "Bring 64 stone bricks.", BTWItems.stoneBrick.itemID, 0, false, 64,
            "Unlocks Additional Recipes. +1% hammer durability preservation chance.", SkillRewardActions.addHammerDurabilitySaveChance(0.01F), MINING, false);

    public static final SkillNode BRING_IRON_BRICK_64 = bring(
            "iron_bricks_64", "Iron Masonry", NMItems.ironBrick, 2, 5,
            "Bring 64 iron bricks.", NMItems.ironBrick.itemID, 0, false, 64,
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), MINING, false,
            BRING_STONE_BRICK_64);

    public static final SkillNode BRING_DIAMOND_BRICK_4 = bring(
            "diamond_bricks_4", "Diamond Masonry", NMItems.diamondBrick, 7, 6,
            "Bring 4 diamond bricks.", NMItems.diamondBrick.itemID, 0, false, 4,
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), MINING, false,
            BRING_IRON_BRICK_64);

    public static final SkillNode BRING_CRYSTAL_POWDER_32 = bring(
            "crystal_powder_32", "Crystal Frit", NMItems.crystalPowder, 7, 1,
            "Bring 32 crystal powder.", NMItems.crystalPowder.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +1% crystal drop chance. +12% millstone processing speed.", combine(SkillRewardActions.addCrystalDropChance(0.01F), SkillRewardActions.addMillstoneSpeed(0.12F)), MINING, false);

    public static final SkillNode BRING_GLASS_BATCH_32 = bring(
            "glass_batch_32", "Glass Batch", NMItems.glassBatch, 2, 6,
            "Bring 32 glass batches.", NMItems.glassBatch.itemID, 0, false, 32,
            "+1% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.01F), MINING, false, BRING_CRYSTAL_POWDER_32);


    // husbandry

    public static final SkillNode BRING_BEDROLL = bring(
            "bedroll_1", "Field Bedding", BTWItems.bedroll, 4, 8,
            "Bring 1 bedroll.", BTWItems.bedroll.itemID, 0, false, 1,
            "Unlocks Additional Recipes. 1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F), HUSBANDRY, false);

    public static final SkillNode BRING_BED = bring(
            "bed_1", "Permanent Bedding", Item.bed, 3, 8,
            "Bring 1 bed.", Item.bed.itemID, 0, false, 1,
            "1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F), HUSBANDRY, false, BRING_BEDROLL);

    public static final SkillNode BRING_BED_36 = bring(
            "beds_36", "Dormitory Quartermaster", Item.bed, 2, 8,
            "Bring 36 beds.", Item.bed.itemID, 0, false, 36,
            "1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F), HUSBANDRY, false, BRING_BED);

    public static final SkillNode BRING_VINE_TRAP_16 = bring(
            "vine_traps_16", "Vine Trapper", new ItemStack(BTWBlocks.aestheticVegetation, 1, 0), -3, 8,
            "Bring 16 vine traps.", BTWBlocks.aestheticVegetation.blockID, 0, true, 16,
            "+1% rare-fish chance.", SkillRewardActions.addRareFishChance(0.01F), HUSBANDRY, false);

    public static final SkillNode BRING_VINE_256 = bring(
            "vines_256", "Vine Stockpile", Block.vine, 1, -5,
            "Bring 256 vines.", Block.vine.blockID, 0, false, 256,
            "Unlocks Additional Recipes. +1% plant-fiber chance from tall grass.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F), HUSBANDRY, false);

    public static final SkillNode BRING_COCOA_POWDER_256 = bring(
            "cocoa_powder_256", "Cocoa Milling", new ItemStack(Item.dyePowder, 1, 3), 9, 0,
            "Bring 256 cocoa powder.", Item.dyePowder.itemID, 3, true, 256,
            "Unlocks Additional Recipes. 1% slower food spoilage. +16% millstone processing speed.", combine(SkillRewardActions.multiplyFoodSpoilageRate(0.99F), SkillRewardActions.addMillstoneSpeed(0.16F)), HUSBANDRY, false);

    public static final SkillNode BRING_GLUE_SLURRY_16 = bring(
            "glue_slurry_16", "Adhesive Slurry", NMItems.glueSlurry, -5, -6,
            "Bring 16 glue slurry.", NMItems.glueSlurry.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% plant-fiber chance from tall grass.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F), HUSBANDRY, false);

    public static final SkillNode BRING_PRESSED_GLUE_CAKE_16 = bring(
            "pressed_glue_cakes_16", "Pressed Adhesive", NMItems.pressedGlueCake, -4, -6,
            "Bring 16 pressed glue cakes.", NMItems.pressedGlueCake.itemID, 0, false, 16,
            "+1% plant-fiber chance from tall grass.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F), HUSBANDRY, false, BRING_GLUE_SLURRY_16);

    public static final SkillNode CATCH_RARE_ITEM_16 = counter(
            "catch_rare_items_16", "Rare Catch Ledger", Item.fishingRod, 5, 5,
            "Catch 16 rare fishing items.",
            (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).rareItemsCaught) >= 16,
            "+1% rare-fish chance.", SkillRewardActions.addRareFishChance(0.01F), HUSBANDRY, false);

    // knowledge!!


    public static final SkillNode BRING_DYE_64 = bring(
            "dyes_64", "Dyer's Stockpile", Item.dyePowder, 2, 0,
            "Bring 64 dyes of any color.", Item.dyePowder.itemID, 0, false, 64,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), KNOWLEDGE, false);

    public static final SkillNode BRING_DYE_BLEND_16 = bring(
            "dye_blends_16", "Chromatic Binder", NMItems.dyeBlend, 0, -3,
            "Bring 16 dye blends.", NMItems.dyeBlend.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% block breaking speed. +1 to Nether Access unlock", combine(SkillRewardActions.addBlockBreakSpeed(0.01F), SkillRewardActions.addNetherAccessProgress()), KNOWLEDGE, true, BRING_DYE_64);

    public static final SkillNode BRING_SLAB_1000 = bringAny(
            "slabs_1000", "Slab Logistics", Block.woodSingleSlab, -2, 5,
            "Bring 1,000 slabs of any kind.", 1000,
            NMSkillNodes::getSlabItems,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), KNOWLEDGE, false);

    public static final SkillNode BRING_SAW = bring(
            "saw_1", "Saw Ownership", BTWBlocks.saw, 0, 5,
            "Bring 1 saw.", BTWBlocks.saw.blockID, 0, false, 1,
            "Unlocks Additional Recipes. +1% block breaking speed. +1 to Nether Access unlock", combine(SkillRewardActions.addBlockBreakSpeed(0.01F), SkillRewardActions.addNetherAccessProgress()), KNOWLEDGE, true);

    public static final SkillNode BRING_LADDER_64 = bring(
            "ladders_64", "Wooden Ascent", BTWBlocks.ladder, 5, -3,
            "Bring 64 ladders.", BTWBlocks.ladder.blockID, 0, false, 64,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), KNOWLEDGE, false);

    public static final SkillNode BRING_STONE_LADDER_64 = bring(
            "stone_ladders_64", "Masonry Ascent", NMBlocks.stoneLadder, 7, -3,
            "Bring 64 stone ladders.", NMBlocks.stoneLadder.blockID, 0, false, 64,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), KNOWLEDGE, false, BRING_LADDER_64);

    public static final SkillNode BRING_IRON_LADDER_64 = bring(
            "iron_ladders_64", "Industrial Ascent", NMBlocks.ironLadder, 7, -1,
            "Bring 64 iron ladders.", NMBlocks.ironLadder.blockID, 0, false, 64,
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), KNOWLEDGE, false, BRING_STONE_LADDER_64);

    public static final SkillNode BRING_STATION_RAIL_16 = bring(
            "station_rails_16", "Freight Station", NMBlocks.stationRail, -2, 6,
            "Bring 16 station rails.", NMBlocks.stationRail.blockID, 0, false, 16,
            "+2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F), KNOWLEDGE, false);

    public static final SkillNode BRING_AQUAMARINE_16 = bring(
            "aquamarine_16", "Aquamarine Sample", NMItems.aquamarine, 0, 4,
            "Bring 16 aquamarine.", NMItems.aquamarine.itemID, 0, false, 16,
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), KNOWLEDGE, false);

    public static final SkillNode BRING_AQUAMARINE_64 = bring(
            "aquamarine_64", "Aquamarine Stockpile", NMItems.aquamarine, -1, 4,
            "Bring 64 aquamarine.", NMItems.aquamarine.itemID, 0, false, 64,
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), KNOWLEDGE, false,
            BRING_AQUAMARINE_16);

    public static final SkillNode BRING_REDSTONE_BLOCK_12 = bring(
            "redstone_blocks_16", "Compressed Signal", Block.blockRedstone, 1, 4,
            "Bring 12 redstone blocks.", Block.blockRedstone.blockID, 0, false, 12,
            "Unlocks Additional Recipes. 5% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.05F), KNOWLEDGE, false);

    public static final SkillNode BRING_LAPIS_BLOCK_16 = bring(
            "lapis_blocks_16", "Compressed Azure", Block.blockLapis, 3, -3,
            "Bring 16 lapis blocks.", Block.blockLapis.blockID, 0, false, 16,
            "1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F), KNOWLEDGE, false);

    public static final SkillNode CRAFT_BOOK_64 = counter(
            "craft_books_64", "Bookbinder", Item.book, 0, -1,
            "Craft 64 books.", (p, w) -> SkillHandler.getPlayerData(p).booksCrafted >= 64,
            "Dirt contents be tested with empty glass bottles. +10% XP gain.", SkillRewardActions.addXpGain(0.10F), KNOWLEDGE, false);

    public static final SkillNode CRAFT_BOOK_256 = counter(
            "craft_books_256", "Archive Binder", Item.book, 5, -1,
            "Craft 256 books.", (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).booksCrafted) >= 256,
            "+10% XP gain.", SkillRewardActions.addXpGain(0.10F), KNOWLEDGE, false, CRAFT_BOOK_64);


    // ritual!!


    public static final SkillNode BREW_POTION_64 = counter(
            "brew_potions_64", "Working Brewer", Item.potion, 4, 4,
            "Brew 64 potions.", (p, w) -> SkillHandler.getPlayerData(p).potionsBrewed >= 64,
            "+1% brewing speed.", SkillRewardActions.addBrewingSpeed(0.01F), RITUAL, false);

    public static final SkillNode BREW_POTION_256 = counter(
            "brew_potions_256", "Master Brewer", Item.potion, 3, 4,
            "Brew 256 potions.", (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).potionsBrewed) >= 256,
            "+1% brewing speed.", SkillRewardActions.addBrewingSpeed(0.01F), RITUAL, false, BREW_POTION_64);


    // combat!!!
    public static final SkillNode KILL_ZOMBIE_100 = counter(
            "kill_zombies_100", "Zombie Cull", Item.rottenFlesh, 2, -1,
            "Kill 100 zombies.", (p, w) -> SkillHandler.getPlayerData(p).zombiesKilled >= 100,
            "+0.5% melee damage.", SkillRewardActions.addMeleeDamage(0.005F), COMBAT, false);

    public static final SkillNode KILL_ZOMBIE_1000 = counter(
            "kill_zombies_1000", "Zombie Extirpation", Item.rottenFlesh, 0, 4,
            "Kill 1,000 zombies.", (p, w) -> SkillHandler.getPlayerData(p).zombiesKilled >= 1000,
            "+0.5% melee damage.", SkillRewardActions.addMeleeDamage(0.005F), COMBAT, false, KILL_ZOMBIE_100);

    public static final SkillNode KILL_SKELETON_100 = counter(
            "kill_skeletons_100", "Skeleton Cull", Item.bone, 1, 1,
            "Kill 100 skeletons.", (p, w) -> SkillHandler.getPlayerData(p).skeletonsKilled >= 100,
            "+0.5% melee damage.", SkillRewardActions.addMeleeDamage(0.005F), COMBAT, false);

    public static final SkillNode KILL_SKELETON_1000 = counter(
            "kill_skeletons_1000", "Skeleton Extirpation", Item.bone, -1, -1,
            "Kill 1,000 skeletons.", (p, w) -> SkillHandler.getPlayerData(p).skeletonsKilled >= 1000,
            "+0.5% melee damage.", SkillRewardActions.addMeleeDamage(0.005F), COMBAT, false, KILL_SKELETON_100);

    public static final SkillNode BRING_LEATHER_ARMOR_SET = itemSet(
            "leather_armor_set", "Leather Wardrobe", Item.helmetLeather, 0, 0,
            "Bring a full set of leather armor.",
            new Item[]{Item.helmetLeather, Item.plateLeather, Item.legsLeather, Item.bootsLeather}, "+2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), COMBAT, false);

    public static final SkillNode BRING_PADDED_ARMOR_SET = itemSet(
            "padded_armor_set", "Padded Wardrobe", BTWItems.paddedHelmet, 3, -2,
            "Bring a full set of padded armor.",
            new Item[]{BTWItems.paddedHelmet, BTWItems.paddedChest, BTWItems.paddedLeggings, BTWItems.paddedBoots}, "+2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), COMBAT, false);

    public static final SkillNode BRING_GIMP_ARMOR_SET = itemSet(
            "gimp_armor_set", "Reinforced Leather Wardrobe", BTWItems.gimpHelmet, 4, -2,
            "Bring a full set of gimp armor.",
            new Item[]{BTWItems.gimpHelmet, BTWItems.gimpChest, BTWItems.gimpLeggings, BTWItems.gimpBoots}, "+2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), COMBAT, false);

    public static final SkillNode BRING_CHAIN_ARMOR_SET = itemSet(
            "chain_armor_set", "Chain Wardrobe", Item.helmetChain, 5, -2,
            "Bring a full set of chain armor.",
            new Item[]{Item.helmetChain, Item.plateChain, Item.legsChain, Item.bootsChain}, "+2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), COMBAT, false);

    public static final SkillNode BRING_IRON_ARMOR_SET = itemSet(
            "iron_armor_set", "Iron Wardrobe", Item.helmetIron, 6, -2,
            "Bring a full set of iron armor.",
            new Item[]{Item.helmetIron, Item.plateIron, Item.legsIron, Item.bootsIron}, "+2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), COMBAT, false);

    public static final SkillNode BRING_GOLD_ARMOR_SET = itemSet(
            "gold_armor_set", "Gold Wardrobe", Item.helmetGold, -2, 3,
            "Bring a full set of gold armor.",
            new Item[]{Item.helmetGold, Item.plateGold, Item.legsGold, Item.bootsGold}, "+2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), COMBAT, false);

    public static final SkillNode BRING_DIAMOND_ARMOR_SET = itemSet(
            "diamond_armor_set", "Diamond Wardrobe", Item.helmetDiamond, -2, 2,
            "Bring a full set of diamond armor.",
            new Item[]{Item.helmetDiamond, Item.plateDiamond, Item.legsDiamond, Item.bootsDiamond}, "+2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), COMBAT, false);

    public static final SkillNode BRING_STEEL_ARMOR_SET = itemSet(
            "steel_armor_set", "Soulforged Wardrobe", BTWItems.plateHelmet, -2, 0,
            "Bring a full set of soulforged steel armor.",
            new Item[]{BTWItems.plateHelmet, BTWItems.plateBreastplate, BTWItems.plateLeggings, BTWItems.plateBoots}, "+2% armor durability preservation. +10% carcass harvesting speed.", combine(SkillRewardActions.addArmorDurabilitySaveChance(0.02F), SkillRewardActions.addCarcassHarvestSpeed(0.10F)), COMBAT, false);

    public static final SkillNode BRING_BLOOD_ARMOR_SET = itemSet(
            "blood_armor_set", "Blood Wardrobe", NMItems.bloodHelmet, -2, 1,
            "Bring a full set of blood armor.",
            new Item[]{NMItems.bloodHelmet, NMItems.bloodChestplate, NMItems.bloodLeggings, NMItems.bloodBoots}, "+2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), COMBAT, false);

    public static final SkillNode BRING_NETHERRACK_TIER_ONE_64 = bring(
            "netherrack_tier_one_64", "First-Ring Stone", new ItemStack(Block.netherrack, 1, 2), -1, -4,
            "Bring 64 tier-one netherrack.", Block.netherrack.blockID, 2, true, 64,
            "Unlocks Additional Recipes. +1% block breaking speed. -4% pollution produced globally.", combine(SkillRewardActions.addBlockBreakSpeed(0.01F), SkillRewardActions.addGlobalPollutionReduction(0.04F)), MINING, true, BRING_CRUDE_OBSIDIAN_16);

    public static final SkillNode BRING_NETHERRACK_TIER_ONE_256 = bring(
            "netherrack_tier_one_256", "First-Ring Mason", new ItemStack(Block.netherrack, 1, 2), 0, -4,
            "Bring 256 tier-one netherrack.", Block.netherrack.blockID, 2, true, 256,
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), MINING, false, BRING_NETHERRACK_TIER_ONE_64);

    public static final SkillNode BRING_NETHERRACK_TIER_ONE_1024 = bring(
            "netherrack_tier_one_1024", "First-Ring Quarry", new ItemStack(Block.netherrack, 1, 2), 8, -3,
            "Bring 1,024 tier-one netherrack.", Block.netherrack.blockID, 2, true, 1024,
            "+2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F), MINING, false, BRING_NETHERRACK_TIER_ONE_256);

    public static final SkillNode BRING_NETHERRACK_TIER_TWO_64 = bring(
            "netherrack_tier_two_64", "Second-Ring Stone", new ItemStack(Block.netherrack, 1, 3), 8, -2,
            "Bring 64 tier-two netherrack.", Block.netherrack.blockID, 3, true, 64,
            "Unlocks Additional Recipes. +1% block breaking speed. -4% pollution produced globally.", combine(SkillRewardActions.addBlockBreakSpeed(0.01F), SkillRewardActions.addGlobalPollutionReduction(0.04F)), MINING, true, BRING_NETHERRACK_TIER_ONE_1024);

    public static final SkillNode BRING_NETHERRACK_TIER_TWO_256 = bring(
            "netherrack_tier_two_256", "Second-Ring Mason", new ItemStack(Block.netherrack, 1, 3), 6, -5,
            "Bring 256 tier-two netherrack.", Block.netherrack.blockID, 3, true, 256,
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), MINING, false, BRING_NETHERRACK_TIER_TWO_64);

    public static final SkillNode BRING_NETHERRACK_TIER_TWO_1024 = bring(
            "netherrack_tier_two_1024", "Second-Ring Quarry", new ItemStack(Block.netherrack, 1, 3), 7, -5,
            "Bring 1,024 tier-two netherrack.", Block.netherrack.blockID, 3, true, 1024,
            "+2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F), MINING, false, BRING_NETHERRACK_TIER_TWO_256);

    public static final SkillNode BRING_AZURE_SALT_16 = bring(
            "azure_salt_16", "Azure Chemistry", NMItems.azureSalt, 9, -3,
            "Bring 16 azure salt.", NMItems.azureSalt.itemID, 0, false, 16,
            "+1% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.01F), MINING, false, BRING_NETHERRACK_TIER_TWO_64);

    public static final SkillNode BRING_AZURE_SLAG_16 = bring(
            "azure_slag_16", "Azure Slagwork", NMItems.azureSlag, 9, -2,
            "Bring 16 azure slag.", NMItems.azureSlag.itemID, 0, false, 16,
            "+1% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.01F), MINING, false, BRING_AZURE_SALT_16);

    public static final SkillNode BRING_BRITTLE_AZURE_CAKE_16 = bring(
            "brittle_azure_cake_16", "Brittle Azure", NMItems.brittleAzureCake, 9, -1,
            "Bring 16 brittle azure cakes.", NMItems.brittleAzureCake.itemID, 0, false, 16,
            "+1% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.01F), MINING, false, BRING_AZURE_SLAG_16);

    public static final SkillNode BRING_NETHERRACK_TIER_THREE_64 = bring(
            "netherrack_tier_three_64", "Third-Ring Stone", new ItemStack(Block.netherrack, 1, 4), 9, 0,
            "Bring 64 tier-three netherrack.", Block.netherrack.blockID, 4, true, 64,
            "Unlocks Additional Recipes. +2% block breaking speed. -4% pollution produced globally.", combine(SkillRewardActions.addBlockBreakSpeed(0.02F), SkillRewardActions.addGlobalPollutionReduction(0.04F)), MINING, true,
            BRING_NETHERRACK_TIER_TWO_1024, BRING_BRITTLE_AZURE_CAKE_16);

    public static final SkillNode BRING_NETHERRACK_TIER_THREE_256 = bring(
            "netherrack_tier_three_256", "Third-Ring Mason", new ItemStack(Block.netherrack, 1, 4), 9, 4,
            "Bring 256 tier-three netherrack.", Block.netherrack.blockID, 4, true, 256,
            "Unlocks Additional Recipes. +2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F), MINING, false,
            BRING_NETHERRACK_TIER_THREE_64, KILL_WITHER, BRING_SOULFORGED_STEEL_INGOT_8);

    public static final SkillNode BRING_NETHERRACK_TIER_THREE_1024 = bring(
            "netherrack_tier_three_1024", "Third-Ring Quarry", new ItemStack(Block.netherrack, 1, 4), 9, 5,
            "Bring 1,024 tier-three netherrack.", Block.netherrack.blockID, 4, true, 1024,
            "+2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F), MINING, false,
            BRING_NETHERRACK_TIER_THREE_256, BRING_DEADZONE_SHARD_64);

    public static final SkillNode BRING_QUARTZ_DUST_32 = bring(
            "quartz_dust_32", "Quartz Refining", NMItems.quartzDust, 6, -4,
            "Bring 32 quartz dust.", NMItems.quartzDust.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +1% crystal drop chance. +20% millstone processing speed.", combine(SkillRewardActions.addCrystalDropChance(0.01F), SkillRewardActions.addMillstoneSpeed(0.20F)), MINING, false);

    public static final SkillNode BRING_QUARTZ_16 = bring(
            "nether_quartz_16", "Quartz Survey", Item.netherQuartz, -3, -5,
            "Bring 16 nether quartz.", Item.netherQuartz.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% crystal drop chance.", SkillRewardActions.addCrystalDropChance(0.01F), MINING, false, BRING_QUARTZ_DUST_32);


    public static final SkillNode BRING_NETHER_STICK_16 = bring(
            "nether_stick_16", "Infernal Handles", NMItems.netherStick, 8, -4,
            "Bring 16 nether sticks.", NMItems.netherStick.itemID, 0, false, 16,
            "Unlock ability to mine Netherrack.", SkillRewardActions.unlockNetherrackMining(), MINING, false);

    public static final SkillNode BRING_NETHERRACK_CHUNK_16 = bring(
            "netherrack_chunk_16", "Netherrack Aggregate", NMItems.netherrackChunk, -4, -5,
            "Bring 16 netherrack chunks.", NMItems.netherrackChunk.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), MINING, false);

    public static final SkillNode BRING_TUNGSTEN_DUST_32 = bring(
            "tungsten_dust_32", "Tungsten Dust Survey", NMItems.tungstenDust, 8, 2,
            "Bring 32 tungsten dust.", NMItems.tungstenDust.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +1% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.01F), MINING, false, BRING_QUARTZ_DUST_32);

    public static final SkillNode BRING_TUNGSTEN_CHUNK_16 = bring(
            "tungsten_chunk_16", "Tungsten Prospecting", NMItems.tungstenChunk, 8, 5,
            "Bring 16 tungsten chunks.", NMItems.tungstenChunk.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), MINING, false, BRING_TUNGSTEN_DUST_32);

    public static final SkillNode BRING_CRUSHED_TUNGSTEN_16 = bring(
            "crushed_tungsten_16", "Tungsten Crushing", NMItems.crushedTungsten, 8, 6,
            "Bring 16 crushed tungsten.", NMItems.crushedTungsten.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.01F), MINING, false, BRING_TUNGSTEN_CHUNK_16);

    public static final SkillNode BRING_TUNGSTEN_CONCENTRATE_16 = bring(
            "tungsten_concentrate_16", "Tungsten Concentration", NMItems.tungstenConcentrate, 6, 7,
            "Bring 16 tungsten concentrate.", NMItems.tungstenConcentrate.itemID, 0, false, 16,
            "+1% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.01F), MINING, false, BRING_CRUSHED_TUNGSTEN_16);

    public static final SkillNode BRING_BRITTLE_TUNGSTEN_CAKE_16 = bring(
            "brittle_tungsten_cake_16", "Brittle Tungsten", NMItems.brittleTungstenCake, 5, 7,
            "Bring 16 brittle tungsten cakes.", NMItems.brittleTungstenCake.itemID, 0, false, 16,
            "+5% kiln processing speed.", SkillRewardActions.addKilnSpeed(0.05F), MINING, false, BRING_TUNGSTEN_CONCENTRATE_16);

    public static final SkillNode BRING_TUNGSTEN_POWDER_32 = bring(
            "tungsten_powder_32", "Tungsten Powderwork", NMItems.tungstenPowder, 4, 7,
            "Bring 32 tungsten powder.", NMItems.tungstenPowder.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +1% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.01F), MINING, false, BRING_BRITTLE_TUNGSTEN_CAKE_16);

    public static final SkillNode BRING_PURE_TUNGSTEN_CHUNK_16 = bring(
            "pure_tungsten_chunk_16", "Pure Tungsten", NMItems.pureTungstenChunk, 3, 7,
            "Bring 16 pure tungsten chunks.", NMItems.pureTungstenChunk.itemID, 0, false, 16,
            "+1% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.01F), MINING, false, BRING_TUNGSTEN_POWDER_32);

    public static final SkillNode BRING_TUNGSTEN_NUGGET_32 = bring(
            "tungsten_nugget_32", "Tungsten Casting", NMItems.tungstenNugget, 1, 7,
            "Bring 32 tungsten nuggets.", NMItems.tungstenNugget.itemID, 0, false, 32,
            "Unlocks Additional Recipes. +5% kiln processing speed.", SkillRewardActions.addKilnSpeed(0.05F), MINING, false, BRING_PURE_TUNGSTEN_CHUNK_16);

    public static final SkillNode BRING_TUNGSTEN_INGOT_8 = bring(
            "tungsten_ingot_8", "Tungsten Metallurgy", NMItems.tungstenIngot, 0, 7,
            "Bring 8 tungsten ingots.", NMItems.tungstenIngot.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +1% block breaking speed. +4% carcass harvesting speed.", combine(SkillRewardActions.addBlockBreakSpeed(0.01F), SkillRewardActions.addCarcassHarvestSpeed(0.04F)), MINING, false, BRING_TUNGSTEN_NUGGET_32);

    public static final SkillNode BRING_SEARING_SILVER_SCALE_4 = bring(
            "searing_silver_scale_4", "Searing Silver", NMItems.searingSilverScale, 8, 8,
            "Bring 4 searing silver scales.", NMItems.searingSilverScale.itemID, 0, false, 4,
            "+10% mob loot chance.", SkillRewardActions.addMobLootChance(0.10F), MINING, false, BRING_AZURE_SALT_16);

    public static final SkillNode BRING_POTASSIUM_CRYSTAL_16 = bring(
            "potassium_crystal_16", "Potassium Extraction", NMItems.potassiumCrystal, 2, 7,
            "Bring 16 potassium crystals.", NMItems.potassiumCrystal.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% crystal drop chance.", SkillRewardActions.addCrystalDropChance(0.01F), MINING, false, CRAFT_BOOK_64);

    public static final SkillNode BRING_NITROGEN_CRYSTAL_16 = bring(
            "nitrogen_crystal_16", "Nitrogen Extraction", NMItems.nitrogenCrystal, 3, 6,
            "Bring 16 nitrogen crystals.", NMItems.nitrogenCrystal.itemID, 0, false, 16,
            "Unlocks the Nitrogen Terrain Extractor and additional recipes. +1% crystal drop chance.", SkillRewardActions.addCrystalDropChance(0.01F), MINING, true, CRAFT_BOOK_64, BRING_BREW_POWDER_8);

    public static final SkillNode BRING_ACID_CRYSTAL_16 = bring(
            "acid_crystal_16", "Acidity Extraction", NMItems.acidCrystal, 8, 7,
            "Bring 16 acid crystals.", NMItems.acidCrystal.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% crystal drop chance.", SkillRewardActions.addCrystalDropChance(0.02F), MINING, false, CRAFT_BOOK_64);

    public static final SkillNode BRING_POROSITY_AGGREGATE_16 = bring(
            "porosity_aggregate_16", "Porosity Extraction", NMItems.porosityAggregate, 8, 0,
            "Bring 16 porosity aggregate.", NMItems.porosityAggregate.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% crystal drop chance.", SkillRewardActions.addCrystalDropChance(0.02F), MINING, false, CRAFT_BOOK_64);

    public static final SkillNode BRING_SOUL_FLINT_4 = bring(
            "nether_soul_flint_4", "Soul Flint Chiseling", NMItems.soulFlint, 5, -4,
            "Bring 4 soul flint.", NMItems.soulFlint.itemID, 0, false, 4,
            "Unlocks Additional Recipes. +1% hammer durability preservation chance.", SkillRewardActions.addHammerDurabilitySaveChance(0.01F), MINING, false);

    public static final SkillNode BRING_SOUL_CHIP_16 = bring(
            "soul_chip_16", "Soul Knapping", NMItems.soulChip, 4, -4,
            "Bring 16 soul chips.", NMItems.soulChip.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% hammer durability preservation chance.", SkillRewardActions.addHammerDurabilitySaveChance(0.01F), MINING, false);

    public static final SkillNode BRING_PIG_HIDE_16 = bring(
            "pig_hide_16", "Infernal Hidework", NMItems.pigHide, -1, 7,
            "Bring 16 pig hides.", NMItems.pigHide.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% block breaking speed. +4% carcass harvesting speed.", combine(SkillRewardActions.addBlockBreakSpeed(0.01F), SkillRewardActions.addCarcassHarvestSpeed(0.04F)), MINING, false);

    public static final SkillNode BRING_BONE_SHARD_16 = bring(
            "bone_shard_16", "Infernal Bonework", NMItems.boneShard, 7, -1,
            "Bring 16 bone shards.", NMItems.boneShard.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% hammer durability preservation chance.", SkillRewardActions.addHammerDurabilitySaveChance(0.01F), MINING, false);


    public static final SkillNode BRING_OBSIDIAN_POWDER_32 = bring(
            "obsidian_powder_32", "Obsidian Grinding", NMItems.obsidianPowder, 1, -4,
            "Bring 32 obsidian powder.", NMItems.obsidianPowder.itemID, 0, false, 32,
            "+1% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.01F), MINING, false, BRING_NETHERRACK_TIER_ONE_256);

    public static final SkillNode BRING_OBSIDIAN_PASTE_16 = bring(
            "obsidian_paste_16", "Obsidian Binding", NMItems.obsidianPaste, 2, -4,
            "Bring 16 obsidian paste.", NMItems.obsidianPaste.itemID, 0, false, 16,
            "+1% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.01F), MINING, false, BRING_OBSIDIAN_POWDER_32);

    public static final SkillNode BRING_OBSIDIAN_BRICK_16 = bring(
            "obsidian_brick_16", "Obsidian Masonry", NMItems.obsidianBrick, 3, -4,
            "Bring 16 obsidian bricks.", NMItems.obsidianBrick.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% hammer durability preservation chance.", SkillRewardActions.addHammerDurabilitySaveChance(0.01F), MINING, false, BRING_OBSIDIAN_PASTE_16);

    public static final SkillNode BRING_ASH_CLUMP_16 = bring(
            "ash_clump_16", "Compacted Ash", NMItems.ashClump, -5, 2,
            "Bring 16 ash clumps.", NMItems.ashClump.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +10% shovel speed.", SkillRewardActions.addShovelSpeed(0.10F), MINING, false);

    public static final SkillNode BRING_PIGHIDE_STRING_16 = bring(
            "pighide_string_16", "Infernal Cordage", NMItems.pighideString, -2, 7,
            "Bring 16 pig-hide string.", NMItems.pighideString.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +1% block breaking speed. +4% carcass harvesting speed.", combine(SkillRewardActions.addBlockBreakSpeed(0.01F), SkillRewardActions.addCarcassHarvestSpeed(0.04F)), MINING, false, BRING_PIG_HIDE_16);

    public static final SkillNode BRING_NETHER_WORKBENCH_PART_4 = bring(
            "nether_workbench_part_4", "Infernal Joinery", NMItems.netherWorkbenchPart, 8, 3,
            "Bring 4 Nether workbench parts.", NMItems.netherWorkbenchPart.itemID, 0, false, 4,
            "Unlocks Additional Recipes. +1% block breaking speed. +4% carcass harvesting speed. +1 permanent hotbar slot as an alternative to XP.", combine(SkillRewardActions.addBlockBreakSpeed(0.01F), SkillRewardActions.addCarcassHarvestSpeed(0.04F), SkillRewardActions.addPermanentXpHotbarSlots(1)), MINING, false,
            BRING_QUARTZ_DUST_32, BRING_TUNGSTEN_DUST_32);

    public static final SkillNode BRING_OBSIDIAN_SHARD_16 = bring(
            "obsidian_shard_16", "Obsidian Shards", NMItems.obsidianShard, -3, -4,
            "Bring 16 obsidian shards.", NMItems.obsidianShard.itemID, 0, false, 16,
            "Unlocks Additional Recipes. +2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F), MINING, false);

    public static final SkillNode BRING_INVOCATION_FRAGMENT_4 = bring(
            "invocation_fragment_4", "Invocation Fragments", NMItems.invocationFragment, 7, 8,
            "Bring 4 invocation fragments.", NMItems.invocationFragment.itemID, 0, false, 4,
            "Unlocks Additional Recipes. +10% XP gain.", SkillRewardActions.addXpGain(0.10F), MINING, false, BRING_RUNED_WITHER_SKELETON_SKULL, BRING_SEARING_SILVER_SCALE_4);

    public static final SkillNode BRING_END_ACCORD_FRAGMENT_4 = bring(
            "end_accord_fragment_4", "Accord Fragments", NMItems.endAccordFragment, -5, 5,
            "Bring 4 End Accord fragments.", NMItems.endAccordFragment.itemID, 0, false, 4,
            "Unlocks Additional Recipes. +10% XP gain.", SkillRewardActions.addXpGain(0.10F), MINING, false, KILL_WITHER);

    public static final SkillNode BRING_DEADZONE_SHARD_512 = bring(
            "nether_trade_component_4", "Infernal Components", NMItems.deadzoneShard, 9, 3,
            "Bring 512 Deadzone Shards.", NMItems.deadzoneShard.itemID, 0, false, 512,
            "+10% mob loot chance.", SkillRewardActions.addMobLootChance(0.10F), MINING, false, BRING_NETHERRACK_TIER_THREE_64, BRING_DEADZONE_SHARD_64);

    // Post-dragon progression is grouped by activity instead of being treated as one
    // oversized mining chain. Each branch gets a compact late-game cluster.
    public static final SkillNode BRING_EYE_OF_ENDER_ECLIPSE = bring(
            "eclipse_eye", "Beyond the Dragon", Item.eyeOfEnder, 4, -2,
            "Bring 1 eye of ender.", Item.eyeOfEnder.itemID, 0, false, 1,
            "Unlocks Additional Recipes. 1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F), RITUAL, false, BRING_END_ACCORD_FRAGMENT_4);

    public static final SkillNode BRING_RAW_MERCURY_16 = bring(
            "raw_mercury_16", "Mercury Survey", NMItems.rawMercuryCrystal, -5, -3,
            "Bring 16 raw Mercury crystals.", NMItems.rawMercuryCrystal.itemID, 0, false, 16,
            "+1% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.01F), MINING, false, BRING_EYE_OF_ENDER_ECLIPSE);

    public static final SkillNode BRING_ENDER_CRYSTAL_16 = bring(
            "ender_crystal_16", "Automated Endermen", NMItems.enderCrystal, -1, 6,
            "Bring 16 Ender Crystals.", NMItems.enderCrystal.itemID, 0, false, 16,
            "+0.5% melee damage.", SkillRewardActions.addMeleeDamage(0.005F), COMBAT, false, BRING_EYE_OF_ENDER_ECLIPSE);

    public static final SkillNode BRING_ENDER_SHELL_16 = bring(
            "ender_shell_16", "Nest Breaker", NMItems.enderShell, -3, 6,
            "Bring 16 Ender Shells.", NMItems.enderShell.itemID, 0, false, 16,
            "+0.5% melee damage.", SkillRewardActions.addMeleeDamage(0.005F), COMBAT, false, BRING_EYE_OF_ENDER_ECLIPSE);

    public static final SkillNode BRING_DARKSUN_FRAGMENT_16 = bring(
            "darksun_fragment_16", "Eclipse Cull", NMItems.darksunFragment, 1, 6,
            "Bring 16 Eclipse Shards.", NMItems.darksunFragment.itemID, 0, false, 16,
            "+0.5% melee damage.", SkillRewardActions.addMeleeDamage(0.005F), COMBAT, false, BRING_EYE_OF_ENDER_ECLIPSE);

    public static final SkillNode BRING_BLOOD_ORB_256 = deferred(bring(
            "event_blood_orb_256", "Blood Harvest", NMItems.bloodOrb, 4, 6,
            "Bring 256 Blood Orbs.", NMItems.bloodOrb.itemID, 0, false, 256,
            "+25% Blood Orb drop and extraction rate worldwide.", SkillRewardActions.addGlobalBloodOrbRate(0.25F), COMBAT, true),
            () -> NMSkillNodes.BRING_BLOOD_ORB_64,
            () -> NMSkillNodes.BRING_NETHERRACK_TIER_TWO_64);

    public static final SkillNode BRING_BLOOD_ORB_512 = deferred(bring(
            "event_blood_orb_512", "Blood Reserve", NMItems.bloodOrb, 3, 6,
            "Bring 512 Blood Orbs.", NMItems.bloodOrb.itemID, 0, false, 512,
            "+2% bonus mob loot chance.", SkillRewardActions.addMobLootChance(0.02F), COMBAT, false),
            () -> NMSkillNodes.BRING_BLOOD_ORB_256,
            () -> NMSkillNodes.BRING_NETHERRACK_TIER_THREE_64);

    public static final SkillNode BRING_BLOOD_ORB_2048 = deferred(bring(
            "event_blood_orb_2048", "Blood Tide", NMItems.bloodOrb, 2, 6,
            "Bring 2048 Blood Orbs.", NMItems.bloodOrb.itemID, 0, false, 2048,
            "+5% melee damage.", SkillRewardActions.addMeleeDamage(0.05F), COMBAT, false),
            () -> NMSkillNodes.BRING_BLOOD_ORB_512);

    public static final SkillNode BRING_ECLIPSE_SHARD_128 = deferred(bring(
            "event_eclipse_shard_128", "Long Eclipse", NMItems.darksunFragment, -3, 5,
            "Bring 128 Eclipse Shards.", NMItems.darksunFragment.itemID, 0, false, 128,
            "+2% ranged damage.", SkillRewardActions.addRangedDamage(0.02F), COMBAT, false),
            () -> NMSkillNodes.BRING_DARKSUN_FRAGMENT_16);

    public static final SkillNode BRING_ECLIPSE_SHARD_512 = deferred(bring(
            "event_eclipse_shard_512", "Totality", NMItems.darksunFragment, -2, -4,
            "Bring 512 Eclipse Shards.", NMItems.darksunFragment.itemID, 0, false, 512,
            "+2% bonus mob loot chance.", SkillRewardActions.addMobLootChance(0.02F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_128);

    public static final SkillNode BRING_ECLIPSE_SHARD_2048 = deferred(bring(
            "event_eclipse_shard_2048", "Endless Eclipse", NMItems.darksunFragment, 8, -4,
            "Bring 2048 Eclipse Shards.", NMItems.darksunFragment.itemID, 0, false, 2048,
            "+8% XP gain.", SkillRewardActions.addXpGain(0.08F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_512);

    public static final SkillNode BRING_DECAYED_FLESH_128 = deferred(bring(
            "event_decayed_flesh_128", "Rot and Ruin", NMItems.decayedFlesh, -3, 4,
            "Bring 128 Decayed Flesh.", NMItems.decayedFlesh.itemID, 0, false, 128,
            "+1% melee damage.", SkillRewardActions.addMeleeDamage(0.01F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_128);

    public static final SkillNode BRING_WITHERED_BONE_128 = deferred(bring(
            "event_withered_bone_128", "Bone Marrow", NMItems.witheredBone, -3, 3,
            "Bring 128 Withered Bones.", NMItems.witheredBone.itemID, 0, false, 128,
            "+2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_128);

    public static final SkillNode BRING_SPIDER_FANGS_128 = deferred(bring(
            "event_spider_fangs_128", "Venomous Bite", NMItems.spiderFangs, -3, 2,
            "Bring 128 Spider Fangs.", NMItems.spiderFangs.itemID, 0, false, 128,
            "+1% ranged damage.", SkillRewardActions.addRangedDamage(0.01F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_128);

    public static final SkillNode BRING_SULFUR_128 = deferred(bring(
            "event_sulfur_128", "Powder Keg", NMItems.sulfur, -3, 1,
            "Bring 128 Sulfur.", NMItems.sulfur.itemID, 0, false, 128,
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_128);

    public static final SkillNode BRING_SILVER_LUMP_64 = deferred(bring(
            "event_silver_lump_64", "Silver Vein", NMItems.silverLump, -3, 0,
            "Bring 64 Silver Lumps.", NMItems.silverLump.itemID, 0, false, 64,
            "+2% hammer durability preservation.", SkillRewardActions.addHammerDurabilitySaveChance(0.02F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_128);

    public static final SkillNode BRING_MAGIC_FEATHER_64 = deferred(bring(
            "event_magic_feather_64", "Light Step", NMItems.magicFeather, -3, -1,
            "Bring 64 Magic Feathers.", NMItems.magicFeather.itemID, 0, false, 64,
            "+1% movement speed.", SkillRewardActions.addMovementSpeed(0.01F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_128);

    public static final SkillNode BRING_SPEED_COIL_64 = deferred(bring(
            "event_speed_coil_64", "Quick Step", NMItems.speedCoil, -3, -2,
            "Bring 64 Speed Coils.", NMItems.speedCoil.itemID, 0, false, 64,
            "+1% movement speed.", SkillRewardActions.addMovementSpeed(0.01F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_128);

    public static final SkillNode BRING_CREEPER_CHOP_64 = deferred(bring(
            "event_creeper_chop_64", "Explosive Appetite", NMItems.creeperChop, -3, -3,
            "Bring 64 Creeper Chops.", NMItems.creeperChop.itemID, 0, false, 64,
            "+2% XP gain.", SkillRewardActions.addXpGain(0.02F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_128);

    public static final SkillNode BRING_BLOOD_MILK_16 = deferred(bring(
            "event_blood_milk_16", "Blood Offering", NMItems.bloodMilk, -3, -4,
            "Bring 16 Blood Milk.", NMItems.bloodMilk.itemID, 0, false, 16,
            "+2% brewing speed.", SkillRewardActions.addBrewingSpeed(0.02F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_128);

    public static final SkillNode BRING_ENDER_FLESH_64 = deferred(bring(
            "event_ender_flesh_64", "Ender Feast", NMItems.charredFlesh, -1, -4,
            "Bring 64 Ender Flesh.", NMItems.charredFlesh.itemID, 0, false, 64,
            "+2% XP gain.", SkillRewardActions.addXpGain(0.02F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_512);

    public static final SkillNode BRING_VOID_SACK_64 = deferred(bring(
            "event_void_sack_64", "Held Breath", NMItems.voidSack, 0, -4,
            "Bring 64 Void Sacks.", NMItems.voidSack.itemID, 0, false, 64,
            "2% slower oxygen loss.", SkillRewardActions.addOxygenLossReduction(0.02F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_512);

    public static final SkillNode BRING_VOID_MEMBRANE_64 = deferred(bring(
            "event_void_membrane_64", "Thin Veil", NMItems.voidMembrane, 1, -4,
            "Bring 64 Void Membranes.", NMItems.voidMembrane.itemID, 0, false, 64,
            "1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_512);

    public static final SkillNode BRING_GHAST_TENTACLE_64 = deferred(bring(
            "event_ghast_tentacle_64", "Ghost Reach", NMItems.ghastTentacle, 2, -4,
            "Bring 64 Ghast Tentacles.", NMItems.ghastTentacle.itemID, 0, false, 64,
            "+1% ranged damage.", SkillRewardActions.addRangedDamage(0.01F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_512);

    public static final SkillNode BRING_CREEPER_TEAR_64 = deferred(bring(
            "event_creeper_tear_64", "Bitter Tears", NMItems.creeperTear, 3, -4,
            "Bring 64 Creeper Tears.", NMItems.creeperTear.itemID, 0, false, 64,
            "+2% brewing speed.", SkillRewardActions.addBrewingSpeed(0.02F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_512);

    public static final SkillNode BRING_HELLFIRE_ROD_64 = deferred(bring(
            "event_hellfire_rod_64", "Hellfire", NMItems.fireRod, 4, -4,
            "Bring 64 Hellfire Rods.", NMItems.fireRod.itemID, 0, false, 64,
            "2% less heat damage.", SkillRewardActions.addHeatDamageReduction(0.02F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_512);

    public static final SkillNode BRING_WATER_ROD_64 = deferred(bring(
            "event_water_rod_64", "Undertow", NMItems.waterRod, 5, -4,
            "Bring 64 Water Rods.", NMItems.waterRod.itemID, 0, false, 64,
            "+2% cistern speed.", SkillRewardActions.addCisternSpeed(0.02F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_512);

    public static final SkillNode BRING_SHADOW_ROD_64 = deferred(bring(
            "event_shadow_rod_64", "Shadow Binding", NMItems.shadowRod, 6, -4,
            "Bring 64 Shadow Rods.", NMItems.shadowRod.itemID, 0, false, 64,
            "1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_512);

    public static final SkillNode BRING_ELEMENTAL_ROD_64 = deferred(bring(
            "event_elemental_rod_64", "Elemental Power", NMItems.elementalRod, 7, -4,
            "Bring 64 Elemental Rods.", NMItems.elementalRod.itemID, 0, false, 64,
            "+2% machine speed.", SkillRewardActions.addMachineSpeed(0.02F), COMBAT, false),
            () -> NMSkillNodes.BRING_ECLIPSE_SHARD_512);

    public static final SkillNode BRING_PALE_ROOT_SEEDS_8 = bring(
            "pale_root_seeds_8", "Endstone Cultivation", NMItems.paleRootSeeds, 10, -6,
            "Bring 8 Pale Root Seeds.", NMItems.paleRootSeeds.itemID, 0, false, 8,
            "1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F), HUSBANDRY, false, BRING_EYE_OF_ENDER_ECLIPSE);

    public static final SkillNode BRING_PALE_ROOT_32 = bring(
            "pale_root_32", "Deep-End Husbandry", NMItems.paleRoot, 10, -5,
            "Bring 32 Pale Roots.", NMItems.paleRoot.itemID, 0, false, 32,
            "1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F), HUSBANDRY, false, BRING_PALE_ROOT_SEEDS_8);

    public static final SkillNode BRING_WASHED_MERCURY_8 = bring(
            "washed_mercury_8", "Mercury Washing", NMItems.washedMercuryConcentrate, -3, -6,
            "Bring 8 washed Mercury concentrate.", NMItems.washedMercuryConcentrate.itemID, 0, false, 8,
            "+1% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.01F), MINING, false, BRING_RAW_MERCURY_16);

    public static final SkillNode BRING_ENDER_DUST_16 = bring(
            "ender_dust_16", "Crystal Milling", NMItems.enderDust, 7, -4,
            "Bring 16 Ender Dust.", NMItems.enderDust.itemID, 0, false, 16,
            "+10% XP gain. +20% millstone processing speed.", combine(SkillRewardActions.addXpGain(0.10F), SkillRewardActions.addMillstoneSpeed(0.20F)), KNOWLEDGE, false, BRING_ENDER_CRYSTAL_16);

    public static final SkillNode BRING_ENDER_SHELL_POWDER_16 = bring(
            "ender_shell_powder_16", "Shell Milling", NMItems.enderShellPowder, 8, -3,
            "Bring 16 Ender Shell Powder.", NMItems.enderShellPowder.itemID, 0, false, 16,
            "+10% XP gain.", SkillRewardActions.addXpGain(0.10F), KNOWLEDGE, false, BRING_ENDER_SHELL_16);

    public static final SkillNode BRING_MERCURY_AMALGAM_8 = bring(
            "mercury_amalgam_8", "Mercury Amalgamation", NMItems.mercuryAmalgam, -2, -6,
            "Bring 8 Mercury Amalgam.", NMItems.mercuryAmalgam.itemID, 0, false, 8,
            "+1% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.01F), MINING, false, BRING_WASHED_MERCURY_8);

    public static final SkillNode BRING_PALE_ROOT_PULP_16 = bring(
            "pale_root_pulp_16", "Root Pulping", NMItems.paleRootPulp, 10, -4,
            "Bring 16 Pale Root Pulp.", NMItems.paleRootPulp.itemID, 0, false, 16,
            "1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F), HUSBANDRY, false, BRING_PALE_ROOT_32);

    public static final SkillNode BRING_PALE_ROOT_RESIN_8 = bring(
            "pale_root_resin_8", "Root Resin", NMItems.paleRootResin, 10, -3,
            "Bring 8 Pale Root Resin.", NMItems.paleRootResin.itemID, 0, false, 8,
            "1% slower food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.99F), HUSBANDRY, false, BRING_PALE_ROOT_PULP_16);

    public static final SkillNode BRING_FIRED_CRUCIBLE_LINER = bring(
            "fired_crucible_liner", "Ender Ceramics", NMItems.firedCrucibleLiner, 8, 0,
            "Bring 1 fired Crucible Liner.", NMItems.firedCrucibleLiner.itemID, 0, false, 1,
            "1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F), KNOWLEDGE, false, BRING_ENDER_SHELL_POWDER_16);

    public static final SkillNode BRING_PHASE_STEEL_CHARGE_4 = bring(
            "phase_steel_charge_4", "Ender Assembly", NMItems.phaseSteelCharge, 8, 2,
            "Bring 4 Phase Steel Charges.", NMItems.phaseSteelCharge.itemID, 0, false, 4,
            "+2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F), KNOWLEDGE, false,
            BRING_MERCURY_AMALGAM_8, BRING_ENDER_DUST_16, BRING_PALE_ROOT_RESIN_8, BRING_FIRED_CRUCIBLE_LINER);

    public static final SkillNode BRING_PHASE_STEEL_8 = bring(
            "phase_steel_8", "Phase Steel", NMItems.phaseSteelIngot, 0, -6,
            "Bring 8 Phase Steel ingots.", NMItems.phaseSteelIngot.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F), MINING, false, BRING_PHASE_STEEL_CHARGE_4);

    public static final SkillNode BRING_ENDER_MECHANISM_4 = bring(
            "ender_mechanism_4", "Ender Mechanisms", NMItems.enderMechanism, 8, 4,
            "Bring 4 Ender Mechanisms.", NMItems.enderMechanism.itemID, 0, false, 4,
            "+2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F), KNOWLEDGE, false, BRING_PHASE_STEEL_8);

    public static final SkillNode BRING_OXYGEN_APPARATUS = itemSet(
            "oxygen_apparatus", "Oxygen Apparatus", NMItems.oxygenMask, 4, 6,
            "Bring 1 oxygen mask and 1 oxygen tank.", new Item[]{NMItems.oxygenMask, NMItems.oxygenTank},
            "10% less oxygen loss in caves. +1 to Nether Access unlock", combine(SkillRewardActions.addOxygenLossReduction(0.10F), SkillRewardActions.addNetherAccessProgress()), MINING, true,
            BRING_NICKEL_PLATE_4, BRING_DRIED_PLANT_FIBER_300);

    public static final SkillNode BRING_DIVING_KIT = itemSet(
            "diving_kit", "Diving Kit", NMItems.divingMask, -4, 5,
            "Bring 1 diving mask and 1 diving tank.", new Item[]{NMItems.divingMask, NMItems.divingTank},
            "10% less oxygen loss in caves.", SkillRewardActions.addOxygenLossReduction(0.10F), MINING, false,
            BRING_OXYGEN_APPARATUS, BRING_PRESSURE_REGULATOR_2);

    public static final SkillNode BRING_PHASE_STEEL_PLATE_8 = bring(
            "phase_steel_plate_8", "Phase Steel Lamination", NMItems.phaseSteelPlate, 1, -6,
            "Bring 8 Phase Steel plates.", NMItems.phaseSteelPlate.itemID, 0, false, 8,
            "Unlocks Additional Recipes. +2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F), MINING, false,
            BRING_PHASE_STEEL_8, BRING_ENDER_MECHANISM_4);

    public static final SkillNode BRING_CARBON_IRON_ARMOR_SET = itemSet(
            "carbon_iron_armor_set", "Carbon Iron Wardrobe", NMItems.carbonIronChestplate, 5, 6,
            "Bring a full Carbon Iron armor set.", new Item[]{
                    NMItems.carbonIronHelmet, NMItems.carbonIronChestplate,
                    NMItems.carbonIronLeggings, NMItems.carbonIronBoots},
            "Unlocks Additional Recipes. +2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), MINING, false,
            BRING_CARBON_IRON_PLATE_8, BRING_IRON_ARMOR_SET);

    public static final SkillNode BRING_REINFORCED_IRON_ARMOR_SET = itemSet(
            "reinforced_iron_armor_set", "Reinforced Iron Wardrobe", NMItems.reinforcedIronChestplate, -5, 6,
            "Bring a full Reinforced Iron armor set.", new Item[]{
                    NMItems.reinforcedIronHelmet, NMItems.reinforcedIronChestplate,
                    NMItems.reinforcedIronLeggings, NMItems.reinforcedIronBoots},
            "Unlocks Additional Recipes. +2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), MINING, false,
            BRING_REINFORCED_IRON_PLATE_32, BRING_CARBON_IRON_ARMOR_SET);

    public static final SkillNode BRING_NICKEL_WORKWEAR_SET = itemSet(
            "nickel_workwear_set", "Nickel Workwear", NMItems.nickelWorkLeggings, 7, 0,
            "Bring Nickel Work leggings and boots.", new Item[]{NMItems.nickelWorkLeggings, NMItems.nickelWorkBoots},
            "+2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), MINING, false, BRING_NICKEL_PLATE_4);

    public static final SkillNode BRING_HEAT_RESISTANT_ARMOR_SET = itemSet(
            "heat_resistant_armor_set", "Heat-Resistant Wardrobe", NMItems.heatResistantChestplate, -2, 8,
            "Bring a full Heat-Resistant armor set.", new Item[]{
                    NMItems.heatResistantHelmet, NMItems.heatResistantChestplate,
                    NMItems.heatResistantLeggings, NMItems.heatResistantBoots},
            "+2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), MINING, false, BRING_THERMAL_LAMINATE_4);

    public static final SkillNode BRING_TUNGSTEN_ARMOR_SET = itemSet(
            "tungsten_armor_set", "Tungsten Wardrobe", NMItems.tungstenChestplate, -4, 4,
            "Bring a full Tungsten armor set.", new Item[]{
                    NMItems.tungstenHelmet, NMItems.tungstenChestplate,
                    NMItems.tungstenLeggings, NMItems.tungstenBoots},
            "+2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), MINING, false, BRING_TUNGSTEN_PLATE_8);

    public static final SkillNode BRING_CORESTEEL_ARMOR_SET = itemSet(
            "coresteel_armor_set", "Coresteel Wardrobe", NMItems.coresteelChestplate, 9, -4,
            "Bring a full Coresteel armor set.", new Item[]{
                    NMItems.coresteelHelmet, NMItems.coresteelChestplate,
                    NMItems.coresteelLeggings, NMItems.coresteelBoots},
            "+2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), MINING, false, BRING_CORESTEEL_PLATE_8);

    public static final SkillNode BRING_DEADZONE_ARMOR_SET = itemSet(
            "deadzone_armor_set", "Deadzone Wardrobe", NMItems.deadzoneChestplate, 5, 8,
            "Bring a full Deadzone armor set.", new Item[]{
                    NMItems.deadzoneHelmet, NMItems.deadzoneChestplate,
                    NMItems.deadzoneLeggings, NMItems.deadzoneBoots},
            "+2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), MINING, false, BRING_DEADZONE_ALLOY_PLATE_8);

    public static final SkillNode BRING_SUN_ARMOR_SET = itemSet(
            "sun_armor_set", "Sun Wardrobe", NMItems.sunChestplate, -5, 8,
            "Bring a full Sun armor set.", new Item[]{
                    NMItems.sunHelmet, NMItems.sunChestplate, NMItems.sunLeggings, NMItems.sunBoots},
            "+2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), MINING, false, BRING_SOLAR_CLOTH_4);

    public static final SkillNode BRING_PRISMATIC_ARMOR_SET = itemSet(
            "prismatic_armor_set", "Prismatic Wardrobe", NMItems.prismaticChestplate, -1, -4,
            "Bring a full Prismatic armor set.", new Item[]{
                    NMItems.prismaticHelmet, NMItems.prismaticChestplate,
                    NMItems.prismaticLeggings, NMItems.prismaticBoots},
            "1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F), KNOWLEDGE, false, BRING_PRISMATIC_PLATE_8);

    public static final SkillNode POSSESS_BLOOD_BONE_4 = counter(
            "blood_bone_altar_4", "Bloodwither Altar", NMBlocks.bloodBones, 0, 5,
            "Possess 4 Blood Bone Blocks.",
            (player, world) -> SkillInventory.has(player, NMBlocks.bloodBones.blockID, 0, false, 4),
            "1% lower enchanting cost.", SkillRewardActions.addEnchantCostReduction(0.01F),
            RITUAL, false, BRING_ENDER_MECHANISM_4);

    public static final SkillNode BRING_XP_LEVEL_1 = bringExperience(
            "xp_offering_1", "First Offering", 3, 0, 1,
            "+10% experience gained.", SkillRewardActions.addXpGain(0.1F), BRING_CLAY_BALL_32);

    public static final SkillNode BRING_XP_LEVEL_3 = bringExperience(
            "xp_offering_3", "Studied Offering", 4, 0, 3,
            "Food spoils 20% slower.", SkillRewardActions.multiplyFoodSpoilageRate(0.8F), BRING_XP_LEVEL_1);

    public static final SkillNode BRING_XP_LEVEL_5 = bringExperience(
            "xp_offering_5", "Iron Prospecting", 4, 1, 5,
            "+1 iron dust per iron ore mined with a stone-or-better pickaxe.",
            SkillRewardActions.addIronDustDrops(1), BRING_XP_LEVEL_3);

    public static final SkillNode BRING_XP_LEVEL_10 = bringExperience(
            "xp_offering_10", "Practiced Offering", 3, 3, 10,
            "+10% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.1F), BRING_XP_LEVEL_5, BRING_BOOK);

    public static final SkillNode BRING_XP_LEVEL_30 = bringExperience(
            "xp_offering_30", "Master's Offering", 3, 4, 30,
            "+30% experience gained.", SkillRewardActions.addXpGain(0.3F), BRING_XP_LEVEL_10, REACH_XP_LEVEL_30);

    public static final SkillNode BRING_XP_LEVEL_60 = bringExperience(
            "xp_offering_60", "Transcendent Offering", -2, 3, 60,
            "+20% machine processing speed.", SkillRewardActions.addMachineSpeed(0.2F), BRING_XP_LEVEL_30, REMOVE_WEED_500);

    // lifetime activity milestones; counters include progress earned before unlocking parents.

    public static final SkillNode BREAK_LEAF_2000 = counter(
            "activity_break_leaf_2000", "Canopy Clearing", Block.leaves, -1, 5,
            "Break 2,000 leaves.",
            (p, w) -> SkillHandler.getPlayerData(p).leavesMined >= 2000,
            "+2% twig drop chance.", SkillRewardActions.addTwigDropChance(0.02F), HUSBANDRY, false,
            BREAK_LEAF_500);

    public static final SkillNode BREAK_LEAF_5000 = counter(
            "activity_break_leaf_5000", "Canopy Steward", Block.leaves, 1, 6,
            "Break 5,000 leaves.",
            (p, w) -> SkillHandler.getPlayerData(p).leavesMined >= 5000,
            "+2% twig drop chance.", SkillRewardActions.addTwigDropChance(0.02F), HUSBANDRY, false,
            BREAK_LEAF_2000);

    public static final SkillNode BREAK_LEAF_10000 = counter(
            "activity_break_leaf_10000", "Forest Sifter", Block.leaves, 2, -5,
            "Break 10,000 leaves.",
            (p, w) -> SkillHandler.getPlayerData(p).leavesMined >= 10000,
            "+3% twig drop chance.", SkillRewardActions.addTwigDropChance(0.03F), HUSBANDRY, false,
            BREAK_LEAF_5000);

    public static final SkillNode BREAK_LEAF_25000 = counter(
            "activity_break_leaf_25000", "Forest Veteran", Block.leaves, -2, -6,
            "Break 25,000 leaves.",
            (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).leavesMined) >= 25000,
            "+3% twig drop chance.", SkillRewardActions.addTwigDropChance(0.03F), HUSBANDRY, false,
            BREAK_LEAF_10000);

    public static final SkillNode MINE_BLOCK_2500 = counter(
            "activity_mine_block_2500", "Excavation Practice", Item.pickaxeIron, -1, 5,
            "Mine 2,500 blocks.",
            (p, w) -> SkillHandler.getPlayerData(p).blocksMined >= 2500,
            "+2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F), MINING, false,
            MINE_BLOCK_1000);

    public static final SkillNode MINE_BLOCK_5000 = counter(
            "activity_mine_block_5000", "Excavation Endurance", Item.pickaxeIron, -2, 5,
            "Mine 5,000 blocks.",
            (p, w) -> SkillHandler.getPlayerData(p).blocksMined >= 5000,
            "+3% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.03F), MINING, false,
            MINE_BLOCK_2500);

    public static final SkillNode MINE_BLOCK_25000 = counter(
            "activity_mine_block_25000", "Landscape Shaper", Item.pickaxeIron, 3, -3,
            "Mine 25,000 blocks.",
            (p, w) -> SkillHandler.getPlayerData(p).blocksMined >= 25000,
            "+3% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.03F), MINING, false,
            MINE_BLOCK_10000, MINE_BLOCK_5000);

    public static final SkillNode MINE_BLOCK_50000 = counter(
            "activity_mine_block_50000", "Mountain Mover", Item.pickaxeIron, 7, 5,
            "Mine 50,000 blocks.",
            (p, w) -> SkillHandler.getPlayerData(p).blocksMined >= 50000,
            "+4% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.04F), MINING, false,
            MINE_BLOCK_25000);

    public static final SkillNode MINE_BLOCK_100000 = counter(
            "activity_mine_block_100000", "Continental Excavator", Item.pickaxeIron, 1, 8,
            "Mine 100,000 blocks.",
            (p, w) -> SkillHandler.getPlayerData(p).blocksMined >= 100000,
            "+5% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.05F), MINING, false,
            MINE_BLOCK_50000);

    public static final SkillNode MINE_BLOCK_250000 = counter(
            "activity_mine_block_250000", "World Sculptor", Item.pickaxeIron, 2, -6,
            "Mine 250,000 blocks.",
            (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).blocksMined) >= 250000,
            "+7% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.07F), MINING, false,
            MINE_BLOCK_100000);

    public static final SkillNode JUMP_2000 = counter(
            "activity_jump_2000", "Spring in Your Step", Item.bootsLeather, 4, 4,
            "Jump 2,000 times.",
            (p, w) -> SkillHandler.getPlayerData(p).jumps >= 2000,
            "+1% movement speed.", SkillRewardActions.addMovementSpeed(0.01F), MINING, false,
            JUMP_500);

    public static final SkillNode JUMP_5000 = counter(
            "activity_jump_5000", "Trail Hopper", Item.bootsLeather, 6, -1,
            "Jump 5,000 times.",
            (p, w) -> SkillHandler.getPlayerData(p).jumps >= 5000,
            "+1% movement speed.", SkillRewardActions.addMovementSpeed(0.01F), MINING, false,
            JUMP_2000);

    public static final SkillNode JUMP_10000 = counter(
            "activity_jump_10000", "Long-Distance Leaper", Item.bootsLeather, 4, -3,
            "Jump 10,000 times.",
            (p, w) -> SkillHandler.getPlayerData(p).jumps >= 10000,
            "+2% movement speed.", SkillRewardActions.addMovementSpeed(0.02F), MINING, false,
            JUMP_5000);

    public static final SkillNode JUMP_25000 = counter(
            "activity_jump_25000", "Restless Explorer", Item.bootsLeather, 6, 6,
            "Jump 25,000 times.",
            (p, w) -> SkillHandler.getPlayerData(p).jumps >= 25000,
            "+2% movement speed.", SkillRewardActions.addMovementSpeed(0.02F), MINING, false,
            JUMP_10000);

    public static final SkillNode JUMP_50000 = counter(
            "activity_jump_50000", "Tireless Traveler", Item.bootsLeather, -5, 3,
            "Jump 50,000 times.",
            (p, w) -> SkillHandler.getPlayerData(p).jumps >= 50000,
            "+3% movement speed.", SkillRewardActions.addMovementSpeed(0.03F), MINING, false,
            JUMP_25000);

    public static final SkillNode JUMP_100000 = counter(
            "activity_jump_100000", "Endless Stride", Item.bootsLeather, -1, -6,
            "Jump 100,000 times.",
            (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).jumps) >= 100000,
            "+4% movement speed.", SkillRewardActions.addMovementSpeed(0.04F), MINING, false,
            JUMP_50000);

    public static final SkillNode KILL_MOB_64 = counter(
            "activity_kill_mob_64", "Seasoned Defender", Item.swordIron, 0, 3,
            "Kill 64 hostile mobs (land the final hit).",
            (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).mobsKilled) >= 64,
            "+2% XP gained.", SkillRewardActions.addXpGain(0.02F), COMBAT, false,
            KILL_MOB_16);

    public static final SkillNode KILL_MOB_500 = counter(
            "activity_kill_mob_500", "Battlefield Regular", Item.swordIron, 5, 1,
            "Kill 500 hostile mobs (land the final hit).",
            (p, w) -> SkillHandler.getPlayerData(p).mobsKilled >= 500,
            "+3% XP gained.", SkillRewardActions.addXpGain(0.03F), COMBAT, false,
            KILL_MOB_250);

    public static final SkillNode KILL_MOB_2500 = counter(
            "activity_kill_mob_2500", "Battlefield Veteran", Item.swordIron, -1, -2,
            "Kill 2,500 hostile mobs (land the final hit).",
            (p, w) -> SkillHandler.getPlayerData(p).mobsKilled >= 2500,
            "+5% XP gained.", SkillRewardActions.addXpGain(0.05F), COMBAT, false,
            KILL_MOB_1000, KILL_MOB_500);

    public static final SkillNode KILL_MOB_5000 = counter(
            "activity_kill_mob_5000", "Unyielding Defender", Item.swordIron, 1, 5,
            "Kill 5,000 hostile mobs (land the final hit).",
            (p, w) -> SkillHandler.getPlayerData(p).mobsKilled >= 5000,
            "+3% melee damage.", SkillRewardActions.addMeleeDamage(0.03F), COMBAT, false,
            KILL_MOB_2500);

    public static final SkillNode KILL_MOB_25000 = counter(
            "activity_kill_mob_25000", "Last One Standing", Item.swordIron, 6, 6,
            "Kill 25,000 hostile mobs (land the final hit).",
            (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).mobsKilled) >= 25000,
            "+5% melee damage.", SkillRewardActions.addMeleeDamage(0.05F), COMBAT, false,
            KILL_HOSTILE_MOB_10000, KILL_MOB_5000);

    public static final SkillNode KILL_ZOMBIE_500 = counter(
            "activity_kill_zombie_500", "Graveyard Patrol", Item.rottenFlesh, 3, -1,
            "Kill 500 zombies.",
            (p, w) -> SkillHandler.getPlayerData(p).zombiesKilled >= 500,
            "+2% melee damage.", SkillRewardActions.addMeleeDamage(0.02F), COMBAT, false,
            KILL_ZOMBIE_100);

    public static final SkillNode KILL_ZOMBIE_5000 = counter(
            "activity_kill_zombie_5000", "Graveyard Veteran", Item.rottenFlesh, 3, 5,
            "Kill 5,000 zombies.",
            (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).zombiesKilled) >= 5000,
            "+3% melee damage.", SkillRewardActions.addMeleeDamage(0.03F), COMBAT, false,
            KILL_ZOMBIE_1000, KILL_ZOMBIE_500);

    public static final SkillNode KILL_SKELETON_500 = counter(
            "activity_kill_skeleton_500", "Bonebreaker", Item.bone, 5, -1,
            "Kill 500 skeletons.",
            (p, w) -> SkillHandler.getPlayerData(p).skeletonsKilled >= 500,
            "+2% ranged damage.", SkillRewardActions.addRangedDamage(0.02F), COMBAT, false,
            KILL_SKELETON_100);

    public static final SkillNode KILL_SKELETON_5000 = counter(
            "activity_kill_skeleton_5000", "Bonebreaker Veteran", Item.bone, -2, 4,
            "Kill 5,000 skeletons.",
            (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).skeletonsKilled) >= 5000,
            "+3% ranged damage.", SkillRewardActions.addRangedDamage(0.03F), COMBAT, false,
            KILL_SKELETON_1000, KILL_SKELETON_500);

    public static final SkillNode KILL_SPIDER_500 = counter(
            "activity_kill_spider_500", "Web Sweeper", Item.spiderEye, -1, 4,
            "Kill 500 spiders.",
            (p, w) -> SkillHandler.getPlayerData(p).spidersKilled >= 500,
            "+2% mob drops.", SkillRewardActions.addMobLootChance(0.02F), COMBAT, false,
            KILL_SPIDER_100);

    public static final SkillNode KILL_SPIDER_1000 = counter(
            "activity_kill_spider_1000", "Webbreaker", Item.spiderEye, -1, 2,
            "Kill 1,000 spiders.",
            (p, w) -> SkillHandler.getPlayerData(p).spidersKilled >= 1000,
            "+3% mob drops.", SkillRewardActions.addMobLootChance(0.03F), COMBAT, false,
            KILL_SPIDER_500);

    public static final SkillNode KILL_SPIDER_5000 = counter(
            "activity_kill_spider_5000", "Arachnid Nemesis", Item.spiderEye, 6, 4,
            "Kill 5,000 spiders.",
            (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).spidersKilled) >= 5000,
            "+5% mob drops.", SkillRewardActions.addMobLootChance(0.05F), COMBAT, false,
            KILL_SPIDER_1000);

    public static final SkillNode KILL_WITCH_100 = counter(
            "activity_kill_witch_100", "Coven Breaker", BTWItems.witchWart, -1, 0,
            "Kill 100 witches.",
            (p, w) -> SkillHandler.getPlayerData(p).witchesKilled >= 100,
            "+10% brewing speed.", SkillRewardActions.addBrewingSpeed(0.10F), COMBAT, false,
            KILL_WITCH_30);

    public static final SkillNode KILL_WITCH_250 = counter(
            "activity_kill_witch_250", "Coven Nemesis", BTWItems.witchWart, 4, 5,
            "Kill 250 witches.",
            (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).witchesKilled) >= 250,
            "+15% brewing speed.", SkillRewardActions.addBrewingSpeed(0.15F), COMBAT, false,
            KILL_WITCH_100);

    public static final SkillNode KILL_SLIME_256 = counter(
            "activity_kill_slime_256", "Slime Sweeper", Item.slimeBall, 6, 3,
            "Kill 256 slimes.",
            (p, w) -> SkillHandler.getPlayerData(p).slimesKilled >= 256,
            "+5% shovel speed.", SkillRewardActions.addShovelSpeed(0.05F), COMBAT, false,
            KILL_SLIME_64);

    public static final SkillNode KILL_SLIME_1024 = counter(
            "activity_kill_slime_1024", "Slime Veteran", Item.slimeBall, 2, 5,
            "Kill 1,024 slimes.",
            (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).slimesKilled) >= 1024,
            "+10% shovel speed.", SkillRewardActions.addShovelSpeed(0.10F), COMBAT, false,
            KILL_SLIME_256);

    public static final SkillNode KILL_ENDERMAN_100 = counter(
            "activity_kill_enderman_100", "Rift Watcher", Item.enderPearl, 0, 5,
            "Kill 100 endermen.",
            (p, w) -> SkillHandler.getPlayerData(p).endermenKilled >= 100,
            "+5% XP gained.", SkillRewardActions.addXpGain(0.05F), COMBAT, false,
            KILL_ENDERMAN_50);

    public static final SkillNode KILL_ENDERMAN_250 = counter(
            "activity_kill_enderman_250", "Rift Veteran", Item.enderPearl, -1, 5,
            "Kill 250 endermen.",
            (p, w) -> com.itlesports.nightmaremode.util.EasyBalance.statCount(SkillHandler.getPlayerData(p).endermenKilled) >= 250,
            "+10% XP gained.", SkillRewardActions.addXpGain(0.10F), COMBAT, false,
            KILL_ENDERMAN_100);

    // post-dragon expedition milestones and optional resource stockpiles.

    public static final SkillNode ENTER_POST_DRAGON_ERA = deferred(counter(
            "post_dragon_era", "Dragonfall", Block.dragonEgg, 5, -2,
            "The Ender Dragon has been defeated in this world.",
            (player, world) -> NMUtils.getWorldProgress() >= NMFields.POSTDRAGON,
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), RITUAL, false),
            () -> NMSkillNodes.BRING_EYE_OF_ENDER_ECLIPSE);

    public static final SkillNode BRING_GRAVITITE_CHUNK_64 = deferred(bring(
            "bring_gravitite_chunk_64", "Weight of the World", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.GRAVITITE_CHUNK), 4, -6,
            "Bring 64 gravitite chunk.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.GRAVITITE_CHUNK, true, 64,
            "+3% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.030F), MINING, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_GRAVITITE_CHUNK_256 = deferred(bring(
            "bring_gravitite_chunk_256", "Unbroken Ground", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.GRAVITITE_CHUNK), 10, -2,
            "Bring 256 gravitite chunk.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.GRAVITITE_CHUNK, true, 256,
            "+5% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.050F), MINING, false),
            () -> NMSkillNodes.BRING_GRAVITITE_CHUNK_64);

    public static final SkillNode BRING_GRAVITITE_INGOT_8 = deferred(bring(
            "bring_gravitite_ingot_8", "Defying Gravity", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.GRAVITITE_INGOT), 5, -6,
            "Bring 8 gravitite ingot.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.GRAVITITE_INGOT, true, 8,
            "+3% movement speed.", SkillRewardActions.addMovementSpeed(0.030F), MINING, false),
            () -> NMSkillNodes.BRING_GRAVITITE_CHUNK_64);

    public static final SkillNode BRING_GRAVITITE_INGOT_32 = deferred(bring(
            "bring_gravitite_ingot_32", "Weightless Stride", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.GRAVITITE_INGOT), 10, 2,
            "Bring 32 gravitite ingot.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.GRAVITITE_INGOT, true, 32,
            "+3% movement speed.", SkillRewardActions.addMovementSpeed(0.030F), MINING, false),
            () -> NMSkillNodes.BRING_GRAVITITE_INGOT_8);

    public static final SkillNode BRING_SHADOW_DUST_64 = deferred(bring(
            "bring_shadow_dust_64", "In Shadow's Wake", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.SHADOW_DUST), 8, -1,
            "Bring 64 shadow dust.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.SHADOW_DUST, true, 64,
            "+3% melee damage.", SkillRewardActions.addMeleeDamage(0.030F), COMBAT, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_SHADOW_DUST_256 = deferred(bring(
            "bring_shadow_dust_256", "Midnight Reaper", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.SHADOW_DUST), -2, 7,
            "Bring 256 shadow dust.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.SHADOW_DUST, true, 256,
            "+5% melee damage.", SkillRewardActions.addMeleeDamage(0.050F), COMBAT, false),
            () -> NMSkillNodes.BRING_SHADOW_DUST_64);

    public static final SkillNode BRING_ENDER_BONE_32 = deferred(bring(
            "bring_ender_bone_32", "Beyond the Bow", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.ENDER_BONE), 8, 0,
            "Bring 32 ender bone.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.ENDER_BONE, true, 32,
            "+3% ranged damage.", SkillRewardActions.addRangedDamage(0.030F), COMBAT, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_ENDER_BONE_128 = deferred(bring(
            "bring_ender_bone_128", "Rift Marksman", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.ENDER_BONE), 2, 7,
            "Bring 128 ender bone.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.ENDER_BONE, true, 128,
            "+5% ranged damage.", SkillRewardActions.addRangedDamage(0.050F), COMBAT, false),
            () -> NMSkillNodes.BRING_ENDER_BONE_32);

    public static final SkillNode BRING_VERTEBRAE_16 = deferred(bring(
            "bring_vertebrae_16", "Spine of Steel", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.VERTEBRAE), 8, 1,
            "Bring 16 vertebrae.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.VERTEBRAE, true, 16,
            "+3% armor durability preservation chance.", SkillRewardActions.addArmorDurabilitySaveChance(0.030F), COMBAT, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_VERTEBRAE_64 = deferred(bring(
            "bring_vertebrae_64", "Unyielding Backbone", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.VERTEBRAE), 1, 7,
            "Bring 64 vertebrae.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.VERTEBRAE, true, 64,
            "+5% armor durability preservation chance.", SkillRewardActions.addArmorDurabilitySaveChance(0.050F), COMBAT, false),
            () -> NMSkillNodes.BRING_VERTEBRAE_16);

    public static final SkillNode BRING_BLACKWIDOW_GLAND_16 = deferred(bring(
            "bring_blackwidow_gland_16", "Widow's Alchemy", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.BLACKWIDOW_GLAND), 8, -3,
            "Bring 16 blackwidow gland.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.BLACKWIDOW_GLAND, true, 16,
            "+5% brewing speed.", SkillRewardActions.addBrewingSpeed(0.050F), COMBAT, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_BLACKWIDOW_GLAND_64 = deferred(bring(
            "bring_blackwidow_gland_64", "Venomous Mastery", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.BLACKWIDOW_GLAND), -4, 6,
            "Bring 64 blackwidow gland.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.BLACKWIDOW_GLAND, true, 64,
            "+10% brewing speed.", SkillRewardActions.addBrewingSpeed(0.100F), COMBAT, false),
            () -> NMSkillNodes.BRING_BLACKWIDOW_GLAND_16);

    public static final SkillNode BRING_DEADZONE_TEAR_8 = deferred(bring(
            "bring_deadzone_tear_8", "Tears of the Fallen", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.DEADZONE_TEAR), 6, 7,
            "Bring 8 deadzone tear.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.DEADZONE_TEAR, true, 8,
            "+5% XP gain.", SkillRewardActions.addXpGain(0.050F), COMBAT, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_DEADZONE_TEAR_32 = deferred(bring(
            "bring_deadzone_tear_32", "Lessons from the Dead", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.DEADZONE_TEAR), -4, 1,
            "Bring 32 deadzone tear.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.DEADZONE_TEAR, true, 32,
            "+10% XP gain.", SkillRewardActions.addXpGain(0.100F), COMBAT, false),
            () -> NMSkillNodes.BRING_DEADZONE_TEAR_8);

    public static final SkillNode BRING_VOID_POWDER_32 = deferred(bring(
            "bring_void_powder_32", "Hollow Excavation", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.VOID_POWDER), 8, 4,
            "Bring 32 void powder.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.VOID_POWDER, true, 32,
            "+3% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.030F), COMBAT, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_VOID_POWDER_128 = deferred(bring(
            "bring_void_powder_128", "Matter Unmade", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.VOID_POWDER), -4, 7,
            "Bring 128 void powder.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.VOID_POWDER, true, 128,
            "+5% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.050F), COMBAT, false),
            () -> NMSkillNodes.BRING_VOID_POWDER_32);

    public static final SkillNode BRING_DISPLACED_PEARL_8 = deferred(bring(
            "bring_displaced_pearl_8", "A Step Between", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.DISPLACED_PEARL), 8, 3,
            "Bring 8 displaced pearl.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.DISPLACED_PEARL, true, 8,
            "+2% movement speed.", SkillRewardActions.addMovementSpeed(0.020F), COMBAT, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_DISPLACED_PEARL_32 = deferred(bring(
            "bring_displaced_pearl_32", "Beyond the Horizon", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.DISPLACED_PEARL), -4, 4,
            "Bring 32 displaced pearl.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.DISPLACED_PEARL, true, 32,
            "+3% movement speed.", SkillRewardActions.addMovementSpeed(0.030F), COMBAT, false),
            () -> NMSkillNodes.BRING_DISPLACED_PEARL_8);

    public static final SkillNode BRING_SOLAR_QUARTZ_CHUNK_64 = deferred(bring(
            "bring_solar_quartz_chunk_64", "Kindling the Sun", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.SOLAR_QUARTZ_CHUNK), 6, -6,
            "Bring 64 solar quartz chunk.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.SOLAR_QUARTZ_CHUNK, true, 64,
            "+3% kiln speed.", SkillRewardActions.addKilnSpeed(0.030F), MINING, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_SOLAR_QUARTZ_CHUNK_256 = deferred(bring(
            "bring_solar_quartz_chunk_256", "Sunfire Kilns", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.SOLAR_QUARTZ_CHUNK), 10, 1,
            "Bring 256 solar quartz chunk.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.SOLAR_QUARTZ_CHUNK, true, 256,
            "+5% kiln speed.", SkillRewardActions.addKilnSpeed(0.050F), MINING, false),
            () -> NMSkillNodes.BRING_SOLAR_QUARTZ_CHUNK_64);

    public static final SkillNode BRING_SOLAR_QUARTZ_INGOT_8 = deferred(bring(
            "bring_solar_quartz_ingot_8", "Walking Through Fire", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.SOLAR_QUARTZ_INGOT), 7, -6,
            "Bring 8 solar quartz ingot.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.SOLAR_QUARTZ_INGOT, true, 8,
            "+5% heat damage reduction.", SkillRewardActions.addHeatDamageReduction(0.050F), MINING, false),
            () -> NMSkillNodes.BRING_SOLAR_QUARTZ_CHUNK_64);

    public static final SkillNode BRING_SOLAR_QUARTZ_INGOT_32 = deferred(bring(
            "bring_solar_quartz_ingot_32", "Unscorched", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.SOLAR_QUARTZ_INGOT), 10, -1,
            "Bring 32 solar quartz ingot.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.SOLAR_QUARTZ_INGOT, true, 32,
            "+5% heat damage reduction.", SkillRewardActions.addHeatDamageReduction(0.050F), MINING, false),
            () -> NMSkillNodes.BRING_SOLAR_QUARTZ_INGOT_8);

    public static final SkillNode BRING_CHARRED_STRING_64 = deferred(bring(
            "bring_charred_string_64", "Threads of War", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.CHARRED_STRING), 8, 6,
            "Bring 64 charred string.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.CHARRED_STRING, true, 64,
            "+3% ranged damage.", SkillRewardActions.addRangedDamage(0.030F), COMBAT, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_CHARRED_STRING_256 = deferred(bring(
            "bring_charred_string_256", "Flamebound Archer", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.CHARRED_STRING), -1, 7,
            "Bring 256 charred string.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.CHARRED_STRING, true, 256,
            "+5% ranged damage.", SkillRewardActions.addRangedDamage(0.050F), COMBAT, false),
            () -> NMSkillNodes.BRING_CHARRED_STRING_64);

    public static final SkillNode BRING_CINDER_BONE_32 = deferred(bring(
            "bring_cinder_bone_32", "Cinderfury", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.CINDER_BONE), 8, 5,
            "Bring 32 cinder bone.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.CINDER_BONE, true, 32,
            "+3% melee damage.", SkillRewardActions.addMeleeDamage(0.030F), COMBAT, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_CINDER_BONE_128 = deferred(bring(
            "bring_cinder_bone_128", "Inferno Veteran", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.CINDER_BONE), -4, 3,
            "Bring 128 cinder bone.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.CINDER_BONE, true, 128,
            "+5% melee damage.", SkillRewardActions.addMeleeDamage(0.050F), COMBAT, false),
            () -> NMSkillNodes.BRING_CINDER_BONE_32);

    public static final SkillNode BRING_DESICCATED_FLESH_64 = deferred(bring(
            "bring_desiccated_flesh_64", "Preserved by the Sands", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.DESICCATED_FLESH), 10, -1,
            "Bring 64 desiccated flesh.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.DESICCATED_FLESH, true, 64,
            "Food spoils 5% slower.", SkillRewardActions.multiplyFoodSpoilageRate(0.950F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_DESICCATED_FLESH_256 = deferred(bring(
            "bring_desiccated_flesh_256", "Timeless Provisions", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.DESICCATED_FLESH), 10, 1,
            "Bring 256 desiccated flesh.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.DESICCATED_FLESH, true, 256,
            "Food spoils another 10% slower.", SkillRewardActions.multiplyFoodSpoilageRate(0.900F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_DESICCATED_FLESH_64);

    public static final SkillNode BRING_LUMINOUS_INK_SAC_16 = deferred(bring(
            "bring_luminous_ink_sac_16", "Light Beneath the Waves", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.LUMINOUS_INK_SAC), 7, 7,
            "Bring 16 luminous ink sac.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.LUMINOUS_INK_SAC, true, 16,
            "+3% rare-fish chance.", SkillRewardActions.addRareFishChance(0.030F), COMBAT, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_LUMINOUS_INK_SAC_64 = deferred(bring(
            "bring_luminous_ink_sac_64", "Treasures of the Deep", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.LUMINOUS_INK_SAC), -4, 5,
            "Bring 64 luminous ink sac.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.LUMINOUS_INK_SAC, true, 64,
            "+5% rare-fish chance.", SkillRewardActions.addRareFishChance(0.050F), COMBAT, false),
            () -> NMSkillNodes.BRING_LUMINOUS_INK_SAC_16);

    public static final SkillNode BRING_HALO_TEAR_8 = deferred(bring(
            "bring_halo_tear_8", "Heaven's Bargain", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.HALO_TEAR), 5, 7,
            "Bring 8 halo tear.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.HALO_TEAR, true, 8,
            "3% lower enchanting costs.", SkillRewardActions.addEnchantCostReduction(0.030F), COMBAT, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_HALO_TEAR_32 = deferred(bring(
            "bring_halo_tear_32", "Grace at a Price", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.HALO_TEAR), 3, 7,
            "Bring 32 halo tear.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.HALO_TEAR, true, 32,
            "5% lower enchanting costs.", SkillRewardActions.addEnchantCostReduction(0.050F), COMBAT, false),
            () -> NMSkillNodes.BRING_HALO_TEAR_8);

    public static final SkillNode BRING_ANGEL_BREATH_8 = deferred(bring(
            "bring_angel_breath_8", "Borrowed Breath", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.ANGEL_BREATH), 8, 7,
            "Bring 8 angel breath.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.ANGEL_BREATH, true, 8,
            "+5% oxygen loss reduction.", SkillRewardActions.addOxygenLossReduction(0.050F), COMBAT, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_ABYSS_CHUNK_64 = deferred(bring(
            "bring_abyss_chunk_64", "Pressure Makes Progress", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.ABYSS_CHUNK), 8, -6,
            "Bring 64 abyss chunk.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.ABYSS_CHUNK, true, 64,
            "+3% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.030F), MINING, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_ABYSS_CHUNK_256 = deferred(bring(
            "bring_abyss_chunk_256", "Depths of Industry", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.ABYSS_CHUNK), 10, 0,
            "Bring 256 abyss chunk.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.ABYSS_CHUNK, true, 256,
            "+5% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.050F), MINING, false),
            () -> NMSkillNodes.BRING_ABYSS_CHUNK_64);

    public static final SkillNode BRING_ABYSS_INGOT_8 = deferred(bring(
            "bring_abyss_ingot_8", "A Longer Dive", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.ABYSS_INGOT), 9, -6,
            "Bring 8 abyss ingot.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.ABYSS_INGOT, true, 8,
            "+5% oxygen loss reduction.", SkillRewardActions.addOxygenLossReduction(0.050F), MINING, false),
            () -> NMSkillNodes.BRING_ABYSS_CHUNK_64);

    public static final SkillNode BRING_ABYSS_INGOT_32 = deferred(bring(
            "bring_abyss_ingot_32", "Breath of the Depths", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.ABYSS_INGOT), 10, 8,
            "Bring 32 abyss ingot.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.ABYSS_INGOT, true, 32,
            "+5% oxygen loss reduction.", SkillRewardActions.addOxygenLossReduction(0.050F), MINING, false),
            () -> NMSkillNodes.BRING_ABYSS_INGOT_8);

    public static final SkillNode BRING_COBALT_INGOT_8 = deferred(bring(
            "bring_cobalt_ingot_8", "Blue Precipitate", NMItems.cobaltIngot, -1, 6,
            "Bring 8 cobalt ingots.", NMItems.cobaltIngot.itemID, 0, false, 8,
            "Unlocks the Cobalt Plate hand-in.", (player, world) -> {}, MINING, false),
            () -> NMSkillNodes.BRING_BREW_POWDER_8);

    public static final SkillNode BRING_COBALT_PLATE_8 = bring(
            "bring_cobalt_plate_8", "Magnetic Workshop", NMItems.cobaltPlate, -2, 6,
            "Bring 8 cobalt plates.", NMItems.cobaltPlate.itemID, 0, false, 8,
            "Unlocks cobalt tools, armor and Deep-Core Extractors.", (player, world) -> {}, MINING, false, BRING_COBALT_INGOT_8);

    public static final SkillNode BRING_REINFORCED_GEARBOX_4 = deferred(bring(
            "bring_reinforced_gearbox_4", "Heavy Transmission", NMBlocks.reinforcedGearBox, -3, 3,
            "Bring 4 reinforced gearboxes.", NMBlocks.reinforcedGearBox.blockID, 0, false, 4,
            "+2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_GEARBOX_8,
            () -> NMSkillNodes.BRING_CORESTEEL_PLATE_8,
            () -> NMSkillNodes.BRING_COBALT_INGOT_8);

    public static final SkillNode BRING_PLATINUM_MILLSTONE_1 = deferred(bring(
            "bring_platinum_millstone_1", "The Final Grind", NMBlocks.platinumMillstone, -3, 4,
            "Bring 1 platinum millstone.", NMBlocks.platinumMillstone.blockID, 0, false, 1,
            "+5% millstone processing speed.", SkillRewardActions.addMillstoneSpeed(0.05F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_MILLSTONE_1,
            () -> NMSkillNodes.BRING_PLATINUM_INGOT_8);

    public static final SkillNode BRING_TIER2_EXTRACTOR_2 = deferred(bring(
            "bring_tier2_extractor_2", "Core Sampling", NMBlocks.deepCoreExtractor, -3, 6,
            "Bring 2 deep-core extractors of any type.", NMBlocks.deepCoreExtractor.blockID, 0, false, 2,
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), MINING, false),
            () -> NMSkillNodes.BRING_COBALT_PLATE_8,
            () -> NMSkillNodes.BRING_GEARBOX_8);

    public static final SkillNode BRING_GRAPHITE_BLOCK_4 = deferred(bring(
            "bring_graphite_block_4", "Carbon Reserve", NMBlocks.graphiteBlock, 0, 6,
            "Bring 4 blocks of graphite.", NMBlocks.graphiteBlock.blockID, 0, false, 4,
            "+2% hammer durability preservation.", SkillRewardActions.addHammerDurabilitySaveChance(0.02F), MINING, false),
            () -> NMSkillNodes.BRING_COAL_DUST_64,
            () -> NMSkillNodes.BRING_BREW_POWDER_8);

    public static final SkillNode BRING_VULCANITE_INGOT_8 = deferred(bring(
            "bring_vulcanite_ingot_8", "Caldera Foundry", NMItems.vulcaniteIngot, -1, -5,
            "Bring 8 vulcanite ingots.", NMItems.vulcaniteIngot.itemID, 0, false, 8,
            "2% less heat damage.", SkillRewardActions.addHeatDamageReduction(0.02F), MINING, false),
            () -> NMSkillNodes.BRING_TUNGSTEN_PLATE_8);

    public static final SkillNode BRING_BOREALITE_INGOT_8 = deferred(bring(
            "bring_borealite_ingot_8", "Frostpeak Foundry", NMItems.borealiteIngot, 0, -5,
            "Bring 8 borealite ingots.", NMItems.borealiteIngot.itemID, 0, false, 8,
            "+2% armor durability preservation.", SkillRewardActions.addArmorDurabilitySaveChance(0.02F), MINING, false),
            () -> NMSkillNodes.BRING_TUNGSTEN_PLATE_8);

    public static final SkillNode BRING_LINED_HOOD_1 = deferred(bring(
            "bring_lined_hood_1", "Thermal Resilience I", NMItems.linedHelmet, 9, -5,
            "Bring 1 undamaged wool-lined hood.", NMItems.linedHelmet.itemID, 0, true, 1,
            "20% slower temperature drift toward extremes.", SkillRewardActions.thermalResilience(20), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_WOOL_KNIT_16,
            () -> NMSkillNodes.BRING_LEATHER_16,
            () -> NMSkillNodes.TAME_ANIMAL_8);

    public static final SkillNode BRING_THERMAL_BALM_6 = deferred(bring(
            "bring_thermal_balm_6", "Thermal Resilience II", NMItems.thermalBalm, 9, -4,
            "Bring 6 thermal balm.", NMItems.thermalBalm.itemID, 0, false, 6,
            "40% slower temperature drift toward extremes (total).", SkillRewardActions.thermalResilience(40), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_LINED_HOOD_1,
            () -> NMSkillNodes.BRING_BREW_POWDER_8);

    public static final SkillNode BRING_CAUSTIC_TEAR_8 = deferred(bring(
            "bring_caustic_tear_8", "Corrosive Insight", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.CAUSTIC_TEAR), 8, 2,
            "Bring 8 caustic tear.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.CAUSTIC_TEAR, true, 8,
            "+5% brewing speed.", SkillRewardActions.addBrewingSpeed(0.050F), COMBAT, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_CAUSTIC_TEAR_32 = deferred(bring(
            "bring_caustic_tear_32", "Alchemist of the Abyss", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.CAUSTIC_TEAR), -4, 2,
            "Bring 32 caustic tear.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.CAUSTIC_TEAR, true, 32,
            "+10% brewing speed.", SkillRewardActions.addBrewingSpeed(0.100F), COMBAT, false),
            () -> NMSkillNodes.BRING_CAUSTIC_TEAR_8);

    public static final SkillNode BRING_ACID_INK_SAC_32 = deferred(bring(
            "bring_acid_ink_sac_32", "Spoils of the Deep", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.ACID_INK_SAC), 8, -2,
            "Bring 32 acid ink sac.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.ACID_INK_SAC, true, 32,
            "+3% bonus mob loot chance.", SkillRewardActions.addMobLootChance(0.030F), COMBAT, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_CRYOLITE_CHUNK_64 = deferred(bring(
            "bring_cryolite_chunk_64", "Breaking the Ice", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.CRYOLITE_CHUNK), 10, -6,
            "Bring 64 cryolite chunk.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.CRYOLITE_CHUNK, true, 64,
            "+5% shovel speed.", SkillRewardActions.addShovelSpeed(0.050F), MINING, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_CRYOLITE_CHUNK_256 = deferred(bring(
            "bring_cryolite_chunk_256", "Glacial Excavator", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.CRYOLITE_CHUNK), 10, 4,
            "Bring 256 cryolite chunk.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.CRYOLITE_CHUNK, true, 256,
            "+10% shovel speed.", SkillRewardActions.addShovelSpeed(0.100F), MINING, false),
            () -> NMSkillNodes.BRING_CRYOLITE_CHUNK_64);

    public static final SkillNode BRING_CRYOLITE_INGOT_8 = deferred(bring(
            "bring_cryolite_ingot_8", "Winter's Aegis", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.CRYOLITE_INGOT), 10, -5,
            "Bring 8 cryolite ingot.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.CRYOLITE_INGOT, true, 8,
            "+3% armor durability preservation chance.", SkillRewardActions.addArmorDurabilitySaveChance(0.030F), MINING, false),
            () -> NMSkillNodes.BRING_CRYOLITE_CHUNK_64);

    public static final SkillNode BRING_CRYOLITE_INGOT_32 = deferred(bring(
            "bring_cryolite_ingot_32", "Armor of Stillness", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.CRYOLITE_INGOT), 10, 6,
            "Bring 32 cryolite ingot.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.CRYOLITE_INGOT, true, 32,
            "+5% armor durability preservation chance.", SkillRewardActions.addArmorDurabilitySaveChance(0.050F), MINING, false),
            () -> NMSkillNodes.BRING_CRYOLITE_INGOT_8);

    public static final SkillNode BRING_FROZEN_BONE_32 = deferred(bring(
            "bring_frozen_bone_32", "Cold Precision", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.FROZEN_BONE), 4, 7,
            "Bring 32 frozen bone.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.FROZEN_BONE, true, 32,
            "+3% ranged damage.", SkillRewardActions.addRangedDamage(0.030F), COMBAT, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_FROZEN_BONE_128 = deferred(bring(
            "bring_frozen_bone_128", "Winter's Arrow", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.FROZEN_BONE), 0, 7,
            "Bring 128 frozen bone.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.FROZEN_BONE, true, 128,
            "+5% ranged damage.", SkillRewardActions.addRangedDamage(0.050F), COMBAT, false),
            () -> NMSkillNodes.BRING_FROZEN_BONE_32);

    public static final SkillNode BRING_FROZEN_FLESH_64 = deferred(bring(
            "bring_frozen_flesh_64", "Cold Storage", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.FROZEN_FLESH), 10, 0,
            "Bring 64 frozen flesh.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.FROZEN_FLESH, true, 64,
            "Food spoils 5% slower.", SkillRewardActions.multiplyFoodSpoilageRate(0.950F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_FROZEN_FLESH_256 = deferred(bring(
            "bring_frozen_flesh_256", "Lasting Provisions", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.FROZEN_FLESH), 10, 2,
            "Bring 256 frozen flesh.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.FROZEN_FLESH, true, 256,
            "Food spoils another 10% slower.", SkillRewardActions.multiplyFoodSpoilageRate(0.900F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_FROZEN_FLESH_64);

    public static final SkillNode BRING_AETHER_CHUNK_32 = deferred(bring(
            "bring_aether_chunk_32", "Cloudwalker", NMItems.aetherChunk, 10, -4,
            "Bring 32 aether chunk.", NMItems.aetherChunk.itemID, 0, false, 32,
            "+3% movement speed.", SkillRewardActions.addMovementSpeed(0.030F), MINING, false),
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    public static final SkillNode BRING_AETHER_CHUNK_128 = deferred(bring(
            "bring_aether_chunk_128", "Skybound Stride", NMItems.aetherChunk, 10, 3,
            "Bring 128 aether chunk.", NMItems.aetherChunk.itemID, 0, false, 128,
            "+3% movement speed.", SkillRewardActions.addMovementSpeed(0.030F), MINING, false),
            () -> NMSkillNodes.BRING_AETHER_CHUNK_32);

    public static final SkillNode BRING_AETHER_INGOT_8 = deferred(bring(
            "bring_aether_ingot_8", "Heaven's Arrow", NMItems.aetherIngot, 10, -3,
            "Bring 8 aether ingot.", NMItems.aetherIngot.itemID, 0, false, 8,
            "+3% ranged damage.", SkillRewardActions.addRangedDamage(0.030F), MINING, false),
            () -> NMSkillNodes.BRING_AETHER_CHUNK_32);

    public static final SkillNode BRING_AETHER_INGOT_32 = deferred(bring(
            "bring_aether_ingot_32", "Celestial Marksman", NMItems.aetherIngot, 10, 5,
            "Bring 32 aether ingot.", NMItems.aetherIngot.itemID, 0, false, 32,
            "+5% ranged damage.", SkillRewardActions.addRangedDamage(0.050F), MINING, false),
            () -> NMSkillNodes.BRING_AETHER_INGOT_8);

    public static final SkillNode BRING_NETHER_STAR_1 = deferred(bring(
            "bring_nether_star_1", "A Star Is Offered", Item.netherStar, 6, -2,
            "Bring 1 nether star.", Item.netherStar.itemID, 0, false, 1,
            "10% to all positive stats.",
                combine(
                        SkillRewardActions.addXpGain(0.1F),
                        SkillRewardActions.addArmorDurabilitySaveChance(0.1F),
                        SkillRewardActions.addBlazeRodDropChance(0.1F),
                        SkillRewardActions.addBlockBreakSpeed(0.1F),
                        SkillRewardActions.addBrewingSpeed(0.1F),
                        SkillRewardActions.addCisternSpeed(0.1F),
                        SkillRewardActions.addClayCookTimeReduction(3600),
                        SkillRewardActions.addCrystalDropChance(0.1f),
                        SkillRewardActions.addDoubleNickelRockChance(0.1f),
                        SkillRewardActions.addKilnSpeed(0.1f),
                        SkillRewardActions.addCarcassHarvestSpeed(0.1f),
                        SkillRewardActions.addIronPileChance(0.1f),
                        SkillRewardActions.addHempSeedChance(0.1f),
                        SkillRewardActions.addHeatDamageReduction(0.1f),
                        SkillRewardActions.addMobLootChance(0.1f),
                        SkillRewardActions.addOxygenLossReduction(0.1f),
                        SkillRewardActions.addMachineSpeed(0.1f),
                        SkillRewardActions.addMovementSpeed(0.1f),
                        SkillRewardActions.addRangedDamage(0.1f),
                        SkillRewardActions.addShovelSpeed(0.1f),
                        SkillRewardActions.addRareFishChance(0.1f),
                        SkillRewardActions.addTallGrassPlantFiberChance(0.1f),
                        SkillRewardActions.addTwigDropChance(0.1f),
                        SkillRewardActions.multiplyFoodSpoilageRate(0.9f),
                        SkillRewardActions.slowVillagerStarvationGlobally(0.9f),
                        SkillRewardActions.addDeathItemLossChance(-0.1f),
                        SkillRewardActions.addEnchantCostReduction(0.1F)
                ), RITUAL, true),
            () -> NMSkillNodes.BRING_NETHERRACK_TIER_THREE_1024);

    public static final SkillNode BRING_NETHER_STAR_8 = deferred(bring(
            "bring_nether_star_8", "Constellation of Knowledge", Item.netherStar, 6, -1,
            "Bring 8 nether star.", Item.netherStar.itemID, 0, false, 8,
            "+10% XP gain and 5% lower enchanting costs.", combine(SkillRewardActions.addXpGain(0.100F), SkillRewardActions.addEnchantCostReduction(0.050F)), RITUAL, false),
            () -> NMSkillNodes.BRING_NETHER_STAR_1);

    public static final SkillNode BRING_NETHER_STAR_16 = deferred(bring(
            "bring_nether_star_16", "Wisdom of the Stars", Item.netherStar, 6, 2,
            "Bring 16 nether star.", Item.netherStar.itemID, 0, false, 16,
            "+10% XP gain.", SkillRewardActions.addXpGain(0.100F), RITUAL, false),
            () -> NMSkillNodes.BRING_NETHER_STAR_8);

    public static final SkillNode BRING_WITHER_SOUL_1 = deferred(bring(
            "bring_wither_soul_1", "Soul of a Slayer", NMItems.witherSoul, 0, 6,
            "Bring 1 wither soul.", NMItems.witherSoul.itemID, 0, false, 1,
            "+5% melee damage and +5% ranged damage.", combine(SkillRewardActions.addMeleeDamage(0.050F), SkillRewardActions.addRangedDamage(0.050F)), COMBAT, false),
            () -> NMSkillNodes.BRING_NETHERRACK_TIER_THREE_1024);

    public static final SkillNode BRING_WITHER_SOUL_4 = deferred(bring(
            "bring_wither_soul_4", "Spoils of Oblivion", NMItems.witherSoul, -2, 6,
            "Bring 4 wither soul.", NMItems.witherSoul.itemID, 0, false, 4,
            "+5% bonus mob loot chance.", SkillRewardActions.addMobLootChance(0.050F), COMBAT, false),
            () -> NMSkillNodes.BRING_WITHER_SOUL_1);

    public static final SkillNode BRING_WITHER_SOUL_16 = deferred(bring(
            "bring_wither_soul_16", "Harvest of the Damned", NMItems.witherSoul, -3, 7,
            "Bring 16 wither soul.", NMItems.witherSoul.itemID, 0, false, 16,
            "+5% bonus mob loot chance.", SkillRewardActions.addMobLootChance(0.050F), COMBAT, false),
            () -> NMSkillNodes.BRING_WITHER_SOUL_4);

    public static final SkillNode BRING_ENDSTONE_64 = deferred(bring(
            "bring_endstone_64", "Beyond the Last Horizon", Block.whiteStone, -5, 0,
            "Bring 64 endstone.", Block.whiteStone.blockID, 0, false, 64,
            "+3% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.030F), MINING, false),
            () -> NMSkillNodes.ENTER_POST_DRAGON_ERA);

    public static final SkillNode BRING_ENDSTONE_256 = deferred(bring(
            "bring_endstone_256", "Carving the End", Block.whiteStone, -5, -1,
            "Bring 256 endstone.", Block.whiteStone.blockID, 0, false, 256,
            "+5% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.050F), MINING, false),
            () -> NMSkillNodes.BRING_ENDSTONE_64);

    public static final SkillNode BRING_CRUDE_OBSIDIAN_64 = deferred(bring(
            "bring_crude_obsidian_64", "Hammer of the Deep", new ItemStack(Block.obsidian, 1, 1), -5, -5,
            "Bring 64 crude obsidian.", Block.obsidian.blockID, 1, true, 64,
            "+3% hammer durability preservation chance.", SkillRewardActions.addHammerDurabilitySaveChance(0.030F), MINING, false),
            () -> NMSkillNodes.ENTER_POST_DRAGON_ERA,
            () -> NMSkillNodes.BRING_CRUDE_OBSIDIAN_16);

    public static final SkillNode BRING_OBSIDIAN_BLOCK_16 = deferred(bring(
            "bring_obsidian_block_16", "An Unbroken Guard", new ItemStack(Block.obsidian, 1, 0), -5, -6,
            "Bring 16 obsidian block.", Block.obsidian.blockID, 0, true, 16,
            "+3% armor durability preservation chance.", SkillRewardActions.addArmorDurabilitySaveChance(0.030F), MINING, false),
            () -> NMSkillNodes.ENTER_POST_DRAGON_ERA,
            () -> NMSkillNodes.BRING_OBSIDIAN_BRICK_16);

    public static final SkillNode BRING_OBSIDIAN_BLOCK_128 = deferred(bring(
            "bring_obsidian_block_128", "Fortress Within", new ItemStack(Block.obsidian, 1, 0), -4, -6,
            "Bring 128 obsidian block.", Block.obsidian.blockID, 0, true, 128,
            "+5% armor durability preservation chance.", SkillRewardActions.addArmorDurabilitySaveChance(0.050F), MINING, false),
            () -> NMSkillNodes.BRING_OBSIDIAN_BLOCK_16);

    public static final SkillNode BRING_MOSSY_COBBLESTONE_32 = deferred(bring(
            "bring_mossy_cobblestone_32", "Lessons in the Ruins", Block.cobblestoneMossy, 5, -4,
            "Bring 32 mossy cobblestone.", Block.cobblestoneMossy.blockID, 0, false, 32,
            "+3% XP gain.", SkillRewardActions.addXpGain(0.030F), KNOWLEDGE, false),
            () -> NMSkillNodes.ENTER_POST_DRAGON_ERA);

    public static final SkillNode BRING_MOSSY_COBBLESTONE_128 = deferred(bring(
            "bring_mossy_cobblestone_128", "Relics Reclaimed", Block.cobblestoneMossy, 8, -2,
            "Bring 128 mossy cobblestone.", Block.cobblestoneMossy.blockID, 0, false, 128,
            "+3% bonus mob loot chance.", SkillRewardActions.addMobLootChance(0.030F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_MOSSY_COBBLESTONE_32);

    public static final SkillNode BRING_MOSSY_STONE_BRICKS_32 = deferred(bring(
            "bring_mossy_stone_bricks_32", "Alchemy in the Ruins", new ItemStack(Block.stoneBrick, 1, 1), 8, -4,
            "Bring 32 mossy stone bricks.", Block.stoneBrick.blockID, 1, true, 32,
            "+3% brewing speed.", SkillRewardActions.addBrewingSpeed(0.030F), KNOWLEDGE, false),
            () -> NMSkillNodes.ENTER_POST_DRAGON_ERA,
            () -> NMSkillNodes.BRING_MOSSY_COBBLESTONE_32);

    public static final SkillNode BRING_CRACKED_STONE_BRICKS_32 = deferred(bring(
            "bring_cracked_stone_bricks_32", "Breaking Old Foundations", new ItemStack(Block.stoneBrick, 1, 2), 6, -4,
            "Bring 32 cracked stone bricks.", Block.stoneBrick.blockID, 2, true, 32,
            "+3% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.030F), KNOWLEDGE, false),
            () -> NMSkillNodes.ENTER_POST_DRAGON_ERA,
            () -> NMSkillNodes.BRING_MOSSY_COBBLESTONE_32);

    public static final SkillNode BRING_MERCURY_POWDER_32 = deferred(bring(
            "bring_mercury_powder_32", "Quicksilver Precision", NMItems.mercuryPowder, -5, -4,
            "Bring 32 mercury powder.", NMItems.mercuryPowder.itemID, 0, false, 32,
            "+3% machine processing speed.", SkillRewardActions.addMachineSpeed(0.030F), MINING, false),
            () -> NMSkillNodes.BRING_RAW_MERCURY_16);

    public static final SkillNode BRING_MERCURY_POWDER_128 = deferred(bring(
            "bring_mercury_powder_128", "Industry in Motion", NMItems.mercuryPowder, 10, 7,
            "Bring 128 mercury powder.", NMItems.mercuryPowder.itemID, 0, false, 128,
            "+5% machine processing speed.", SkillRewardActions.addMachineSpeed(0.050F), MINING, false),
            () -> NMSkillNodes.BRING_MERCURY_POWDER_32);

    public static final SkillNode BRING_ENDSTONE_POWDER_64 = deferred(bring(
            "bring_endstone_powder_64", "Ashes of Another World", NMItems.endstonePowder, -5, -2,
            "Bring 64 endstone powder.", NMItems.endstonePowder.itemID, 0, false, 64,
            "+3% kiln speed. +20% millstone processing speed.", combine(SkillRewardActions.addKilnSpeed(0.030F), SkillRewardActions.addMillstoneSpeed(0.20F)), MINING, false),
            () -> NMSkillNodes.BRING_ENDSTONE_64);

    public static final SkillNode BRING_ENDSTONE_CLAY_32 = deferred(bring(
            "bring_endstone_clay_32", "Clay Beyond Creation", NMItems.endstoneClay, 3, -6,
            "Bring 32 endstone clay.", NMItems.endstoneClay.itemID, 0, false, 32,
            "+3% cistern processing speed.", SkillRewardActions.addCisternSpeed(0.030F), MINING, false),
            () -> NMSkillNodes.BRING_ENDSTONE_POWDER_64,
            () -> NMSkillNodes.BRING_PALE_ROOT_RESIN_8);

    public static final SkillNode BRING_PHASE_CELL_2 = deferred(bring(
            "bring_phase_cell_2", "A World Connected", NMItems.phaseCell, 8, -1,
            "Bring 2 phase cells.", NMItems.phaseCell.itemID, 0, false, 2,
            "+5% machine processing speed.", SkillRewardActions.addMachineSpeed(0.050F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_PHASE_STEEL_8,
            () -> NMSkillNodes.BRING_ENDER_CRYSTAL_16,
            () -> NMSkillNodes.BRING_ENDER_SHELL_16,
            () -> NMSkillNodes.BRING_MERCURY_AMALGAM_8,
            () -> NMSkillNodes.BRING_PALE_ROOT_RESIN_8);

    public static final SkillNode BRING_END_HARVEST_ESSENCE_1 = deferred(bring(
            "bring_end_harvest_essence_1", "Harvest Beyond the Dragon", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.END_HARVEST_ESSENCE), 6, 0,
            "Bring 1 Essence of The End.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.END_HARVEST_ESSENCE, true, 1,
            "+5% XP gain.", SkillRewardActions.addXpGain(0.050F), RITUAL, false),
            () -> NMSkillNodes.BRING_ENDSTONE_64,
            () -> NMSkillNodes.BRING_MERCURY_POWDER_32,
            () -> NMSkillNodes.BRING_ENDER_DUST_16,
            () -> NMSkillNodes.BRING_ENDER_SHELL_POWDER_16,
            () -> NMSkillNodes.BRING_PALE_ROOT_RESIN_8,
            () -> NMSkillNodes.BRING_MOSSY_COBBLESTONE_32,
            () -> NMSkillNodes.BRING_MOSSY_STONE_BRICKS_32,
            () -> NMSkillNodes.BRING_CRACKED_STONE_BRICKS_32);

    public static final SkillNode BRING_PHASE_ATTUNEMENT_ESSENCE_1 = deferred(bring(
            "bring_phase_attunement_essence_1", "Distance Is a Suggestion", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.PHASE_ATTUNEMENT_ESSENCE), 6, 1,
            "Bring 1 Essence of Teleportation.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.PHASE_ATTUNEMENT_ESSENCE, true, 1,
            "+3% movement speed.", SkillRewardActions.addMovementSpeed(0.030F), RITUAL, false),
            () -> NMSkillNodes.BRING_END_HARVEST_ESSENCE_1,
            () -> NMSkillNodes.BRING_PHASE_CELL_2,
            () -> NMSkillNodes.BRING_PHASE_STEEL_PLATE_8,
            () -> NMSkillNodes.BRING_ENDER_MECHANISM_4,
            () -> NMSkillNodes.BRING_SEALED_QUICKSILVER_PLATE_4);

    public static final SkillNode BRING_DEADZONE_ESSENCE_1 = deferred(bring(
            "bring_deadzone_essence_1", "Echoes of Extinction", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.DEADZONE_ESSENCE), 6, 3,
            "Bring 1 Essence of the Deadzone.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.DEADZONE_ESSENCE, true, 1,
            "+8% melee damage and +5% armor durability preservation chance.", combine(SkillRewardActions.addMeleeDamage(0.080F), SkillRewardActions.addArmorDurabilitySaveChance(0.050F)), RITUAL, false),
            () -> NMSkillNodes.BRING_GRAVITITE_INGOT_8,
            () -> NMSkillNodes.BRING_SHADOW_DUST_64,
            () -> NMSkillNodes.BRING_ENDER_BONE_32,
            () -> NMSkillNodes.BRING_VERTEBRAE_16,
            () -> NMSkillNodes.BRING_BLACKWIDOW_GLAND_16,
            () -> NMSkillNodes.BRING_DEADZONE_TEAR_8,
            () -> NMSkillNodes.BRING_VOID_POWDER_32,
            () -> NMSkillNodes.BRING_DISPLACED_PEARL_8);

    public static final SkillNode BRING_SOLAR_ESSENCE_1 = deferred(bring(
            "bring_solar_essence_1", "The Sun Within", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.SOLAR_ESSENCE), 6, 4,
            "Bring 1 Essence of Scorching.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.SOLAR_ESSENCE, true, 1,
            "+10% heat damage reduction and +5% kiln speed.", combine(SkillRewardActions.addHeatDamageReduction(0.100F), SkillRewardActions.addKilnSpeed(0.050F)), RITUAL, false),
            () -> NMSkillNodes.BRING_SOLAR_QUARTZ_INGOT_8,
            () -> NMSkillNodes.BRING_CHARRED_STRING_64,
            () -> NMSkillNodes.BRING_CINDER_BONE_32,
            () -> NMSkillNodes.BRING_DESICCATED_FLESH_64,
            () -> NMSkillNodes.BRING_DARKSUN_FRAGMENT_16);

    public static final SkillNode BRING_VOID_ESSENCE_1 = deferred(bring(
            "bring_void_essence_1", "Embracing the Emptiness", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.VOID_ESSENCE), 6, 5,
            "Bring 1 Essence of the Void.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.VOID_ESSENCE, true, 1,
            "+5% movement speed and +5% ranged damage.", combine(SkillRewardActions.addMovementSpeed(0.050F), SkillRewardActions.addRangedDamage(0.050F)), RITUAL, false),
            () -> NMSkillNodes.BRING_AETHER_INGOT_8,
            () -> NMSkillNodes.BRING_LUMINOUS_INK_SAC_16,
            () -> NMSkillNodes.BRING_HALO_TEAR_8,
            () -> NMSkillNodes.BRING_ANGEL_BREATH_8,
            () -> NMSkillNodes.BRING_ENDER_CRYSTAL_16);

    public static final SkillNode BRING_ABYSSAL_ESSENCE_1 = deferred(bring(
            "bring_abyssal_essence_1", "Master of the Depths", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.ABYSSAL_ESSENCE), 5, 5,
            "Bring 1 Essence of the Abyss.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.ABYSSAL_ESSENCE, true, 1,
            "+10% oxygen loss reduction and +5% cistern processing speed.", combine(SkillRewardActions.addOxygenLossReduction(0.100F), SkillRewardActions.addCisternSpeed(0.050F)), RITUAL, false),
            () -> NMSkillNodes.BRING_ABYSS_INGOT_8,
            () -> NMSkillNodes.BRING_CAUSTIC_TEAR_8,
            () -> NMSkillNodes.BRING_ACID_INK_SAC_32,
            () -> NMSkillNodes.BRING_MERCURY_AMALGAM_8);

    public static final SkillNode BRING_FROZEN_ESSENCE_1 = deferred(bring(
            "bring_frozen_essence_1", "The Still Heart", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.FROZEN_ESSENCE), 4, 5,
            "Bring 1 Essence of Stillness.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.FROZEN_ESSENCE, true, 1,
            "Food spoils 10% slower; +5% armor durability preservation chance.", combine(SkillRewardActions.multiplyFoodSpoilageRate(0.900F), SkillRewardActions.addArmorDurabilitySaveChance(0.050F)), RITUAL, false),
            () -> NMSkillNodes.BRING_CRYOLITE_INGOT_8,
            () -> NMSkillNodes.BRING_FROZEN_BONE_32,
            () -> NMSkillNodes.BRING_FROZEN_FLESH_64,
            () -> NMSkillNodes.BRING_PALE_ROOT_RESIN_8);

    public static final SkillNode BRING_CONVERGENCE_ESSENCE_1 = deferred(bring(
            "bring_convergence_essence_1", "Five Worlds, One Will", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.CONVERGENCE_ESSENCE), 3, 5,
            "Bring 1 Essence of Convergence.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.CONVERGENCE_ESSENCE, true, 1,
            "+5% block breaking speed, melee damage, and ranged damage; +10% XP gain.", combine(SkillRewardActions.addBlockBreakSpeed(0.050F), SkillRewardActions.addMeleeDamage(0.050F), SkillRewardActions.addRangedDamage(0.050F), SkillRewardActions.addXpGain(0.100F)), RITUAL, false),
            () -> NMSkillNodes.BRING_DEADZONE_ESSENCE_1,
            () -> NMSkillNodes.BRING_SOLAR_ESSENCE_1,
            () -> NMSkillNodes.BRING_VOID_ESSENCE_1,
            () -> NMSkillNodes.BRING_ABYSSAL_ESSENCE_1,
            () -> NMSkillNodes.BRING_FROZEN_ESSENCE_1);

    public static final SkillNode BRING_OUTER_CONCORD_ESSENCE_1 = deferred(bring(
            "bring_outer_concord_essence_1", "Order from Disorder", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.OUTER_CONCORD_ESSENCE), 2, 5,
            "Bring 1 Essence of Disorder.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.OUTER_CONCORD_ESSENCE, true, 1,
            "+5% bonus mob loot chance.", SkillRewardActions.addMobLootChance(0.050F), RITUAL, false),
            () -> NMSkillNodes.BRING_DEADZONE_ESSENCE_1,
            () -> NMSkillNodes.BRING_SOLAR_ESSENCE_1,
            () -> NMSkillNodes.BRING_VOID_ESSENCE_1,
            () -> NMSkillNodes.BRING_ABYSSAL_ESSENCE_1,
            () -> NMSkillNodes.BRING_FROZEN_ESSENCE_1,
            () -> NMSkillNodes.BRING_CONVERGENCE_ESSENCE_1,
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1,
            () -> NMSkillNodes.BRING_END_HARVEST_ESSENCE_1);

    public static final SkillNode BRING_NIGHTMARE_COVENANT_ESSENCE_1 = deferred(bring(
            "bring_nightmare_covenant_essence_1", "The Final Bargain", new ItemStack(NMItems.lateGameMaterial, 1, ItemLateGameMaterial.NIGHTMARE_COVENANT_ESSENCE), 1, 5,
            "Bring 1 Essence of Nightmare.", NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.NIGHTMARE_COVENANT_ESSENCE, true, 1,
            "+5% melee damage and +5% ranged damage.", combine(SkillRewardActions.addMeleeDamage(0.050F), SkillRewardActions.addRangedDamage(0.050F)), RITUAL, false),
            () -> NMSkillNodes.BRING_OUTER_CONCORD_ESSENCE_1,
            () -> NMSkillNodes.BRING_CONVERGENCE_ESSENCE_1,
            () -> NMSkillNodes.BRING_NETHER_STAR_1,
            () -> NMSkillNodes.BRING_WITHER_SOUL_1,
            () -> NMSkillNodes.BRING_ENDSTONE_CLAY_32,
            () -> NMSkillNodes.BRING_OBSIDIAN_BLOCK_16,
            () -> NMSkillNodes.BRING_END_HARVEST_ESSENCE_1,
            () -> NMSkillNodes.BRING_PHASE_ATTUNEMENT_ESSENCE_1);

    // item-specific workshop and gathering milestones.
    public static final SkillNode BRING_MILLSTONE_1 = deferred(bring(
            "bring_millstone_1", "First Grind", BTWBlocks.millstone, -2, 2,
            "Bring 1 millstone.", BTWBlocks.millstone.blockID, 0, false, 1,
            "+1% machine processing speed. +20% millstone processing speed. +1 to Nether Access unlock", combine(combine(SkillRewardActions.addMachineSpeed(0.01F), SkillRewardActions.addMillstoneSpeed(0.20F)), SkillRewardActions.addNetherAccessProgress()), KNOWLEDGE, true),
            () -> NMSkillNodes.BRING_WOODEN_GEAR_12);

    public static final SkillNode BRING_MILLSTONE_64 = deferred(bring(
            "bring_millstone_64", "Milling District", BTWBlocks.millstone, -3, 5,
            "Bring 64 millstones.", BTWBlocks.millstone.blockID, 0, false, 64,
            "+5% machine processing speed.", SkillRewardActions.addMachineSpeed(0.05F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_MILLSTONE_1);

    public static final SkillNode BRING_HAND_CRANK_1 = deferred(bring(
            "bring_hand_crank_1", "Hands in Motion", BTWBlocks.handCrank, -1, 0,
            "Bring 1 hand crank.", BTWBlocks.handCrank.blockID, 0, false, 1,
            "+1% machine processing speed. +12% millstone processing speed.", combine(SkillRewardActions.addMachineSpeed(0.01F), SkillRewardActions.addMillstoneSpeed(0.12F)), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_WOODEN_GEAR_12);

    public static final SkillNode BRING_HAND_CRANK_4 = deferred(bring(
            "bring_hand_crank_4", "Crank Workshop", BTWBlocks.handCrank, -1, -1,
            "Bring 4 hand cranks.", BTWBlocks.handCrank.blockID, 0, false, 4,
            "+2% machine processing speed. +12% millstone processing speed.", combine(SkillRewardActions.addMachineSpeed(0.02F), SkillRewardActions.addMillstoneSpeed(0.12F)), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_HAND_CRANK_1);

    public static final SkillNode BRING_GEARBOX_8 = deferred(bring(
            "bring_gearbox_8", "Power Distribution", BTWBlocks.gearBox, -2, 0,
            "Bring 8 gearboxes.", BTWBlocks.gearBox.blockID, 0, false, 8,
            "+2% machine processing speed. +16% millstone processing speed. +1 to Nether Access unlock", combine(combine(SkillRewardActions.addMachineSpeed(0.02F), SkillRewardActions.addMillstoneSpeed(0.16F)), SkillRewardActions.addNetherAccessProgress()), KNOWLEDGE, true),
            () -> NMSkillNodes.BRING_AXLE_1);

    public static final SkillNode BRING_GEARBOX_64 = deferred(bring(
            "bring_gearbox_64", "Transmission Network", BTWBlocks.gearBox, 7, -2,
            "Bring 64 gearboxes.", BTWBlocks.gearBox.blockID, 0, false, 64,
            "+5% machine processing speed.", SkillRewardActions.addMachineSpeed(0.05F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_GEARBOX_8);

    public static final SkillNode BRING_GEARBOX_512 = deferred(bring(
            "bring_gearbox_512", "Kiln Powerhouse", BTWBlocks.gearBox, 1, -4,
            "Bring 512 gearboxes.", BTWBlocks.gearBox.blockID, 0, false, 512,
            "+10% kiln speed.", SkillRewardActions.addKilnSpeed(0.10F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_GEARBOX_64);

    public static final SkillNode BRING_REDSTONE_CLUTCH_1 = deferred(bring(
            "bring_redstone_clutch_1", "Controlled Motion", BTWBlocks.redstoneClutch, 7, 4,
            "Bring 1 redstone clutch.", BTWBlocks.redstoneClutch.blockID, 0, false, 1,
            "+1% machine processing speed.", SkillRewardActions.addMachineSpeed(0.01F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_GEARBOX_8);

    public static final SkillNode BRING_REDSTONE_CLUTCH_4 = deferred(bring(
            "bring_redstone_clutch_4", "Clutch Control", BTWBlocks.redstoneClutch, 7, 5,
            "Bring 4 redstone clutches.", BTWBlocks.redstoneClutch.blockID, 0, false, 4,
            "+2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_REDSTONE_CLUTCH_1, () -> NMSkillNodes.BRING_GEARBOX_8);

    public static final SkillNode BRING_AXLE_1 = deferred(bring(
            "bring_axle_1", "Hydraulic Drive", BTWBlocks.axle, -2, 1,
            "Bring 1 axle.", BTWBlocks.axle.blockID, 0, false, 1,
            "+10% cistern processing speed. +12% millstone processing speed. +1 to Nether Access unlock", combine(combine(SkillRewardActions.addCisternSpeed(0.10F), SkillRewardActions.addMillstoneSpeed(0.12F)), SkillRewardActions.addNetherAccessProgress()), KNOWLEDGE, true),
            () -> NMSkillNodes.BRING_ROPE_8);

    public static final SkillNode BRING_AXLE_64 = deferred(bring(
            "bring_axle_64", "Cleaner Transmission", BTWBlocks.axle, 0, -4,
            "Bring 64 axles.", BTWBlocks.axle.blockID, 0, false, 64,
            "10% lower pollution generation worldwide.", SkillRewardActions.addGlobalPollutionReduction(0.10F), KNOWLEDGE, true),
            () -> NMSkillNodes.BRING_AXLE_1);

    public static final SkillNode BRING_PISTON_1 = deferred(bring(
            "bring_piston_1", "First Compression", Block.pistonBase, 5, 6,
            "Bring 1 piston.", Block.pistonBase.blockID, 0, false, 1,
            "Unlocks sticky piston crafting. +1% machine processing speed.", SkillRewardActions.addMachineSpeed(0.01F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_SOUL_URN_16);

    public static final SkillNode BRING_PISTON_4 = deferred(bring(
            "bring_piston_4", "Compression Workshop", Block.pistonBase, 4, 6,
            "Bring 4 pistons.", Block.pistonBase.blockID, 0, false, 4,
            "+2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_PISTON_1);

    public static final SkillNode BRING_STICKY_PISTON_1 = deferred(bring(
            "bring_sticky_piston_1", "Gripping Motion", Block.pistonStickyBase, 3, 6,
            "Bring 1 sticky piston.", Block.pistonStickyBase.blockID, 0, false, 1,
            "+1% machine processing speed.", SkillRewardActions.addMachineSpeed(0.01F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_PISTON_1);

    public static final SkillNode BRING_STICKY_PISTON_4 = deferred(bring(
            "bring_sticky_piston_4", "Pulling Power", Block.pistonStickyBase, 2, 6,
            "Bring 4 sticky pistons.", Block.pistonStickyBase.blockID, 0, false, 4,
            "+2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_STICKY_PISTON_1);

    public static final SkillNode BRING_TALLOW_64 = deferred(bring(
            "bring_tallow_64", "Rendered Bounty", BTWItems.tallow, -3, -6,
            "Bring 64 tallow.", BTWItems.tallow.itemID, 0, false, 64,
            "+3% bonus mob loot chance.", SkillRewardActions.addMobLootChance(0.03F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_TALLOW_16, () -> NMSkillNodes.BRING_RAW_MUTTON_16, () -> NMSkillNodes.BRING_RAW_PORKCHOP_16, () -> NMSkillNodes.TAME_ANIMAL_8, () -> NMSkillNodes.BRING_HIBACHI_1, () -> NMSkillNodes.CRAFT_CAULDRON);

    public static final SkillNode BRING_ROAD_128 = deferred(bring(
            "bring_road_128", "Industrial Thoroughfare", NMBlocks.blockRoad, -3, 4,
            "Bring 128 road blocks.", NMBlocks.blockRoad.blockID, 0, false, 128,
            "+3% machine processing speed.", SkillRewardActions.addMachineSpeed(0.03F), MINING, false),
            () -> NMSkillNodes.BRING_ROAD_BLOCK_64);

    public static final SkillNode BRING_ASPHALT_8 = deferred(bring(
            "bring_asphalt_8", "Cleaner Roads", NMBlocks.blockAsphalt, -3, 3,
            "Bring 8 asphalt blocks.", NMBlocks.blockAsphalt.blockID, 0, false, 8,
            "2% lower pollution generation worldwide.", SkillRewardActions.addGlobalPollutionReduction(0.02F), MINING, true),
            () -> NMSkillNodes.BRING_PISTON_1, () -> NMSkillNodes.BRING_ROAD_128);

    public static final SkillNode BRING_ASPHALT_64 = deferred(bring(
            "bring_asphalt_64", "Factory Paving", NMBlocks.blockAsphalt, -3, 0,
            "Bring 64 asphalt blocks.", NMBlocks.blockAsphalt.blockID, 0, false, 64,
            "+3% machine processing speed.", SkillRewardActions.addMachineSpeed(0.03F), MINING, false),
            () -> NMSkillNodes.BRING_ASPHALT_8);

    public static final SkillNode BRING_ASPHALT_256 = deferred(bring(
            "bring_asphalt_256", "Industrial Highway", NMBlocks.blockAsphalt, -3, -2,
            "Bring 256 asphalt blocks.", NMBlocks.blockAsphalt.blockID, 0, false, 256,
            "+5% machine processing speed.", SkillRewardActions.addMachineSpeed(0.05F), MINING, false),
            () -> NMSkillNodes.BRING_ASPHALT_64);

    public static final SkillNode BRING_COBWEB_4 = deferred(bring(
            "bring_cobweb_4", "Web Collector", new ItemStack(BTWBlocks.web, 1, 0), -1, -4,
            "Bring 4 cobwebs.", BTWBlocks.web.blockID, 0, true, 4,
            "+1% bonus mob loot chance.", SkillRewardActions.addMobLootChance(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_SHEARS_1, () -> NMSkillNodes.BRING_IRON_INGOT);

    public static final SkillNode BRING_COBWEB_64 = deferred(bring(
            "bring_cobweb_64", "Silken Stockpile", new ItemStack(BTWBlocks.web, 1, 0), -1, 8,
            "Bring 64 cobwebs.", BTWBlocks.web.blockID, 0, true, 64,
            "+3% bonus mob loot chance.", SkillRewardActions.addMobLootChance(0.03F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_COBWEB_4);

    public static final SkillNode BRING_PACKED_EARTH_64 = deferred(bring(
            "bring_packed_earth_64", "Firm Ground", new ItemStack(BTWBlocks.aestheticEarth, 1, 6), -3, 2,
            "Bring 64 packed earth.", BTWBlocks.aestheticEarth.blockID, 6, true, 64,
            "+5% shovel digging speed.", SkillRewardActions.addShovelSpeed(0.05F), MINING, false),
            () -> NMSkillNodes.BRING_PISTON_1);

    public static final SkillNode BRING_PACKED_EARTH_256 = deferred(bring(
            "bring_packed_earth_256", "Compacted Foundations", new ItemStack(BTWBlocks.aestheticEarth, 1, 6), 0, 8,
            "Bring 256 packed earth.", BTWBlocks.aestheticEarth.blockID, 6, true, 256,
            "+3% machine processing speed.", SkillRewardActions.addMachineSpeed(0.03F), MINING, false),
            () -> NMSkillNodes.BRING_PACKED_EARTH_64);

    public static final SkillNode BRING_SANDSTONE_64 = deferred(bring(
            "bring_sandstone_64", "Desert Masonry", Block.sandStone, -4, 1,
            "Bring 64 sandstone blocks.", Block.sandStone.blockID, 0, false, 64,
            "+3% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.03F), MINING, false),
            () -> NMSkillNodes.BRING_DIAMOND_INGOT_8);

    public static final SkillNode BRING_SANDSTONE_256 = deferred(bring(
            "bring_sandstone_256", "Desert Bounty", Block.sandStone, -4, 0,
            "Bring 256 sandstone blocks.", Block.sandStone.blockID, 0, false, 256,
            "+3% bonus mob loot chance.", SkillRewardActions.addMobLootChance(0.03F), MINING, false),
            () -> NMSkillNodes.BRING_SANDSTONE_64);

    public static final SkillNode BRING_SHEARS_1 = deferred(bring(
            "bring_shears_1", "Careful Clipping", Item.shears, -2, -4,
            "Bring 1 pair of iron shears.", Item.shears.itemID, 0, false, 1,
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_IRON_INGOT);

    public static final SkillNode BRING_HIBACHI_1 = deferred(bring(
            "bring_hibachi_1", "Controlled Heat", BTWBlocks.hibachi, 7, 6,
            "Bring 1 hibachi.", BTWBlocks.hibachi.blockID, 0, false, 1,
            "+1% kiln speed.", SkillRewardActions.addKilnSpeed(0.01F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_HEAT_RESISTANT_NICKEL_COMPONENT_2);

    private NMSkillNodes() {
    }

    // approved gathering, storage, food, and trophy hand-ins.
    public static final SkillNode BRING_TWIG_1 = bring(
            "bring_twig_1", "Small Beginnings", NMItems.twig, 4, 0,
            "Bring 1 twig.", NMItems.twig.itemID, 0, false, 1,
            "Unlock twig-sharpening crafting recipe.", (player, world) -> {}, HUSBANDRY, true);

    public static final SkillNode BRING_TWIG_64 = deferred(bring(
            "bring_twig_64", "Branch Manager", NMItems.twig, -1, 4,
            "Bring 64 twigs.", NMItems.twig.itemID, 0, false, 64,
            "+2% twig drop chance.", SkillRewardActions.addTwigDropChance(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_TWIG_1);

    public static final SkillNode BRING_TWIG_256 = deferred(bring(
            "bring_twig_256", "Kindling Country", NMItems.twig, 0, -4,
            "Bring 256 twigs.", NMItems.twig.itemID, 0, false, 256,
            "+2% XP gain.", SkillRewardActions.addXpGain(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_TWIG_64);

    public static final SkillNode BRING_TWIG_1024 = deferred(bring(
            "bring_twig_1024", "A Thousand Small Things", NMItems.twig, -4, 8,
            "Bring 1,024 twigs.", NMItems.twig.itemID, 0, false, 1024,
            "+3% XP gain; +5% carcass harvesting speed.", combine(SkillRewardActions.addXpGain(0.03F), SkillRewardActions.addCarcassHarvestSpeed(0.05F)), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_TWIG_256, () -> NMSkillNodes.REACH_XP_LEVEL_30);

    public static final SkillNode BRING_TWIG_2048 = deferred(bring(
            "bring_twig_2048", "Forest in Your Pocket", NMItems.twig, 2, -6,
            "Bring 2,048 twigs.", NMItems.twig.itemID, 0, false, 2048,
            "+5% XP gain; +2% block breaking speed.", combine(SkillRewardActions.addXpGain(0.05F), SkillRewardActions.addBlockBreakSpeed(0.02F)), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_TWIG_1024, () -> NMSkillNodes.REACH_XP_LEVEL_30);

    public static final SkillNode BRING_LOG_16 = bringAny(
            "bring_log_16", "First Felling", Block.wood, 4, 1,
            "Bring 16 logs (any mixture of wood types).", 16, NMSkillNodes::getLogItems,
            "+4% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.04F), HUSBANDRY, false);

    public static final SkillNode BRING_LOG_256 = deferred(bringAny(
            "bring_log_256", "Timber Ledger", Block.wood, 1, -4,
            "Bring 256 logs (any mixture of wood types).", 256, NMSkillNodes::getLogItems,
            "+10% millstone speed.", SkillRewardActions.addMillstoneSpeed(0.10F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_LOG_64);

    public static final SkillNode BRING_LOG_1024 = deferred(bringAny(
            "bring_log_1024", "Woodland Estate", Block.wood, -5, 8,
            "Bring 1,024 logs (any mixture of wood types).", 1024, NMSkillNodes::getLogItems,
            "+5% block breaking speed, +5% double Nickel Rock Chance.", combine(SkillRewardActions.addBlockBreakSpeed(0.05F), SkillRewardActions.addDoubleNickelRockChance(0.05F)), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_LOG_256, () -> NMSkillNodes.REACH_XP_LEVEL_30);

    public static final SkillNode BRING_LOG_2048 = deferred(bringAny(
            "bring_log_2048", "Roots of an Empire", Block.wood, 3, -6,
            "Bring 2,048 logs (any mixture of wood types).", 2048, NMSkillNodes::getLogItems,
            "+20% Millstone and Cistern speed.", combine(SkillRewardActions.addMillstoneSpeed(0.20F), SkillRewardActions.addCisternSpeed(0.20F)), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_LOG_1024, () -> NMSkillNodes.REACH_XP_LEVEL_30);

    public static final SkillNode BRING_LEAF_16 = bring(
            "bring_leaf_16", "Pressed Memories", NMItems.leaf, 4, 2,
            "Bring 16 leaf items.", NMItems.leaf.itemID, 0, false, 16,
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false);

    public static final SkillNode BRING_LEAF_64 = deferred(bring(
            "bring_leaf_64", "Green Pages", NMItems.leaf, -1, 3,
            "Bring 64 leaf items.", NMItems.leaf.itemID, 0, false, 64,
            "+2% twig drop chance.", SkillRewardActions.addTwigDropChance(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_LEAF_16);

    public static final SkillNode BRING_LEAF_256 = deferred(bring(
            "bring_leaf_256", "Forest Floor", NMItems.leaf, 2, -4,
            "Bring 256 leaf items.", NMItems.leaf.itemID, 0, false, 256,
            "-5% Food spoilage.", SkillRewardActions.multiplyFoodSpoilageRate(0.95F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_LEAF_64);

    public static final SkillNode BRING_LEAF_1024 = deferred(bring(
            "bring_leaf_1024", "The Long Autumn", NMItems.leaf, -5, 7,
            "Bring 1,024 leaf items.", NMItems.leaf.itemID, 0, false, 1024,
            "+10% Cistern Speed; +1% movement speed.", combine(SkillRewardActions.addCisternSpeed(0.10F), SkillRewardActions.addMovementSpeed(0.01F)), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_LEAF_256, () -> NMSkillNodes.REACH_XP_LEVEL_30);

    public static final SkillNode BRING_LEAVES_BLOCK_16 = deferred(bring(
            "bring_leaves_block_16", "Borrowed Canopy", Block.leaves, 3, -4,
            "Bring 16 leaf blocks.", Block.leaves.blockID, 0, false, 16,
            "+1% twig drop chance.", SkillRewardActions.addTwigDropChance(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_SHEARS_1);

    public static final SkillNode BRING_LEAVES_BLOCK_64 = deferred(bring(
            "bring_leaves_block_64", "Living Architecture", Block.leaves, 5, 7,
            "Bring 64 leaf blocks.", Block.leaves.blockID, 0, false, 64,
            "+2% XP gain.", SkillRewardActions.addXpGain(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_LEAVES_BLOCK_16);

    public static final SkillNode BRING_LEAVES_BLOCK_256 = deferred(bring(
            "bring_leaves_block_256", "A Forest Replanted", Block.leaves, -5, 6,
            "Bring 256 leaf blocks.", Block.leaves.blockID, 0, false, 256,
            "+10% shovel mining speed.", SkillRewardActions.addShovelSpeed(0.10F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_LEAVES_BLOCK_64);

    public static final SkillNode BRING_WICKER_BASKET_1 = filteredBring(
            "bring_wicker_basket_1", "A Place for Everything", BTWBlocks.wickerBasket, -2, 5,
            "Bring 1 empty wicker baskets.", 1, SkillHandIns.emptyContainer(BTWBlocks.wickerBasket.blockID),
            "Unlock the Hamper crafting recipe (in addition to existing gates).", (player, world) -> {}, HUSBANDRY, true);

    public static final SkillNode BRING_WICKER_BASKET_4 = deferred(filteredBring(
            "bring_wicker_basket_4", "Woven Order", BTWBlocks.wickerBasket, 4, -4,
            "Bring 4 empty wicker baskets.", 4, SkillHandIns.emptyContainer(BTWBlocks.wickerBasket.blockID),
            "+2% XP gain. Unlock for chest recipe", SkillRewardActions.addXpGain(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_WICKER_BASKET_1);

    public static final SkillNode BRING_WICKER_BASKET_16 = deferred(filteredBring(
            "bring_wicker_basket_16", "The Basket Weaver", BTWBlocks.wickerBasket, -5, 5,
            "Bring 16 empty wicker baskets.", 16, SkillHandIns.emptyContainer(BTWBlocks.wickerBasket.blockID),
            "+10% carcass harvesting speed.", SkillRewardActions.addCarcassHarvestSpeed(0.10F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_WICKER_BASKET_4);

    public static final SkillNode BRING_HAMPER_1 = deferred(filteredBring(
            "bring_hamper_1", "Room to Grow", BTWBlocks.hamper, -1, 6,
            "Bring 1 empty hampers.", 1, SkillHandIns.emptyContainer(BTWBlocks.hamper.blockID),
            "+2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_WICKER_BASKET_1, () -> NMSkillNodes.BRING_GLUE_16, () -> NMSkillNodes.BRING_SCREW_16, () -> NMSkillNodes.BRING_WICKER_PANE_16);

    public static final SkillNode BRING_HAMPER_8 = deferred(filteredBring(
            "bring_hamper_8", "Warehouse Wisdom", BTWBlocks.hamper, -3, 6,
            "Bring 8 empty hampers.", 8, SkillHandIns.emptyContainer(BTWBlocks.hamper.blockID),
            "+3% Millstone Speed.", SkillRewardActions.addMillstoneSpeed(0.03F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_HAMPER_1);

    public static final SkillNode BRING_HAMPER_64 = deferred(filteredBring(
            "bring_hamper_64", "An Orderly Empire", BTWBlocks.hamper, 2, -4,
            "Bring 64 empty hampers.", 64, SkillHandIns.emptyContainer(BTWBlocks.hamper.blockID),
            "+10% Cistern speed; +5% machine processing speed. +5% double nickel chance. +1% attack damage.", combine(SkillRewardActions.addCisternSpeed(0.10F), SkillRewardActions.addMachineSpeed(0.05F), SkillRewardActions.addDoubleNickelRockChance(0.05F), SkillRewardActions.addMeleeDamage(0.01F)), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_HAMPER_8);

    public static final SkillNode BRING_GOLD_ORE_CHUNK_8 = deferred(bring(
            "bring_gold_ore_chunk_8", "Gold in the Rough", BTWItems.goldOreChunk, 0, -3,
            "Bring 8 gold ore chunks.", BTWItems.goldOreChunk.itemID, 0, false, 8,
            "+2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F), MINING, false),
            () -> NMSkillNodes.BRING_GOLD_ORE_PILE_32);

    public static final SkillNode BRING_GOLD_ORE_CHUNK_32 = deferred(bring(
            "bring_gold_ore_chunk_32", "Prospector's Promise", BTWItems.goldOreChunk, 1, -3,
            "Bring 32 gold ore chunks.", BTWItems.goldOreChunk.itemID, 0, false, 32,
            "+5% carcass harvesting speed.", SkillRewardActions.addCarcassHarvestSpeed(0.05F), MINING, false),
            () -> NMSkillNodes.BRING_GOLD_ORE_CHUNK_8);

    public static final SkillNode BRING_GOLD_ORE_BLOCK_8 = deferred(bring(
            "bring_gold_ore_block_8", "All That Glitters", BTWBlocks.goldOreChunkStorage, 5, -3,
            "Bring 8 packed gold ore blocks.", BTWBlocks.goldOreChunkStorage.blockID, 0, false, 8,
            "+5% machine speed.", SkillRewardActions.addMachineSpeed(0.05F), MINING, false),
            () -> NMSkillNodes.BRING_GOLD_ORE_CHUNK_32);

    public static final SkillNode BRING_GOLD_ORE_BLOCK_64 = deferred(bring(
            "bring_gold_ore_block_64", "Gilded Foundations", BTWBlocks.goldOreChunkStorage, -4, 8,
            "Bring 64 packed gold ore blocks.", BTWBlocks.goldOreChunkStorage.blockID, 0, false, 64,
            "+3% block breaking speed; +2% XP gain.", combine(SkillRewardActions.addBlockBreakSpeed(0.03F), SkillRewardActions.addXpGain(0.02F)), MINING, false),
            () -> NMSkillNodes.BRING_GOLD_ORE_BLOCK_8, () -> NMSkillNodes.BRING_DIAMOND_8);

    public static final SkillNode BRING_RAW_BEEF_4 = filteredBring(
            "bring_raw_beef_4", "Field Dressing", Item.beefRaw, -1, 2,
            "Bring 4 raw beef (unspoiled).", 4, SkillHandIns.freshFood(Item.beefRaw.itemID),
            "+2% carcass harvesting speed.", SkillRewardActions.addCarcassHarvestSpeed(0.02F), HUSBANDRY, false);

    public static final SkillNode BRING_RAW_BEEF_16 = deferred(filteredBring(
            "bring_raw_beef_16", "Prime Cuts", Item.beefRaw, -2, 4,
            "Bring 16 raw beef (unspoiled).", 16, SkillHandIns.freshFood(Item.beefRaw.itemID),
            "+5% carcass harvesting speed.", SkillRewardActions.addCarcassHarvestSpeed(0.05F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_RAW_BEEF_4);

    public static final SkillNode BRING_RAW_BEEF_64 = deferred(filteredBring(
            "bring_raw_beef_64", "The Whole Herd", Item.beefRaw, 4, 7,
            "Bring 64 raw beef (unspoiled).", 64, SkillHandIns.freshFood(Item.beefRaw.itemID),
            "+3% mob drops.", SkillRewardActions.addMobLootChance(0.03F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_RAW_BEEF_16);

    public static final SkillNode BRING_COOKED_BEEF_8 = deferred(filteredBring(
            "bring_cooked_beef_8", "Supper Is Served", Item.beefCooked, -2, 3,
            "Bring 8 cooked beef (unspoiled).", 8, SkillHandIns.freshFood(Item.beefCooked.itemID),
            "Food spoils 2% slower (multiply rate by 0.98).", SkillRewardActions.multiplyFoodSpoilageRate(0.98F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_RAW_BEEF_4);

    public static final SkillNode BRING_COOKED_BEEF_32 = deferred(filteredBring(
            "bring_cooked_beef_32", "Steakholder", Item.beefCooked, 3, 7,
            "Bring 32 cooked beef (unspoiled).", 32, SkillHandIns.freshFood(Item.beefCooked.itemID),
            "+10% Kiln speed.", SkillRewardActions.addKilnSpeed(0.10F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_COOKED_BEEF_8);

    public static final SkillNode BRING_RAW_FISH_4 = deferred(filteredBring(
            "bring_raw_fish_4", "The First Catch", Item.fishRaw, -1, 1,
            "Bring 4 raw fish (unspoiled).", 4, SkillHandIns.freshFood(Item.fishRaw.itemID),
            "+1% rare fish chance.", SkillRewardActions.addRareFishChance(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_RAW_FISH_16 = deferred(filteredBring(
            "bring_raw_fish_16", "Silver Supper", Item.fishRaw, -2, 2,
            "Bring 16 raw fish (unspoiled).", 16, SkillHandIns.freshFood(Item.fishRaw.itemID),
            "+5% rare fish chance.", SkillRewardActions.addRareFishChance(0.05F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_RAW_FISH_4);

    public static final SkillNode BRING_COOKED_FISH_8 = deferred(filteredBring(
            "bring_cooked_fish_8", "Catch of the Day", Item.fishCooked, -2, 1,
            "Bring 8 cooked fish (unspoiled).", 8, SkillHandIns.freshFood(Item.fishCooked.itemID),
            "Food spoils 2% slower (multiply rate by 0.98).", SkillRewardActions.multiplyFoodSpoilageRate(0.98F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_RAW_FISH_4, () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_RAW_CHEVAL_4 = filteredBring(
            "bring_raw_cheval_4", "Respect the Hunt", BTWItems.rawCheval, -2, 0,
            "Bring 4 raw cheval (unspoiled).", 4, SkillHandIns.freshFood(BTWItems.rawCheval.itemID),
            "+1% carcass harvesting speed.", SkillRewardActions.addCarcassHarvestSpeed(0.01F), HUSBANDRY, false);

    public static final SkillNode BRING_RAW_CHEVAL_16 = deferred(filteredBring(
            "bring_raw_cheval_16", "Prairie Provisioner", BTWItems.rawCheval, 5, -4,
            "Bring 16 raw cheval (unspoiled).", 16, SkillHandIns.freshFood(BTWItems.rawCheval.itemID),
            "+2% millstone speed.", SkillRewardActions.addMillstoneSpeed(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_RAW_CHEVAL_4);

    public static final SkillNode BRING_COOKED_CHEVAL_8 = deferred(filteredBring(
            "bring_cooked_cheval_8", "Trail Rations", BTWItems.cookedCheval, 6, -4,
            "Bring 8 cooked cheval (unspoiled).", 8, SkillHandIns.freshFood(BTWItems.cookedCheval.itemID),
            "+1% machine speed.", SkillRewardActions.addMachineSpeed(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_RAW_CHEVAL_4);

    public static final SkillNode BRING_COOKED_CHEVAL_32 = deferred(filteredBring(
            "bring_cooked_cheval_32", "The Long Ride Home", BTWItems.cookedCheval, 2, 7,
            "Bring 32 cooked cheval (unspoiled).", 32, SkillHandIns.freshFood(BTWItems.cookedCheval.itemID),
            "-3% food spoiling globally.", SkillRewardActions.multiplyFoodSpoilageRateGlobally(0.97F), HUSBANDRY, true),
            () -> NMSkillNodes.BRING_COOKED_CHEVAL_8);

    public static final SkillNode BRING_WOOD_CUP_1 = deferred(bring(
            "bring_wood_cup_1", "Hollow Victory", NMItems.woodCup, 1, 2,
            "Bring 1 wood cup.", NMItems.woodCup.itemID, 0, false, 1,
            "Unlock the Raw Sap + Wood Cup mixing recipe.", (player, world) -> {}, KNOWLEDGE, true),
            () -> NMSkillNodes.BRING_SHARP_STONE_4);

    public static final SkillNode BRING_WOOD_CUP_4 = deferred(bring(
            "bring_wood_cup_4", "A Full Cupboard", NMItems.woodCup, 1, 1,
            "Bring 4 wood cups.", NMItems.woodCup.itemID, 0, false, 4,
            "+1% shovel mining speed.", SkillRewardActions.addShovelSpeed(0.01F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_WOOD_CUP_1);

    public static final SkillNode BRING_CUP_OF_SAP_4 = deferred(bring(
            "bring_cup_of_sap_4", "Amber Offering", NMItems.cupOfSap, -1, 0,
            "Bring 1 cup of sap.", NMItems.cupOfSap.itemID, 0, false, 1,
            "Unlock Thickened Sap in the campfire and unstoked cauldron.", (player, world) -> {}, HUSBANDRY, true),
            () -> NMSkillNodes.BRING_WOOD_CUP_1, () -> NMSkillNodes.BRING_DRILL_1);

    public static final SkillNode BRING_CUP_OF_SAP_16 = deferred(bring(
            "bring_cup_of_sap_16", "The Trees Give Back", NMItems.cupOfSap, 7, -4,
            "Bring 16 cups of sap.", NMItems.cupOfSap.itemID, 0, false, 16,
            "+2% XP gain.", SkillRewardActions.addXpGain(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_CUP_OF_SAP_4);

    public static final SkillNode BRING_THICKENED_SAP_4 = deferred(bring(
            "bring_thickened_sap_4", "Slow Gold", NMItems.thickenedSap, 3, 1,
            "Bring 4 thickened sap.", NMItems.thickenedSap.itemID, 0, false, 4,
            "+2% Millstone speed.", SkillRewardActions.addMillstoneSpeed(0.02F), RITUAL, false),
            () -> NMSkillNodes.BRING_CUP_OF_SAP_4, () -> NMSkillNodes.BRING_COAL_DUST_32);

    public static final SkillNode BRING_THICKENED_SAP_16 = deferred(bring(
            "bring_thickened_sap_16", "Patient Hands", NMItems.thickenedSap, 2, 0,
            "Bring 16 thickened sap.", NMItems.thickenedSap.itemID, 0, false, 16,
            "+2% XP gain.", SkillRewardActions.addXpGain(0.02F), RITUAL, false),
            () -> NMSkillNodes.BRING_THICKENED_SAP_4);

    public static final SkillNode BRING_PRIMITIVE_GLUE_16 = deferred(bring(
            "bring_primitive_glue_16", "Stick With It", NMItems.primitiveGlue, 2, 2,
            "Bring 16 primitive glue.", NMItems.primitiveGlue.itemID, 0, false, 16,
            "+2% hammer durability save chance.", SkillRewardActions.addHammerDurabilitySaveChance(0.02F), RITUAL, false),
            () -> NMSkillNodes.BRING_THICKENED_SAP_4, () -> NMSkillNodes.BRING_COAL_DUST_32);

    public static final SkillNode BRING_PRIMITIVE_GLUE_64 = deferred(bring(
            "bring_primitive_glue_64", "Bonds That Last", NMItems.primitiveGlue, 3, 0,
            "Bring 64 primitive glue.", NMItems.primitiveGlue.itemID, 0, false, 64,
            "+2% machine processing speed.", SkillRewardActions.addMachineSpeed(0.02F), RITUAL, false),
            () -> NMSkillNodes.BRING_PRIMITIVE_GLUE_16);

    public static final SkillNode BRING_PILE_OF_STICKS_4 = deferred(bring(
            "bring_pile_of_sticks_4", "Gather Around", NMItems.pileOfSticks, -1, -1,
            "Bring 4 piles of sticks.", NMItems.pileOfSticks.itemID, 0, false, 4,
            "Unlock campfire crafting in addition to Dry Tinder.", (player, world) -> {}, HUSBANDRY, true),
            () -> NMSkillNodes.BRING_STICK_4);

    public static final SkillNode BRING_PILE_OF_STICKS_16 = deferred(bring(
            "bring_pile_of_sticks_16", "Ready for Winter", NMItems.pileOfSticks, -2, -1,
            "Bring 16 piles of sticks.", NMItems.pileOfSticks.itemID, 0, false, 16,
            "+2% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_PILE_OF_STICKS_4);

    public static final SkillNode BRING_PILE_OF_STICKS_64 = deferred(bring(
            "bring_pile_of_sticks_64", "Home Fires", NMItems.pileOfSticks, 1, 7,
            "Bring 64 piles of sticks.", NMItems.pileOfSticks.itemID, 0, false, 64,
            "+3% Carcass Harvesting speed.", SkillRewardActions.addCarcassHarvestSpeed(0.03F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_PILE_OF_STICKS_16);

    public static final SkillNode BRING_FIRE_PLOUGH_1 = deferred(filteredBring(
            "bring_fire_plough_1", "A Spark of Will", BTWItems.firePlough, 1, 0,
            "Bring 1 fire plough (not broken).", 1, SkillHandIns.usableTool(BTWItems.firePlough.itemID),
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), KNOWLEDGE, false),
            () -> NMSkillNodes.BRING_STICK_4, () -> NMSkillNodes.BRING_SHARP_STONE_4);

    public static final SkillNode BRING_GRASS_SEEDS_1 = bring(
            "bring_grass_seeds_1", "Seeds of Possibility", NMItems.grassSeeds, 4, 3,
            "Bring 1 grass seeds.", NMItems.grassSeeds.itemID, 0, false, 1,
            "+1% tall grass plant fiber chance.", SkillRewardActions.addTallGrassPlantFiberChance(0.01F), HUSBANDRY, false);

    public static final SkillNode BRING_GRASS_SEEDS_16 = deferred(bring(
            "bring_grass_seeds_16", "Meadow in the Making", NMItems.grassSeeds, -1, -2,
            "Bring 16 grass seeds.", NMItems.grassSeeds.itemID, 0, false, 16,
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_GRASS_SEEDS_1);

    public static final SkillNode BRING_GRASS_SEEDS_64 = deferred(bring(
            "bring_grass_seeds_64", "A Greener Tomorrow", NMItems.grassSeeds, -2, -2,
            "Bring 64 grass seeds.", NMItems.grassSeeds.itemID, 0, false, 64,
            "+2% machine speed.", SkillRewardActions.addMachineSpeed(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_GRASS_SEEDS_16);

    public static final SkillNode BRING_MUSHROOM_MUSH_8 = deferred(filteredBring(
            "bring_mushroom_mush_8", "Humble Supper", NMItems.mash, 3, 3,
            "Bring 8 Rough Mushroom Mash (unspoiled).", 8, SkillHandIns.freshFood(NMItems.mash.itemID),
            "Food spoils 2% slower (multiply rate by 0.98).", SkillRewardActions.multiplyFoodSpoilageRate(0.98F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_GRASS_SEEDS_1);

    public static final SkillNode BRING_MUSHROOM_MUSH_32 = deferred(filteredBring(
            "bring_mushroom_mush_32", "Forager's Feast", NMItems.mash, 0, -2,
            "Bring 32 Rough Mushroom Mash (unspoiled).", 32, SkillHandIns.freshFood(NMItems.mash.itemID),
            "food spoils 5% slower.", SkillRewardActions.multiplyFoodSpoilageRate(0.95F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_MUSHROOM_MUSH_8);

    public static final SkillNode BRING_CACTUS_16 = bring(
            "bring_cactus_16", "Desert Acquaintance", Block.cactus, 1, -2,
            "Bring 16 cacti.", Block.cactus.blockID, 0, false, 16,
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false);

    public static final SkillNode BRING_CACTUS_64 = deferred(bring(
            "bring_cactus_64", "Thick Skin", Block.cactus, -2, -3,
            "Bring 64 cacti.", Block.cactus.blockID, 0, false, 64,
            "+2% heat damage reduction.", SkillRewardActions.addHeatDamageReduction(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_CACTUS_16);

    public static final SkillNode BRING_CACTUS_256 = deferred(bring(
            "bring_cactus_256", "An Oasis Earned", Block.cactus, 0, 7,
            "Bring 256 cacti.", Block.cactus.blockID, 0, false, 256,
            "+5% additional nickel rock chance.", SkillRewardActions.addDoubleNickelRockChance(0.05F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_CACTUS_64);

    public static final SkillNode BRING_LILY_PAD_4 = bring(
            "bring_lily_pad_4", "Stepping Lightly", Block.waterlily, 2, 3,
            "Bring 4 lily pads.", Block.waterlily.blockID, 0, false, 4,
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false);

    public static final SkillNode BRING_LILY_PAD_32 = deferred(bring(
            "bring_lily_pad_32", "The Quiet Pond", Block.waterlily, -1, -3,
            "Bring 32 lily pads.", Block.waterlily.blockID, 0, false, 32,
            "+1% rare fish chance.", SkillRewardActions.addRareFishChance(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_LILY_PAD_4);

    public static final SkillNode BRING_MYSTERIOUS_GLAND_1 = deferred(bring(
            "bring_mysterious_gland_1", "Something in the Water", BTWItems.mysteriousGland, 0, 2,
            "Bring 1 mysterious gland.", BTWItems.mysteriousGland.itemID, 0, false, 1,
            "2% less oxygen loss in caves.", SkillRewardActions.addOxygenLossReduction(0.02F), COMBAT, false),
            () -> NMSkillNodes.KILL_MOB_16);

    public static final SkillNode BRING_MYSTERIOUS_GLAND_8 = deferred(bring(
            "bring_mysterious_gland_8", "Strange Humors", BTWItems.mysteriousGland, 4, 4,
            "Bring 8 mysterious glands.", BTWItems.mysteriousGland.itemID, 0, false, 8,
            "+4% brewing speed.", SkillRewardActions.addBrewingSpeed(0.04F), COMBAT, false),
            () -> NMSkillNodes.BRING_MYSTERIOUS_GLAND_1);

    public static final SkillNode BRING_SKELETON_SKULL_1 = deferred(bring(
            "bring_skeleton_skull_1", "An Old Acquaintance", new ItemStack(Item.skull, 1, 0), -2, 5,
            "Bring 1 skeleton skull.", Item.skull.itemID, 0, true, 1,
            "+1% mob loot.", SkillRewardActions.addMobLootChance(0.01F), COMBAT, false),
            () -> NMSkillNodes.KILL_MOB_16);

    public static final SkillNode BRING_ZOMBIE_HEAD_1 = deferred(bring(
            "bring_zombie_head_1", "A Face From the Past", new ItemStack(Item.skull, 1, 2), 0, -2,
            "Bring 1 zombie head.", Item.skull.itemID, 2, true, 1,
            "+1% mob loot.", SkillRewardActions.addMobLootChance(0.01F), COMBAT, false),
            () -> NMSkillNodes.KILL_MOB_16);

    public static final SkillNode BRING_CREEPER_HEAD_1 = deferred(bring(
            "bring_creeper_head_1", "Keep Your Head", new ItemStack(Item.skull, 1, 4), 6, 2,
            "Bring 1 creeper head.", Item.skull.itemID, 4, true, 1,
            "+1% mob loot.", SkillRewardActions.addMobLootChance(0.01F), COMBAT, false),
            () -> NMSkillNodes.KILL_MOB_16);

    public static final SkillNode BRING_PLAYER_HEAD_1 = deferred(filteredBring(
            "bring_player_head_1", "Know Thyself", new ItemStack(Item.skull, 1, 3), 5, 6,
            "Bring 1 your own player head.", 1, SkillHandIns::ownHead,
            "-1% pollution generation; .", SkillRewardActions.addGlobalPollutionReduction(0.01F), COMBAT, true),
            () -> NMSkillNodes.BRING_SKELETON_SKULL_1, () -> NMSkillNodes.BRING_BOOK);

    public static final SkillNode BRING_LOOSE_SNOW_SLAB_16 = deferred(bring(
            "bring_loose_snow_slab_16", "Fresh Tracks", BTWBlocks.looseSnowSlab, 2, 0,
            "Bring 16 loose snow slabs.", BTWBlocks.looseSnowSlab.blockID, 0, false, 16,
            "+1% shovel speed.", SkillRewardActions.addShovelSpeed(0.01F), MINING, false),
            () -> NMSkillNodes.BRING_SNOWBALL_32);

    public static final SkillNode BRING_LOOSE_SNOW_SLAB_64 = deferred(bring(
            "bring_loose_snow_slab_64", "Winter Footing", BTWBlocks.looseSnowSlab, 5, 5,
            "Bring 64 loose snow slabs.", BTWBlocks.looseSnowSlab.blockID, 0, false, 64,
            "+2% shovel speed.", SkillRewardActions.addShovelSpeed(0.02F), MINING, false),
            () -> NMSkillNodes.BRING_LOOSE_SNOW_SLAB_16);

    public static final SkillNode BRING_LOOSE_SNOW_BLOCK_16 = deferred(bring(
            "bring_loose_snow_block_16", "Snowbound", BTWBlocks.looseSnow, 3, 0,
            "Bring 16 loose snow blocks.", BTWBlocks.looseSnow.blockID, 0, false, 16,
            "+3% machine speed.", SkillRewardActions.addMachineSpeed(0.03F), MINING, false),
            () -> NMSkillNodes.BRING_LOOSE_SNOW_SLAB_16);

    public static final SkillNode BRING_LOOSE_SNOW_BLOCK_64 = deferred(bring(
            "bring_loose_snow_block_64", "A Quiet Winter", BTWBlocks.looseSnow, 6, 0,
            "Bring 64 loose snow blocks.", BTWBlocks.looseSnow.blockID, 0, false, 64,
            "+2% XP gain; +1% nickel rock chance.", combine(SkillRewardActions.addXpGain(0.02F), SkillRewardActions.addDoubleNickelRockChance(0.01F)), MINING, false),
            () -> NMSkillNodes.BRING_LOOSE_SNOW_BLOCK_16);

    public static final SkillNode BRING_LOOSE_DIRT_SLAB_32 = deferred(bring(
            "bring_loose_dirt_slab_32", "Groundwork", BTWBlocks.looseDirtSlab, 0, 0,
            "Bring 32 loose dirt slabs.", BTWBlocks.looseDirtSlab.blockID, 0, false, 32,
            "+1% twig chance.", SkillRewardActions.addTwigDropChance(0.01F), MINING, false),
            () -> NMSkillNodes.BRING_DIRT_PILE_32, () -> NMSkillNodes.JUMP_500);

    public static final SkillNode BRING_LOOSE_DIRT_SLAB_128 = deferred(bring(
            "bring_loose_dirt_slab_128", "The Low Road", BTWBlocks.looseDirtSlab, 1, 4,
            "Bring 128 loose dirt slabs.", BTWBlocks.looseDirtSlab.blockID, 0, false, 128,
            "+2% XP gain; +1% shovel speed.", combine(SkillRewardActions.addXpGain(0.02F), SkillRewardActions.addShovelSpeed(0.01F)), MINING, false),
            () -> NMSkillNodes.BRING_LOOSE_DIRT_SLAB_32);

    public static final SkillNode BRING_LOOSE_DIRT_BLOCK_32 = deferred(bring(
            "bring_loose_dirt_block_32", "Down to Earth", BTWBlocks.looseDirt, 4, 3,
            "Bring 32 loose dirt blocks.", BTWBlocks.looseDirt.blockID, 0, false, 32,
            "+1% shovel speed.", SkillRewardActions.addShovelSpeed(0.01F), MINING, false),
            () -> NMSkillNodes.BRING_DIRT_PILE_32);

    public static final SkillNode BRING_LOOSE_DIRT_BLOCK_256 = deferred(bring(
            "bring_loose_dirt_block_256", "Terra Firma", BTWBlocks.looseDirt, -1, 3,
            "Bring 256 loose dirt blocks.", BTWBlocks.looseDirt.blockID, 0, false, 256,
            "+2% XP gain; +1% shovel speed.", combine(SkillRewardActions.addXpGain(0.02F), SkillRewardActions.addShovelSpeed(0.01F)), MINING, false),
            () -> NMSkillNodes.BRING_LOOSE_DIRT_BLOCK_32);

    public static final SkillNode BRING_LOOSE_SAND_SLAB_32 = deferred(bring(
            "bring_loose_sand_slab_32", "Half a Dune", new ItemStack(BTWBlocks.sandAndGravelSlab, 1, 1), 0, 1,
            "Bring 32 loose sand slabs.", BTWBlocks.sandAndGravelSlab.blockID, 1, true, 32,
            "+1% shovel speed.", SkillRewardActions.addShovelSpeed(0.01F), MINING, false),
            () -> NMSkillNodes.BRING_SAND_PILE_32, () -> NMSkillNodes.JUMP_500);

    public static final SkillNode BRING_LOOSE_SAND_SLAB_128 = deferred(bring(
            "bring_loose_sand_slab_128", "Sands of Time", new ItemStack(BTWBlocks.sandAndGravelSlab, 1, 1), 6, 1,
            "Bring 128 loose sand slabs.", BTWBlocks.sandAndGravelSlab.blockID, 1, true, 128,
            "+2% XP gain; +1% shovel speed.", combine(SkillRewardActions.addXpGain(0.02F), SkillRewardActions.addShovelSpeed(0.01F)), MINING, false),
            () -> NMSkillNodes.BRING_LOOSE_SAND_SLAB_32);

    public static final SkillNode BRING_LOOSE_SAND_BLOCK_32 = deferred(bring(
            "bring_loose_sand_block_32", "A Handful of Desert", Block.sand, 0, -1,
            "Bring 32 loose sand blocks.", Block.sand.blockID, 0, false, 32,
            "+1% shovel speed.", SkillRewardActions.addShovelSpeed(0.01F), MINING, false),
            () -> NMSkillNodes.BRING_SAND_PILE_32);

    public static final SkillNode BRING_LOOSE_SAND_BLOCK_256 = deferred(bring(
            "bring_loose_sand_block_256", "Dune Keeper", Block.sand, 6, 4,
            "Bring 256 loose sand blocks.", Block.sand.blockID, 0, false, 256,
            "+2% XP gain; +1% shovel speed.", combine(SkillRewardActions.addXpGain(0.02F), SkillRewardActions.addShovelSpeed(0.01F)), MINING, false),
            () -> NMSkillNodes.BRING_LOOSE_SAND_BLOCK_32);

    public static final SkillNode BRING_MACKEREL_8 = deferred(filteredBring(
            "bring_mackerel_8", "Silver Shoals", NMItems.mackerel, 0, -3,
            "Bring 8 mackerel (unspoiled).", 8, SkillHandIns.freshFood(NMItems.mackerel.itemID),
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_MACKEREL_32 = deferred(filteredBring(
            "bring_mackerel_32", "Silver Shoals II", NMItems.mackerel, -1, 7,
            "Bring 32 mackerel (unspoiled).", 32, SkillHandIns.freshFood(NMItems.mackerel.itemID),
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_MACKEREL_8);

    public static final SkillNode BRING_COD_8 = deferred(filteredBring(
            "bring_cod_8", "Cold Comfort", NMItems.cod, 1, -3,
            "Bring 8 cod (unspoiled).", 8, SkillHandIns.freshFood(NMItems.cod.itemID),
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_COD_32 = deferred(filteredBring(
            "bring_cod_32", "Cold Comfort II", NMItems.cod, -2, 7,
            "Bring 32 cod (unspoiled).", 32, SkillHandIns.freshFood(NMItems.cod.itemID),
            "+1% machine speed.", SkillRewardActions.addMachineSpeed(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_COD_8);

    public static final SkillNode BRING_TUNA_8 = deferred(filteredBring(
            "bring_tuna_8", "Bluewater Bounty", NMItems.tuna, 2, -3,
            "Bring 8 tuna (unspoiled).", 8, SkillHandIns.freshFood(NMItems.tuna.itemID),
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_TUNA_32 = deferred(filteredBring(
            "bring_tuna_32", "Bluewater Bounty II", NMItems.tuna, -3, 7,
            "Bring 32 tuna (unspoiled).", 32, SkillHandIns.freshFood(NMItems.tuna.itemID),
            "+1% millstone speed.", SkillRewardActions.addMillstoneSpeed(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_TUNA_8);

    public static final SkillNode BRING_SWORDFISH_1 = deferred(filteredBring(
            "bring_swordfish_1", "Point Taken", NMItems.swordfish, 8, -4,
            "Bring 1 swordfish (unspoiled).", 1, SkillHandIns.freshFood(NMItems.swordfish.itemID),
            "+1% rare fish chance.", SkillRewardActions.addRareFishChance(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_SWORDFISH_4 = deferred(filteredBring(
            "bring_swordfish_4", "Point Taken II", NMItems.swordfish, -5, 4,
            "Bring 4 swordfish (unspoiled).", 4, SkillHandIns.freshFood(NMItems.swordfish.itemID),
            "+2% XP gain.", SkillRewardActions.addXpGain(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_SWORDFISH_1);

    public static final SkillNode BRING_BASS_8 = deferred(filteredBring(
            "bring_bass_8", "Low Notes", NMItems.bass, 3, -3,
            "Bring 8 bass (unspoiled).", 8, SkillHandIns.freshFood(NMItems.bass.itemID),
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_BASS_32 = deferred(filteredBring(
            "bring_bass_32", "Low Notes II", NMItems.bass, -4, 7,
            "Bring 32 bass (unspoiled).", 32, SkillHandIns.freshFood(NMItems.bass.itemID),
            "-1% pollution globally.", SkillRewardActions.addGlobalPollutionReduction(0.01F), HUSBANDRY, true),
            () -> NMSkillNodes.BRING_BASS_8);

    public static final SkillNode BRING_TROUT_8 = deferred(filteredBring(
            "bring_trout_8", "Against the Current", NMItems.trout, 4, -3,
            "Bring 8 trout (unspoiled).", 8, SkillHandIns.freshFood(NMItems.trout.itemID),
            "+1% mob loot.", SkillRewardActions.addMobLootChance(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_TROUT_32 = deferred(filteredBring(
            "bring_trout_32", "Against the Current II", NMItems.trout, -4, 6,
            "Bring 32 trout (unspoiled).", 32, SkillHandIns.freshFood(NMItems.trout.itemID),
            "+5% cistern speed.", SkillRewardActions.addCisternSpeed(0.05F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_TROUT_8);

    public static final SkillNode BRING_CARP_8 = deferred(filteredBring(
            "bring_carp_8", "Patient Waters", NMItems.carp, 5, -3,
            "Bring 8 carp (unspoiled).", 8, SkillHandIns.freshFood(NMItems.carp.itemID),
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_CARP_32 = deferred(filteredBring(
            "bring_carp_32", "Patient Waters II", NMItems.carp, -4, 5,
            "Bring 32 carp (unspoiled).", 32, SkillHandIns.freshFood(NMItems.carp.itemID),
            "+1% block breaking speed.", SkillRewardActions.addBlockBreakSpeed(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_CARP_8);

    public static final SkillNode BRING_GOLDEN_CARP_1 = deferred(filteredBring(
            "bring_golden_carp_1", "A Flash of Fortune", NMItems.goldenCarp, 8, -3,
            "Bring 1 golden carp (unspoiled).", 1, SkillHandIns.freshFood(NMItems.goldenCarp.itemID),
            "+1% rare fish chance.", SkillRewardActions.addRareFishChance(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_GOLDEN_CARP_4 = deferred(filteredBring(
            "bring_golden_carp_4", "A Flash of Fortune II", NMItems.goldenCarp, -5, 3,
            "Bring 4 golden carp (unspoiled).", 4, SkillHandIns.freshFood(NMItems.goldenCarp.itemID),
            "+2% XP gain.", SkillRewardActions.addXpGain(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_GOLDEN_CARP_1);

    public static final SkillNode BRING_MUDFISH_8 = deferred(filteredBring(
            "bring_mudfish_8", "Mudlark", NMItems.mudfish, 6, -3,
            "Bring 8 mudfish (unspoiled).", 8, SkillHandIns.freshFood(NMItems.mudfish.itemID),
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_MUDFISH_32 = deferred(filteredBring(
            "bring_mudfish_32", "Mudlark II", NMItems.mudfish, -4, 4,
            "Bring 32 mudfish (unspoiled).", 32, SkillHandIns.freshFood(NMItems.mudfish.itemID),
            "+5% millstone speed.", SkillRewardActions.addMillstoneSpeed(0.05F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_MUDFISH_8);

    public static final SkillNode BRING_CATFISH_8 = deferred(filteredBring(
            "bring_catfish_8", "Whiskered Wisdom", NMItems.catfish, 7, -3,
            "Bring 8 catfish (unspoiled).", 8, SkillHandIns.freshFood(NMItems.catfish.itemID),
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_CATFISH_32 = deferred(filteredBring(
            "bring_catfish_32", "Whiskered Wisdom II", NMItems.catfish, -4, 3,
            "Bring 32 catfish (unspoiled).", 32, SkillHandIns.freshFood(NMItems.catfish.itemID),
            "-1% pollution globally.", SkillRewardActions.addGlobalPollutionReduction(0.01F), HUSBANDRY, true),
            () -> NMSkillNodes.BRING_CATFISH_8);

    public static final SkillNode BRING_SWAMP_EEL_8 = deferred(filteredBring(
            "bring_swamp_eel_8", "Slippery Business", NMItems.swampEel, 7, -2,
            "Bring 8 swamp eel (unspoiled).", 8, SkillHandIns.freshFood(NMItems.swampEel.itemID),
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_SWAMP_EEL_32 = deferred(filteredBring(
            "bring_swamp_eel_32", "Slippery Business II", NMItems.swampEel, -4, 2,
            "Bring 32 swamp eel (unspoiled).", 32, SkillHandIns.freshFood(NMItems.swampEel.itemID),
            "+1% double nickel chance.", SkillRewardActions.addDoubleNickelRockChance(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_SWAMP_EEL_8);

    public static final SkillNode BRING_ALLIGATOR_GAR_1 = deferred(filteredBring(
            "bring_alligator_gar_1", "Living Fossil", NMItems.alligatorGar, 8, -2,
            "Bring 1 alligator gar (unspoiled).", 1, SkillHandIns.freshFood(NMItems.alligatorGar.itemID),
            "+1% rare fish chance.", SkillRewardActions.addRareFishChance(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_ALLIGATOR_GAR_4 = deferred(filteredBring(
            "bring_alligator_gar_4", "Living Fossil II", NMItems.alligatorGar, -5, 2,
            "Bring 4 alligator gar (unspoiled).", 4, SkillHandIns.freshFood(NMItems.alligatorGar.itemID),
            "+2% XP gain.", SkillRewardActions.addXpGain(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_ALLIGATOR_GAR_1);

    public static final SkillNode BRING_PIRANHA_8 = deferred(filteredBring(
            "bring_piranha_8", "Small Teeth", NMItems.piranha, 7, -1,
            "Bring 8 piranha (unspoiled).", 8, SkillHandIns.freshFood(NMItems.piranha.itemID),
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_PIRANHA_32 = deferred(filteredBring(
            "bring_piranha_32", "Small Teeth II", NMItems.piranha, -4, 1,
            "Bring 32 piranha (unspoiled).", 32, SkillHandIns.freshFood(NMItems.piranha.itemID),
            "+4% double nickel chance.", SkillRewardActions.addDoubleNickelRockChance(0.04F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_PIRANHA_8);

    public static final SkillNode BRING_NEON_TETRA_8 = deferred(filteredBring(
            "bring_neon_tetra_8", "Living Lanterns", NMItems.neonTetra, 7, 0,
            "Bring 8 neon tetra (unspoiled).", 8, SkillHandIns.freshFood(NMItems.neonTetra.itemID),
            "+1% double nickel chance.", SkillRewardActions.addDoubleNickelRockChance(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_NEON_TETRA_32 = deferred(filteredBring(
            "bring_neon_tetra_32", "Living Lanterns II", NMItems.neonTetra, -4, 0,
            "Bring 32 neon tetra (unspoiled).", 32, SkillHandIns.freshFood(NMItems.neonTetra.itemID),
            "+5% double nickel chance", SkillRewardActions.addDoubleNickelRockChance(0.05F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_NEON_TETRA_8);

    public static final SkillNode BRING_JUNGLE_CATFISH_8 = deferred(filteredBring(
            "bring_jungle_catfish_8", "Under Green Water", NMItems.jungleCatfish, 7, 1,
            "Bring 8 jungle catfish (unspoiled).", 8, SkillHandIns.freshFood(NMItems.jungleCatfish.itemID),
            "+4% carcass harvesting speed.", SkillRewardActions.addCarcassHarvestSpeed(0.04F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_JUNGLE_CATFISH_32 = deferred(filteredBring(
            "bring_jungle_catfish_32", "Under Green Water II", NMItems.jungleCatfish, -4, -1,
            "Bring 32 jungle catfish (unspoiled).", 32, SkillHandIns.freshFood(NMItems.jungleCatfish.itemID),
            "+3% double nickel chance.", SkillRewardActions.addDoubleNickelRockChance(0.03F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_JUNGLE_CATFISH_8);

    public static final SkillNode BRING_ARAPAIMA_1 = deferred(filteredBring(
            "bring_arapaima_1", "River Giant", NMItems.arapaima, 8, -1,
            "Bring 1 arapaima (unspoiled).", 1, SkillHandIns.freshFood(NMItems.arapaima.itemID),
            "+1% rare fish chance.", SkillRewardActions.addRareFishChance(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_ARAPAIMA_4 = deferred(filteredBring(
            "bring_arapaima_4", "River Giant II", NMItems.arapaima, -5, 1,
            "Bring 4 arapaima (unspoiled).", 4, SkillHandIns.freshFood(NMItems.arapaima.itemID),
            "+2% double nickel chance.", SkillRewardActions.addDoubleNickelRockChance(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_ARAPAIMA_1);

    public static final SkillNode BRING_SALMON_8 = deferred(filteredBring(
            "bring_salmon_8", "Homeward Bound", NMItems.salmon, 7, 2,
            "Bring 8 salmon (unspoiled).", 8, SkillHandIns.freshFood(NMItems.salmon.itemID),
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_SALMON_32 = deferred(filteredBring(
            "bring_salmon_32", "Homeward Bound II", NMItems.salmon, -4, -2,
            "Bring 32 salmon (unspoiled).", 32, SkillHandIns.freshFood(NMItems.salmon.itemID),
            "+5% millstone speed.", SkillRewardActions.addMillstoneSpeed(0.05F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_SALMON_8);

    public static final SkillNode BRING_PERCH_8 = deferred(filteredBring(
            "bring_perch_8", "Winter Watch", NMItems.perch, 7, 3,
            "Bring 8 perch (unspoiled).", 8, SkillHandIns.freshFood(NMItems.perch.itemID),
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_PERCH_32 = deferred(filteredBring(
            "bring_perch_32", "Winter Watch II", NMItems.perch, -4, -3,
            "Bring 32 perch (unspoiled).", 32, SkillHandIns.freshFood(NMItems.perch.itemID),
            "+5% carcass harvesting speed.", SkillRewardActions.addCarcassHarvestSpeed(0.05F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_PERCH_8);

    public static final SkillNode BRING_ICEFISH_8 = deferred(filteredBring(
            "bring_icefish_8", "Beneath the Ice", NMItems.icefish, 7, 4,
            "Bring 8 icefish (unspoiled).", 8, SkillHandIns.freshFood(NMItems.icefish.itemID),
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_ICEFISH_32 = deferred(filteredBring(
            "bring_icefish_32", "Beneath the Ice II", NMItems.icefish, -4, -4,
            "Bring 32 icefish (unspoiled).", 32, SkillHandIns.freshFood(NMItems.icefish.itemID),
            "+1% movement speed.", SkillRewardActions.addMovementSpeed(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_ICEFISH_8);

    public static final SkillNode BRING_FROSTFISH_1 = deferred(filteredBring(
            "bring_frostfish_1", "The Frozen Prize", NMItems.frostfish, 8, 0,
            "Bring 1 frostfish (unspoiled).", 1, SkillHandIns.freshFood(NMItems.frostfish.itemID),
            "+1% rare fish chance.", SkillRewardActions.addRareFishChance(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_FROSTFISH_4 = deferred(filteredBring(
            "bring_frostfish_4", "The Frozen Prize II", NMItems.frostfish, -5, 0,
            "Bring 4 frostfish (unspoiled).", 4, SkillHandIns.freshFood(NMItems.frostfish.itemID),
            "+2% XP gain.", SkillRewardActions.addXpGain(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_FROSTFISH_1);

    public static final SkillNode BRING_DESERT_MINNOW_8 = deferred(filteredBring(
            "bring_desert_minnow_8", "Little Oasis", NMItems.desertMinnow, 7, 5,
            "Bring 8 desert minnow (unspoiled).", 8, SkillHandIns.freshFood(NMItems.desertMinnow.itemID),
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_DESERT_MINNOW_32 = deferred(filteredBring(
            "bring_desert_minnow_32", "Little Oasis II", NMItems.desertMinnow, -4, -5,
            "Bring 32 desert minnow (unspoiled).", 32, SkillHandIns.freshFood(NMItems.desertMinnow.itemID),
            "+5% heat resistance.", SkillRewardActions.addHeatDamageReduction(0.05F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_DESERT_MINNOW_8);

    public static final SkillNode BRING_SANDFISH_8 = deferred(filteredBring(
            "bring_sandfish_8", "Shifting Shoals", NMItems.sandfish, 7, 6,
            "Bring 8 sandfish (unspoiled).", 8, SkillHandIns.freshFood(NMItems.sandfish.itemID),
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_SANDFISH_32 = deferred(filteredBring(
            "bring_sandfish_32", "Shifting Shoals II", NMItems.sandfish, -3, -5,
            "Bring 32 sandfish (unspoiled).", 32, SkillHandIns.freshFood(NMItems.sandfish.itemID),
            "+2% double nickel chance.", SkillRewardActions.addDoubleNickelRockChance(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_SANDFISH_8);

    public static final SkillNode BRING_TILAPIA_8 = deferred(filteredBring(
            "bring_tilapia_8", "Warmwater Welcome", NMItems.tilapia, 6, 6,
            "Bring 8 tilapia (unspoiled).", 8, SkillHandIns.freshFood(NMItems.tilapia.itemID),
            "+1% XP gain.", SkillRewardActions.addXpGain(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_TILAPIA_32 = deferred(filteredBring(
            "bring_tilapia_32", "Warmwater Welcome II", NMItems.tilapia, -2, -5,
            "Bring 32 tilapia (unspoiled).", 32, SkillHandIns.freshFood(NMItems.tilapia.itemID),
            "+5% cistern speed.", SkillRewardActions.addCisternSpeed(0.05F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_TILAPIA_8);

    public static final SkillNode BRING_DUNE_KOI_1 = deferred(filteredBring(
            "bring_dune_koi_1", "Mirage Made Real", NMItems.duneKoi, 8, 1,
            "Bring 1 dune koi (unspoiled).", 1, SkillHandIns.freshFood(NMItems.duneKoi.itemID),
            "+1% rare fish chance.", SkillRewardActions.addRareFishChance(0.01F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    public static final SkillNode BRING_DUNE_KOI_4 = deferred(filteredBring(
            "bring_dune_koi_4", "Mirage Made Real II", NMItems.duneKoi, -5, -1,
            "Bring 4 dune koi (unspoiled).", 4, SkillHandIns.freshFood(NMItems.duneKoi.itemID),
            "+2% XP gain.", SkillRewardActions.addXpGain(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_DUNE_KOI_1);

    public static final SkillNode BRING_DEBONED_RAW_FISH_16 = deferred(filteredBring(
            "bring_deboned_raw_fish_16", "Nothing Wasted", NMItems.debonedRawFish, 5, 6,
            "Bring 16 deboned raw fish (unspoiled).", 16, SkillHandIns.freshFood(NMItems.debonedRawFish.itemID),
            "+2% carcass harvesting speed.", SkillRewardActions.addCarcassHarvestSpeed(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8);

    static {
        for (PendingParents pending : PENDING_PARENTS) {
            SkillNode[] parents = new SkillNode[pending.parents.length];
            for (int i = 0; i < pending.parents.length; i++) {
                parents[i] = pending.parents[i].get();
                if (parents[i] == null) {
                    throw new IllegalStateException("Unresolved parent for skill " + pending.node.id);
                }
            }
            pending.node.parents = parents;
        }
        PENDING_PARENTS.clear();
        addMissingParents();
    }

    /**
     * Post-initialization prerequisite pass. Use SkillNode.addParents() here for
     * every new cross-tab or forward-reference parent relationship.
     */
    private static void addMissingParents() {
        BRING_SUGAR_CANE_16.addParents(BRING_SUGAR_CANE);

        // post-dragon resources must follow the actual world milestone.
        BRING_RAW_MERCURY_16.addParents(ENTER_POST_DRAGON_ERA);
        BRING_ENDER_CRYSTAL_16.addParents(ENTER_POST_DRAGON_ERA);
        BRING_ENDER_SHELL_16.addParents(ENTER_POST_DRAGON_ERA);
        BRING_DARKSUN_FRAGMENT_16.addParents(ENTER_POST_DRAGON_ERA);
        BRING_PALE_ROOT_SEEDS_8.addParents(ENTER_POST_DRAGON_ERA);
        POSSESS_BLOOD_BONE_4.addParents(BRING_NIGHTMARE_COVENANT_ESSENCE_1);

        // Mining: early materials through the brick oven.
        BRING_CLAY_BLOCK_32.addParents(BRING_CLAY_BALL_32, CRAFT_UNIQUE_RECIPE_OUTPUT_64);
        BRING_FLINT_4.addParents(BRING_FLINT_CHIP);
        BRING_GRAVEL_64.addParents(BRING_GRAVEL_PILE_32);
        BRING_STONE_STICK_64.addParents(BRING_LOOSE_STONE_64, MINE_BLOCK_1000);
        BRING_IRON_ORE_PILE_32.addParents(BRING_IRON_ORE_PILE_8);
        BRING_IRON_BLOOM_8.addParents(BRING_BRICK_32, BRING_IRON_ORE_PILE_32);
        BRING_IRON_NUGGET_32.addParents(BRING_IRON_BLOOM_8);
        BRING_IRON_INGOT.addParents(BRING_IRON_NUGGET_32);
        BRING_IRON_INGOT_8.addParents(BRING_IRON_INGOT);
        MINE_COAL_ORE_256.addParents(BRING_IRON_INGOT_8);
        MINE_IRON_ORE_256.addParents(BRING_IRON_INGOT_8);
        MINE_STONE_1000.addParents(BRING_IRON_INGOT_8);
        MINE_STRATA_ONE_STONE_3000.addParents(MINE_STRATA_ONE_STONE_1000);

        // Mining: iron tools unlock the specialty-ore and wet-processing branch.
        BRING_RAW_LITHIUM_64.addParents(BRING_IRON_INGOT_8);
        BRING_NICKEL_BEARING_ROCK_64.addParents(BRING_NICKEL_BEARING_ROCK_16);
        BRING_NICKEL_PLATE_4.addParents(BRING_IRON_BLOOM_8, BRING_NICKEL_BEARING_ROCK_64, MINE_STRATA_ONE_STONE_1000);
        BRING_UNCLEANED_CRYSTAL_SHARD_32.addParents(KILL_WITCH_4);
        BRING_CRYSTAL_POWDER_32.addParents(BRING_POLISHED_CRYSTAL_SHARD_4);
        BRING_EMERALD_16.addParents(BRING_SOUL_URN_16);
        BRING_REFINEMENT_WASTE_32.addParents(BRING_REDSTONE_16);
        BRING_STONE_BRICK_32.addParents(BRING_IRON_NUGGET_32, BRING_IRON_INGOT);
        MINE_BLOCK_1000.addParents(BRING_IRON_INGOT);
        BRING_POLISHED_CRYSTAL_SHARD_4.addParents(BRING_IRON_INGOT);
        BRING_CRUDE_OBSIDIAN_16.addParents(BRING_DIAMOND_INGOT_2, BRING_OBSIDIAN_SHARD_16);
        BRING_CARBON_RICH_IRON_MIX_16.addParents(BRING_IRON_BLOOM_8, BRING_COAL_DUST_64);
        BRING_REINFORCED_IRON_INGOT_32.addParents(BRING_IRON_ARMOR_SET, BRING_RAW_LITHIUM_64, CRAFT_CAULDRON);
        BRING_THERMAL_LAMINATE_4.addParents(BRING_DIAMOND_ARMOR_SET,
                BRING_HEAT_RESISTANT_NICKEL_COMPONENT_2, BRING_RAW_LITHIUM_64);
        BRING_QUARTZGLASS_INGOT_8.addParents(BRING_QUARTZ_DUST_32, BRING_NETHERRACK_TIER_ONE_64);
        BRING_TUNGSTEN_PLATE_8.addParents(BRING_TUNGSTEN_INGOT_8,
                BRING_PIGHIDE_STRING_16, BRING_QUARTZGLASS_INGOT_8);
        BRING_CORESTEEL_INGOT_8.addParents(BRING_TUNGSTEN_PLATE_8, BRING_DENSE_NETHERRACK_CORE_16);
        BRING_UNSTABLE_DEADZONE_CHARGE_4.addParents(BRING_CORESTEEL_INGOT_8,
                BRING_DEADZONE_SHARD_64, BRING_STEEL_NUGGET_32);
        BRING_PRESSURE_REGULATOR_2.addParents(BRING_QUARTZGLASS_INGOT_8,
                BRING_TUNGSTEN_PLATE_8, BRING_REDSTONE_256, BRING_REFINED_REDSTONE_16);
        BRING_BLACKGLASS_PLATE_4.addParents(BRING_OBSIDIAN_BRICK_16, BRING_TUNGSTEN_PLATE_8);
        BRING_VERDANT_PLATE_4.addParents(BRING_EMERALD_16, BRING_GOLD_INGOT_16);
        BRING_SOLAR_CLOTH_4.addParents(BRING_UNSTABLE_DEADZONE_CHARGE_4,
                BRING_PRESSURE_REGULATOR_2, BRING_BLACKGLASS_PLATE_4,
                BRING_VERDANT_PLATE_4, BRING_THERMAL_LAMINATE_4);
        BRING_SIGNAL_ALLOY_INGOT_8.addParents(BRING_NICKEL_PLATE_4);
        BRING_AZURE_CERAMIC_INGOT_8.addParents(BRING_LAPIS_LAZULI_64, BRING_GLASS_64);
        BRING_PRISMATIC_INGOT_8.addParents(BRING_POLISHED_CRYSTAL_SHARD_4, BRING_NICKEL_PLATE_4);
        BRING_REFINED_PRISMA_ARMOR.addParents(BRING_PRISMATIC_INGOT_8, BRING_BLOOD_INGOT_16);
        BRING_GLASS_ARMOR.addParents(BRING_GLASS_64, BRING_COAL_DUST_32);
        BRING_DARK_INGOT_8.addParents(BRING_UNSTABLE_DEADZONE_CHARGE_4, BRING_SOULFORGED_STEEL_INGOT_8);
        BRING_SEALED_QUICKSILVER_INGOT_4.addParents(BRING_MERCURY_AMALGAM_8, BRING_TUNGSTEN_INGOT_8);
        BRING_ENDSTONE_ANCHOR_ARMOR.addParents(BRING_PALE_ROOT_RESIN_8, BRING_ENDER_SHELL_POWDER_16,
                BRING_PHASE_STEEL_8, BRING_ENDSTONE_CERAMIC_PLATE_8);
        BRING_ENDSTONE_CERAMIC_PLATE_8.addParents(BRING_PALE_ROOT_RESIN_8,
                BRING_ENDER_SHELL_POWDER_16, BRING_PHASE_STEEL_8);
        BRING_ENDER_MECHANISM_4.addParents(BRING_SEALED_QUICKSILVER_PLATE_4);

        // all five extraction contributions must precede the first diamond rock.
        BRING_DIAMOND_BEARING_ROCK_16.addParents(
                BRING_IRON_ANVIL,
                BRING_REFINED_LITHIUM,
                BRING_POLISHED_CRYSTAL_SHARD_4,
                BRING_BLOOD_ORB,
                BRING_PRECISION_CRYSTAL_GEAR);
        BRING_DIAMOND_8.addParents(
                BRING_LITHIUM_SALT_16,
                BRING_REFINED_LITHIUM,
                BRING_POLISHED_CRYSTAL_SHARD_4,
                BRING_BLOOD_ORB,
                BRING_PRECISION_CRYSTAL_GEAR,
                BRING_REDSTONE_16,
                BRING_DIAMOND_BEARING_ROCK_16);
        BRING_FAILED_DIAMOND_REFINEMENT_16.addParents(
                BRING_DIAMOND_8,
                BRING_NICKEL_PLATE_4,
                BRING_REDSTONE_16);
        BRING_IRON_ANVIL.addParents(
                BRING_STRATA_ONE_LOOSE_COBBLESTONE_128,
                BRING_IRON_ORE_CHUNK_32,
                CRAFT_CAULDRON,
                CRAFT_UNIQUE_RECIPE_OUTPUT_64,
                KILL_MOB_250,
                MINE_STONE_1000,
                KILL_WITCH_4);
        MINE_DIAMOND_ORE_100.addParents(BRING_DIAMOND_BEARING_ROCK_16);
        BRING_DIAMOND_INGOT_8.addParents(BRING_DIAMOND_8, BRING_NICKEL_PLATE_4);
        BRING_DIAMOND_HAMMER.addParents(BRING_DIAMOND_8);
        BRING_REFINED_DIAMOND_INGOT.addParents(
                BRING_DIAMOND_INGOT_8,
                BRING_DENSE_NETHERRACK_CORE_16,
                BRING_HEAT_RESISTANT_NICKEL_COMPONENT_2,
                BRING_PRECISION_CRYSTAL_GEAR);

        // Soulforge metallurgy and its direct products.
        BRING_STEEL_NUGGET_32.addParents(BRING_SOULFORGED_STEEL_INGOT_8);
        BRING_SOULFORGED_STEEL_INGOT_16.addParents(BRING_STEEL_NUGGET_32);
        BRING_STEEL_HAMMER.addParents(BRING_SOULFORGED_STEEL_INGOT_16);
        BRING_MAIL_16.addParents(BRING_IRON_NUGGET_32);
        BRING_STONE_BRICK_64.addParents(BRING_STONE_BRICK_32);

        // Husbandry: tools, farming, food processing, and animal husbandry.
        HARVEST_TALL_GRASS_1000.addParents(BRING_IRON_INGOT_8);
        PLANT_SAPLING_100.addParents(BRING_IRON_INGOT_8);
        REMOVE_WEED_500.addParents(BRING_IRON_INGOT_8);
        CATCH_FISH_50.addParents(BRING_BONE_FISH_HOOK_8, BRING_STRING_32);
        COOK_FOOD_200.addParents(BRING_BRICK_32);
        BREAK_DIRT_1000.addParents(BRING_IRON_INGOT_8);
        BRING_CALAMARI_16.addParents(CATCH_FISH_50);
        PLANT_CROP_200.addParents(BRING_IRON_INGOT_8);
        BRING_WOOL_128.addParents(BRING_BONE_CLUB_4);
        BREED_ANIMAL_50.addParents(BRING_CHOCOLATE_16);
        MILK_COW_100.addParents(BRING_IRON_INGOT_8);
        BRING_PUMPKIN_8.addParents(BRING_IRON_INGOT_8);
        BRING_PUMPKIN_64.addParents(BRING_IRON_INGOT_8);
        BRING_MELON_BLOCK_64.addParents(BRING_IRON_INGOT_8);
        BRING_BONEMEAL_256.addParents(BRING_BONE_128, BRING_WINDMILL_4);
        BRING_BONE_CARVING_16.addParents(BRING_BONE_16);
        BRING_HEMP_32.addParents(PLANT_CROP_200, BRING_IRON_INGOT_8);
        BRING_HEMP_FIBER_32.addParents(PLANT_CROP_200, BRING_REDSTONE_16);
        BRING_SCOURED_LEATHER_16.addParents(BRING_LEATHER_16, CRAFT_CAULDRON);
        BRING_CUT_SCOURED_LEATHER_16.addParents(BRING_SCOURED_LEATHER_16, BRING_IRON_INGOT_8);
        BRING_TANNED_LEATHER_16.addParents(BRING_CUT_SCOURED_LEATHER_16);
        BRING_LEATHER_STRAP_16.addParents(BRING_TANNED_LEATHER_16);
        BRING_STRAW_32.addParents(BRING_IRON_INGOT_8);
        BRING_POTASH_16.addParents(BRING_BRICK_32);
        BRING_DUNG_16.addParents(TAME_ANIMAL_1);
        BRING_TALLOW_16.addParents(CRAFT_CAULDRON);
        BRING_FLOUR_32.addParents(HARVEST_MATURE_CROP_500, BRING_WINDMILL_4);
        BRING_RAW_EGG_16.addParents(BRING_FEATHER_64);
        BRING_FEATHER_64.addParents(BRING_FEATHER_32);
        BRING_BEDROLL.addParents(BRING_FABRIC_16);
        BRING_VINE_256.addParents(BRING_IRON_INGOT_8);
        BRING_VINE_TRAP_16.addParents(BRING_VINE_256);
        BRING_COCOA_POWDER_256.addParents(BRING_COCOA_BEAN_16, BRING_WINDMILL_4);
        BRING_GLUE_SLURRY_16.addParents(BRING_COAL_DUST_32, BRING_CUT_SCOURED_LEATHER_16,
                BRING_BONEMEAL_256, BRING_DYE_64, BRING_REDSTONE_16);
        CATCH_RARE_ITEM_16.addParents(CATCH_FISH_50);
        BRING_SUGAR_CANE_256.addParents(BRING_SUGAR_CANE_16, BRING_LITHIUM_SALT_16);
        BRING_PLANT_FIBER_1024.addParents(BRING_IRON_INGOT);

        // Ritual: portal access, difficult mob drops, and cauldron chemistry.
        BRING_WITCH_WART_64.addParents(KILL_WITCH_4);
        BRING_ENCHANTMENT_TABLE.addParents(MINE_DIAMOND_ORE_100);
        BRING_BLOOD_ORB_64.addParents(BRING_IRON_INGOT_8);
        BRING_VESSEL_OF_THE_DRAGON.addParents(BRING_DIAMOND_INGOT_8);
        CRAFT_CAULDRON.addParents(BRING_IRON_INGOT_8, BRING_IRON_ORE_CHUNK_8, BRING_STRATA_ONE_LOOSE_COBBLESTONE_128);
        BRING_SPIDER_EYE_64.addParents(KILL_SPIDER_100);
        BRING_END_ACCORD.addParents(KILL_WITHER, BRING_END_ACCORD_FRAGMENT_4);
        BRING_NETHER_INVOCATION_SEAL.addParents(BRING_INVOCATION_FRAGMENT_4);
        BRING_INVOCATION_FRAGMENT_4.addParents(KILL_ENDERMAN_50, REACH_XP_LEVEL_50, BRING_VESSEL_OF_THE_DRAGON_2,
                BRING_BOTTLE_OF_ENCHANTING_64);
        BRING_GUNPOWDER_64.addParents(CRAFT_CAULDRON, BRING_BRIMSTONE_16);
        BRING_RUNED_WITHER_SKELETON_SKULL.addParents(BRING_NETHERRACK_TIER_ONE_64);
        BRING_SILK_16.addParents(KILL_SPIDER_100);
        BRING_UNFIRED_NETHER_BRICK_16.addParents(BRING_NETHERRACK_TIER_ONE_64);
        BRING_SOUL_URN_16.addParents(BRING_SOUL_SAND_PILE_32, BRING_IRON_INGOT_8);
        BRING_ENDER_PEARL_16.addParents(KILL_ENDERMAN_50);
        BRING_GUNPOWDER_16.addParents(CRAFT_CAULDRON, BRING_BRIMSTONE_16);
        BRING_BLASTING_OIL_16.addParents(BRING_GUNPOWDER_16);
        BRING_CANDLE_16.addParents(BRING_TALLOW_16);
        BREW_POTION_64.addParents(CRAFT_CAULDRON, BRING_CANDLE_16);

        // Knowledge: written records, machinery, mineral processing, and trade.
        BRING_BOOK.addParents(BRING_PAPER_64, BRING_LEATHER_16);
        BRING_REDSTONE_16.addParents(BRING_IRON_INGOT_8);
        BRING_PRECISION_CRYSTAL_GEAR.addParents(BRING_POLISHED_CRYSTAL_SHARD_4,
                BRING_NICKEL_PLATE_4, BRING_CRYSTAL_POWDER_32);
        TRADE_100.addParents(BRING_SOUL_URN_16);
        BRING_BOTTLE_OF_ENCHANTING_64.addParents(KILL_WITCH_4);
        CRAFT_BOOKSHELF_64.addParents(BRING_SAW);
        BRING_LAPIS_LAZULI_64.addParents(BRING_REDSTONE_16, BRING_IRON_INGOT_8);
        BRING_GOLDEN_APPLE_4.addParents(BRING_GOLD_INGOT_16);
        BRING_ENCHANTED_GOLDEN_APPLE.addParents(BRING_GOLDEN_APPLE_4);
        BRING_GLASS_64.addParents(BRING_IRON_INGOT_8);
        BRING_ITEM_FRAME_27.addParents(BRING_LEATHER_16);
        BRING_WRITTEN_BOOK_3.addParents(BRING_BOOK, BRING_DYE_64, BRING_FEATHER_32);
        BRING_PAPER_64.addParents(BRING_SUGAR_CANE);
        BRING_GLUE_16.addParents(BRING_GLUE_SLURRY_16);
        BRING_GEAR_64.addParents(BRING_WOODEN_GEAR_12);
        BRING_GOLD_NUGGET_32.addParents(BRING_IRON_INGOT_8);
        BRING_GOLD_INGOT_16.addParents(BRING_GOLD_NUGGET_32);
        BRING_DIAMOND_16.addParents(BRING_DIAMOND_8);
        BRING_STEEL_PRESSURE_PLATE_8.addParents(BRING_SOULFORGED_STEEL_INGOT_16);
        BRING_REDSTONE_LATCH_16.addParents(BRING_REDSTONE_BLOCK_12);
        BRING_POCKET_SUNDIAL_8.addParents(BRING_GOLD_INGOT_16, BRING_REDSTONE_16);
        BRING_COMPASS_8.addParents(BRING_IRON_INGOT_8, BRING_REDSTONE_16);
        BRING_RAIL_32.addParents(BRING_IRON_NUGGET_32);
        BRING_WOODEN_SIDING_32.addParents(BRING_SAW);
        BRING_SOAP_16.addParents(BRING_TALLOW_16);
        BRING_LIBRARIAN_ENDER_TREATISE.addParents(KILL_WITHER);
        BRING_MUSIC_RECORD_16.addParents(BRING_SOUL_URN_16);
        COMPLETE_IRON_AGE_ACHIEVEMENTS.addParents(BRING_SOUL_URN_16);
        BRING_DYE_64.addParents(BRING_DANDELION_16, BRING_POPPY_16);
        BRING_SLAB_1000.addParents(BRING_SAW);
        BRING_SAW.addParents(BRING_WINDMILL_4);
        BRING_LADDER_64.addParents(BRING_WOODEN_SIDING_32);
        BRING_STATION_RAIL_16.addParents(BRING_RAIL_32, BRING_REDSTONE_LATCH_16);
        BRING_AQUAMARINE_16.addParents(BRING_IRON_INGOT_8);
        BRING_REDSTONE_BLOCK_12.addParents(BRING_REDSTONE_16);
        BRING_LAPIS_BLOCK_16.addParents(BRING_LAPIS_LAZULI_64);
        CRAFT_BOOK_64.addParents(BRING_BOOK_16);

        // Combat: dependable weapons and armor precede advanced kills and loot.
        BRING_STICK_16.addParents(BRING_STICK_4);
        BRING_WOODEN_CLUB_4.addParents(BRING_STICK_16);
        BRING_BONE_CLUB_4.addParents(KILL_MOB_16, BRING_WOODEN_CLUB_4, BRING_BONE_128);
        KILL_MOB_250.addParents(BRING_BONE_CLUB_4);
        KILL_ZOMBIE_100.addParents(BRING_BONE_CLUB_4);
        //KILL_SKELETON_100.addParents(BRING_BONE_CLUB_4);
        KILL_SPIDER_100.addParents(BRING_BONE_CLUB_4);
        BRING_STRING_32.addParents(KILL_SPIDER_100);
        BRING_LEATHER_16.addParents(KILL_MOB_16);
        BRING_BONE_128.addParents(KILL_SKELETON_100);
        BRING_LEATHER_ARMOR_SET.addParents(BRING_LEATHER_16);
        BRING_PADDED_ARMOR_SET.addParents(BRING_LEATHER_ARMOR_SET);
        BRING_GIMP_ARMOR_SET.addParents(BRING_PADDED_ARMOR_SET);
        BRING_CHAIN_ARMOR_SET.addParents(BRING_PADDED_ARMOR_SET);
        BRING_IRON_ARMOR_SET.addParents(BRING_IRON_INGOT_8, BRING_CHAIN_ARMOR_SET);
        BRING_GOLD_ARMOR_SET.addParents(BRING_IRON_ARMOR_SET, BRING_GOLD_INGOT_16);
        BRING_DIAMOND_ARMOR_SET.addParents(BRING_GOLD_ARMOR_SET, BRING_DIAMOND_8);
        BRING_STEEL_ARMOR_SET.addParents(BRING_BLOOD_ARMOR_SET, BRING_SOULFORGED_STEEL_INGOT_16);
        BRING_BLOOD_ARMOR_SET.addParents(BRING_DIAMOND_ARMOR_SET, BRING_BLOOD_ORB_64);
        KILL_WITCH_4.addParents(BRING_IRON_SWORD);
        KILL_ENDERMAN_50.addParents(BRING_IRON_ARMOR_SET);
        BRING_ENDER_PEARL.addParents(KILL_ENDERMAN_50);
        BRING_ROTTEN_FLESH_BLOCK_64.addParents(BRING_WOODEN_GEAR_12);
        BRING_CREEPER_OYSTER_64.addParents(KILL_MOB_250);
        BRING_MYSTERIOUS_GLAND_64.addParents(BRING_CALAMARI_16, BRING_MYSTERIOUS_GLAND_8);
        KILL_SLIME_64.addParents(BRING_IRON_ARMOR_SET);
        BRING_BLAZE_ROD_16.addParents(BRING_NETHERRACK_TIER_ONE_64);
        KILL_WITHER.addParents(BRING_RUNED_WITHER_SKELETON_SKULL);
        BRING_FLINT_64.addParents(BRING_FLINT_4);

        BRING_NETHER_STICK_16.addParents(BRING_CRUDE_OBSIDIAN_16);
        BRING_NETHERRACK_CHUNK_16.addParents(BRING_CRUDE_OBSIDIAN_16);
        BRING_ASH_CLUMP_16.addParents(BRING_CRUDE_OBSIDIAN_16);
        BRING_SOUL_CHIP_16.addParents(BRING_CRUDE_OBSIDIAN_16);
        BRING_PIG_HIDE_16.addParents(BRING_CRUDE_OBSIDIAN_16);
        BRING_QUARTZ_DUST_32.addParents(BRING_SOUL_FLINT_4);
        BRING_OBSIDIAN_SHARD_16.addParents(BRING_DIAMOND_INGOT_2, BRING_BLOOD_ORB_64, BRING_VESSEL_OF_THE_DRAGON,
                BRING_ENCHANTMENT_TABLE, KILL_MOB_250);
        BRING_SOUL_FLINT_4.addParents(BRING_SOUL_CHIP_16);


    }

    public static void initialize() {
    }

    @SafeVarargs
    private static SkillNode deferred(SkillNode node, Supplier<SkillNode>... parents) {
        PENDING_PARENTS.add(new PendingParents(node, parents));
        return node;
    }

    private static final class PendingParents {
        private final SkillNode node;
        private final Supplier<SkillNode>[] parents;

        private PendingParents(SkillNode node, Supplier<SkillNode>[] parents) {
            this.node = node;
            this.parents = parents;
        }
    }

    private static SkillNode bring(String id, String name, Object icon, int x, int y, String requirement,
                                   int itemId, int damage, boolean matchDamage, int count,
                                   String rewardText, SkillUnlockAction reward, SkillBranch branch,
                                   boolean worldReward, SkillNode... parents) {
        SkillNodeProvider.BuildStep step = getBuilder().id(loc(id)).name(name).icon(stack(icon)).displayLocation(x, y)
                .requirementText(requirement)
                .triggerCondition((player, world) -> SkillInventory.has(player, itemId, damage, matchDamage, count))
                .onUnlockConsume((player, world) -> SkillInventory.consume(player, itemId, damage, matchDamage, count));
        if (parents.length > 0) step.parents(parents);
        step.reward(rewardText, reward);
        if (worldReward) step.worldReward();
        return step.build().register(branch);
    }

    private static SkillNode bringExperience(String id, String name, int x, int y, int levels,
                                             String rewardText, SkillUnlockAction reward, SkillNode... parents) {
        return getBuilder().id(loc(id)).name(name).icon(Item.expBottle).displayLocation(x, y)
                .requirementText("Bring " + levels + " XP " + (levels == 1 ? "level." : "levels."))
                .triggerCondition((player, world) -> player.experienceLevel >= levels)
                .parents(parents)
                .onUnlockConsume((player, world) -> player.addExperienceLevel(-levels))
                .reward(rewardText, reward).build().register(KNOWLEDGE);
    }

    private static SkillNode filteredBring(String id, String name, Object icon, int x, int y, String requirement,
                                           int count, BiPredicate<net.minecraft.src.EntityPlayer, ItemStack> matches,
                                           String rewardText, SkillUnlockAction reward, SkillBranch branch,
                                           boolean worldReward, SkillNode... parents) {
        SkillNodeProvider.BuildStep step = getBuilder().id(loc(id)).name(name).icon(stack(icon)).displayLocation(x, y)
                .requirementText(requirement)
                .triggerCondition((player, world) -> SkillInventory.hasMatching(player, count, matches))
                .onUnlockConsume((player, world) -> SkillInventory.consumeMatching(player, count, matches));
        if (parents.length > 0) step.parents(parents);
        step.reward(rewardText, reward);
        if (worldReward) step.worldReward();
        return step.build().register(branch);
    }

    // optional catches from the fishing depths.
    public static final SkillNode BRING_JELLYFISH_2 = deferred(filteredBring(
            "bring_jellyfish_2", "Drifting Lanterns", NMItems.jellyfish, 8, 2,
            "Bring 2 jellyfish (unspoiled).", 2, SkillHandIns.freshFood(NMItems.jellyfish.itemID),
            "+2% oxygen conservation.", SkillRewardActions.addOxygenLossReduction(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8, () -> NMSkillNodes.BRING_RAW_FISH_16);

    public static final SkillNode BRING_BABY_SQUID_3 = deferred(filteredBring(
            "bring_baby_squid_3", "Little White Arms", NMItems.babySquid, 8, 3,
            "Bring 3 baby squid (unspoiled).", 3, SkillHandIns.freshFood(NMItems.babySquid.itemID),
            "Food spoils 5% more slowly.", SkillRewardActions.slowFoodSpoilage(), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8, () -> NMSkillNodes.BRING_RAW_FISH_16);

    public static final SkillNode BRING_PUFFERFISH_2 = deferred(filteredBring(
            "bring_pufferfish_2", "Handle With Care", NMItems.pufferfish, 8, 4,
            "Bring 2 pufferfish (unspoiled).", 2, SkillHandIns.freshFood(NMItems.pufferfish.itemID),
            "+2% oxygen conservation.", SkillRewardActions.addOxygenLossReduction(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8, () -> NMSkillNodes.BRING_RAW_FISH_16);

    public static final SkillNode BRING_ELECTRIC_EEL_2 = deferred(filteredBring(
            "bring_electric_eel_2", "River Current", NMItems.electricEel, 8, 5,
            "Bring 2 electric eel (unspoiled).", 2, SkillHandIns.freshFood(NMItems.electricEel.itemID),
            "+2% melee damage.", SkillRewardActions.addMeleeDamage(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8, () -> NMSkillNodes.BRING_RAW_FISH_16);

    public static final SkillNode BRING_STONEFISH_2 = deferred(filteredBring(
            "bring_stonefish_2", "Stones That Swim", NMItems.stonefish, 8, 6,
            "Bring 2 stonefish (unspoiled).", 2, SkillHandIns.freshFood(NMItems.stonefish.itemID),
            "+2% mob loot chance.", SkillRewardActions.addMobLootChance(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8, () -> NMSkillNodes.BRING_RAW_FISH_16);

    public static final SkillNode BRING_LIONFISH_2 = deferred(filteredBring(
            "bring_lionfish_2", "Striped Warning", NMItems.lionfish, 8, 7,
            "Bring 2 lionfish (unspoiled).", 2, SkillHandIns.freshFood(NMItems.lionfish.itemID),
            "+2% melee damage.", SkillRewardActions.addMeleeDamage(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BONE_FISH_HOOK_8, () -> NMSkillNodes.BRING_RAW_FISH_16);

    public static final SkillNode BRING_SUNFISH_1 = deferred(filteredBring(
            "bring_sunfish_1", "A Heavy Sun", NMItems.sunfish, 0, -5,
            "Bring 1 sunfish (unspoiled).", 1, SkillHandIns.freshFood(NMItems.sunfish.itemID),
            "+2% carcass harvesting speed.", SkillRewardActions.addCarcassHarvestSpeed(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_SWORDFISH_1);

    public static final SkillNode BRING_BLOBFISH_1 = deferred(filteredBring(
            "bring_blobfish_1", "Under Pressure", NMItems.blobfish, -5, -2,
            "Bring 1 blobfish (unspoiled).", 1, SkillHandIns.freshFood(NMItems.blobfish.itemID),
            "+2% XP gain.", SkillRewardActions.addXpGain(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_SUNFISH_1);

    public static final SkillNode BRING_ANGLERFISH_1 = deferred(filteredBring(
            "bring_anglerfish_1", "Light In The Dark", NMItems.anglerfish, -5, -3,
            "Bring 1 anglerfish (unspoiled).", 1, SkillHandIns.freshFood(NMItems.anglerfish.itemID),
            "+2% mob loot chance.", SkillRewardActions.addMobLootChance(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BLOBFISH_1);

    public static final SkillNode BRING_OARFISH_1 = deferred(filteredBring(
            "bring_oarfish_1", "Silver Ribbon", NMItems.oarfish, 4, -6,
            "Bring 1 oarfish (unspoiled).", 1, SkillHandIns.freshFood(NMItems.oarfish.itemID),
            "+2% movement speed.", SkillRewardActions.addMovementSpeed(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_ANGLERFISH_1);

    public static final SkillNode BRING_PEARL_1 = deferred(bring(
            "bring_pearl_1", "A Quiet Treasure", NMItems.pearl, 5, -6,
            "Bring 1 pearl.", NMItems.pearl.itemID, 0, false, 1,
            "+2% XP gain.", SkillRewardActions.addXpGain(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_OARFISH_1);

    public static final SkillNode BRING_GIANT_SQUID_MANTLE_1 = deferred(filteredBring(
            "bring_giant_squid_mantle_1", "Crimson Depths", NMItems.giantSquidMantle, 6, -6,
            "Bring 1 giant squid mantle (unspoiled).", 1, SkillHandIns.freshFood(NMItems.giantSquidMantle.itemID),
            "+5% oxygen conservation.", SkillRewardActions.addOxygenLossReduction(0.05F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_OARFISH_1, () -> NMSkillNodes.CATCH_BLUE_SQUID_1);

    public static final SkillNode CATCH_BLUE_SQUID_1 = deferred(counter(
            "catch_blue_squid_1", "A Rather Lively Catch", NMItems.calamari, -1, -5,
            "Reel in 1 living blue squid.", (player, world) -> SkillHandler.getPlayerData(player).blueSquidCaught >= 1,
            "+2% carcass harvesting speed.", SkillRewardActions.addCarcassHarvestSpeed(0.02F), HUSBANDRY, false),
            () -> NMSkillNodes.BRING_BABY_SQUID_3);

    private static SkillNode specialBring(String id, String name, Object icon, int x, int y, String requirement,
                                          int count, String rewardText, SkillUnlockAction reward, SkillBranch branch,
                                          boolean worldReward, SkillNode... parents) {
        Item[] rareFish = rareFish();
        SkillNodeProvider.BuildStep step = getBuilder().id(loc(id)).name(name).icon(stack(icon)).displayLocation(x, y)
                .requirementText(requirement)
                .triggerCondition((player, world) -> SkillInventory.hasAny(player, count, rareFish))
                .onUnlockConsume((player, world) -> SkillInventory.consumeAny(player, count, rareFish));
        if (parents.length > 0) step.parents(parents);
        step.reward(rewardText, reward);
        if (worldReward) step.worldReward();
        return step.build().register(branch);
    }

    public static java.util.List<SkillNode> getNetherAccessNodes() {
        return java.util.List.of(
                BRING_IRON_INGOT,
                BRING_CRUDE_OBSIDIAN_16,
                TAME_ANIMAL_8,
                VISIT_UNIQUE_BIOME_10,
                BRING_ENCHANTMENT_TABLE,
                BRING_BLOOD_ORB_64,
                BRING_VESSEL_OF_THE_DRAGON,
                KILL_MOB_250,
                BRING_MILLSTONE_1,
                BRING_AXLE_1,
                BRING_GEARBOX_8,
                BRING_WINDMILL_4,
                BRING_SAW,
                BRING_FABRIC_16,
                BRING_LEATHER_STRAP_16,
                BRING_GLASS_64,
                BRING_OXYGEN_APPARATUS,
                BRING_HEAT_RESISTANT_NICKEL_COMPONENT_2,
                BRING_DYE_BLEND_16,
                BRING_REINFORCED_IRON_INGOT_32);
    }

    public static void refreshSlabItems() {
        java.util.List<Item> slabs = new java.util.ArrayList<>();
        for (Block block : Block.blocksList) {
            if ((block instanceof api.block.blocks.SlabBlock || block instanceof net.minecraft.src.BlockHalfSlab && !block.isOpaqueCube()) && Item.itemsList[block.blockID] != null) {
                slabs.add(Item.itemsList[block.blockID]);
            }
        }
        slabItems = slabs.toArray(new Item[0]);
    }

    private static Item[] getSlabItems() {
        if (slabItems == null) refreshSlabItems();
        return slabItems;
    }

    private static Item[] getLogItems() {
        if (logItems == null) {
            List<Item> logs = new ArrayList<>();
            for (Item item : Item.itemsList) {
                if (item != null && BTWTags.logs.test(new ItemStack(item))) logs.add(item);
            }
            logItems = logs.toArray(new Item[0]);
        }
        return logItems;
    }

    private static SkillNode bringAny(
            String id, String name, Object icon, int x, int y, String requirement, int count, Item[] items,
            String rewardText, SkillUnlockAction reward, SkillBranch branch, boolean worldReward,
            SkillNode... parents) {
        return bringAny(id, name, icon, x, y, requirement, count, () -> items,
                rewardText, reward, branch, worldReward, parents);
    }

    private static SkillNode bringAny(
            String id, String name, Object icon, int x, int y, String requirement, int count, Supplier<Item[]> items,
            String rewardText, SkillUnlockAction reward, SkillBranch branch, boolean worldReward,
            SkillNode... parents) {
        SkillNodeProvider.BuildStep step = getBuilder().id(loc(id)).name(name).icon(stack(icon)).displayLocation(x, y)
                .requirementText(requirement)
                .triggerCondition((player, world) -> SkillInventory.hasAny(player, count, items.get()))
                .onUnlockConsume((player, world) -> SkillInventory.consumeAny(player, count, items.get()));
        if (parents.length > 0) step.parents(parents);
        step.reward(rewardText, reward);
        if (worldReward) step.worldReward();
        return step.build().register(branch);
    }

    private static SkillNode itemSet(
            String id, String name, Object icon, int x, int y, String requirement, Item[] items,
            String rewardText, SkillUnlockAction reward, SkillBranch branch, boolean worldReward,
            SkillNode... parents) {
        SkillNodeProvider.BuildStep step = getBuilder().id(loc(id)).name(name).icon(stack(icon)).displayLocation(x, y)
                .requirementText(requirement)
                .triggerCondition((player, world) -> {
                    for (Item item : items) {
                        if (!SkillInventory.has(player, item, 1)) return false;
                    }
                    return true;
                })
                .onUnlockConsume((player, world) -> {
                    for (Item item : items) SkillInventory.consume(player, item, 1);
                });
        if (parents.length > 0) step.parents(parents);
        step.reward(rewardText, reward);
        if (worldReward) step.worldReward();
        return step.build().register(branch);
    }

    private static SkillNode armorSet(
            String id,
            String name,
            Object icon,
            int x,
            int y,
            String requirement,
            String rewardText,
            SkillUnlockAction reward,
            SkillBranch branch,
            boolean worldReward,
            SkillNode... parents) {
        Item[] armor = {
                BTWItems.tannedLeatherHelmet,
                BTWItems.tannedLeatherChest,
                BTWItems.tannedLeatherLeggings,
                BTWItems.tannedLeatherBoots
        };
        SkillNodeProvider.BuildStep step = getBuilder()
                .id(loc(id))
                .name(name)
                .icon(stack(icon))
                .displayLocation(x, y)
                .requirementText(requirement)
                .triggerCondition((player, world) -> {
                    for (Item item : armor) {
                        if (!SkillInventory.has(player, item, 1)) {
                            return false;
                        }
                    }
                    return true;
                })
                .onUnlockConsume((player, world) -> {
                    for (Item item : armor) {
                        SkillInventory.consume(player, item, 1);
                    }
                });
        if (parents.length > 0) {
            step.parents(parents);
        }
        step.reward(rewardText, reward);
        if (worldReward) {
            step.worldReward();
        }
        return step.build().register(branch);
    }

    private static SkillNode recordBring(
            String id,
            String name,
            Object icon,
            int x,
            int y,
            String requirement,
            String rewardText,
            SkillUnlockAction reward,
            SkillBranch branch,
            boolean worldReward,
            SkillNode... parents) {
        Item[] records = {
                Item.record13,
                Item.recordCat,
                Item.recordBlocks,
                Item.recordChirp,
                Item.recordFar,
                Item.recordMall,
                Item.recordMellohi,
                Item.recordStal,
                Item.recordStrad,
                Item.recordWard,
                Item.record11,
                Item.recordWait
        };
        SkillNodeProvider.BuildStep step = getBuilder()
                .id(loc(id))
                .name(name)
                .icon(stack(icon))
                .displayLocation(x, y)
                .requirementText(requirement)
                .triggerCondition((player, world) -> SkillInventory.hasAny(player, 16, records))
                .onUnlockConsume((player, world) -> SkillInventory.consumeAny(player, 16, records));
        if (parents.length > 0) {
            step.parents(parents);
        }
        step.reward(rewardText, reward);
        if (worldReward) {
            step.worldReward();
        }
        return step.build().register(branch);
    }

    private static SkillNode counter(String id, String name, Object icon, int x, int y, String requirement,
                                     SkillCondition condition, String rewardText, SkillUnlockAction reward,
                                     SkillBranch branch, boolean worldReward, SkillNode... parents) {
        SkillNodeProvider.BuildStep step = getBuilder().id(loc(id)).name(name).icon(stack(icon)).displayLocation(x, y)
                .requirementText(requirement).triggerCondition(condition);
        if (parents.length > 0) step.parents(parents);
        step.reward(rewardText, reward);
        if (worldReward) step.worldReward();
        return step.build().register(branch);
    }

    private static ItemStack stack(Object icon) {
        if (icon instanceof ItemStack stack) return stack;
        if (icon instanceof Item item) return new ItemStack(item);
        if (icon instanceof Block block) return new ItemStack(block);
        throw new IllegalArgumentException("Unsupported skill icon: " + icon);
    }

    private static SkillUnlockAction combine(SkillUnlockAction... actions) {
        return (player, world) -> {
            for (SkillUnlockAction action : actions) action.apply(player, world);
        };
    }

    private static Item[] rareFish() {
        return new Item[]{NMItems.swordfish, NMItems.goldenCarp, NMItems.alligatorGar,
                NMItems.arapaima, NMItems.frostfish, NMItems.duneKoi, NMItems.jellyfish, NMItems.babySquid,
                NMItems.blobfish, NMItems.anglerfish, NMItems.oarfish, NMItems.electricEel, NMItems.pufferfish,
                NMItems.sunfish, NMItems.stonefish, NMItems.lionfish};
    }

    private static ResourceLocation loc(String path) {
        return new ResourceLocation(NMFields.modID, "skill/" + path);
    }
}
