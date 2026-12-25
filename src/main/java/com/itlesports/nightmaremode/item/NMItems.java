package com.itlesports.nightmaremode.item;

import api.item.items.AxeItem;
import api.item.items.HoeItem;
import btw.item.BTWTags;
import btw.item.BTWItems;
import btw.item.items.*;
import com.itlesports.nightmaremode.agriculture.ChunkAttribute;
import com.itlesports.nightmaremode.agriculture.ChunkAttributeManager;
import com.itlesports.nightmaremode.block.blocks.BlockDryingGrass;
import com.itlesports.nightmaremode.block.blocks.templates.NMPlaceAsBlockItem;
import com.itlesports.nightmaremode.item.items.*;
import com.itlesports.nightmaremode.item.items.bloodItems.*;
import com.itlesports.nightmaremode.item.items.template.*;
import com.itlesports.nightmaremode.mixin.interfaces.ItemAccessor;
import com.itlesports.nightmaremode.skill.item.ItemSkillBook;
import com.itlesports.nightmaremode.util.AutoAnvilUpgrade;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.src.*;

public class NMItems {
    public static ItemWaterVessel dirtyWoodCup, clayCup, ironBottle, diamondBottle, coresteelBottle, steelBottle, phaseSteelBottle;
    public static ItemWaterVessel waterleafTea;
    public static Item rawClayCup, brewPowder, hydrochloricAcid, bottledAmmonia;
    public static final Item impureCobaltSlurry = material(3601, "ifhyImpureCobaltSlurry");
    public static final Item failedCobaltPrecipitation = material(3602, "ifhyFailedCobaltPrecipitation");
    public static final Item cobaltPrecipitate = material(3603, "ifhyCobaltPrecipitate");
    public static final Item cobaltIngot = material(3604, "ifhyCobaltIngot");
    public static final Item cobaltPlate = material(3605, "ifhyCobaltPlate");
    public static final Item platinumCatalyst = material(3590, "ifhyPlatinumCatalyst");
    public static final Item platinumFlux = material(3589, "ifhyPlatinumFlux");
    public static final Item carbonElectrode = material(3588, "ifhyCarbonElectrode");
    public static final Item insulatedSeal = material(3587, "ifhyInsulatedSeal");
    public static final Item sealingResin = material(3586, "ifhySealingResin");
    public static final Item armorStand = new ItemKitStand(2545 - 256);
    public static final Item paleSap = material(3671, "ifhyPaleSap");
    public static final Item amberResin = material(3672, "ifhyAmberResin");
    public static final Item frostGum = material(3673, "ifhyFrostGum");
    public static final Item waterproofingWax = material(3674, "ifhyWaterproofingWax");
    public static final Item thermalBalm = material(3675, "ifhyThermalBalm");
    public static final Item pitchBriquette = material(3667, "ifhyPitchBriquette").setfurnaceburntime(2400);
    public static final Item filterCartridge = material(3585, "ifhyFilterCartridge");
    public static final Item platinumMesh = material(3584, "ifhyPlatinumMesh");
    public static final Item carbonPlate = material(3583, "ifhyCarbonPlate");
    public static final Item porousCeramic = material(3582, "ifhyPorousCeramic");
    public static final Item etchedPlatinum = material(3581, "ifhyEtchedPlatinum");
    public static final Item graphite = material(3580, "ifhyGraphite");
    public static final Item botanicalSieve = new WorkshopFilter(3698, "ifhyBotanicalSieve", WorkshopFilter.Kind.BOTANY);
    public static final Item oreMesh = new WorkshopFilter(3697, "ifhyOreMesh", WorkshopFilter.Kind.ORE);
    public static final Item slagGrate = new WorkshopFilter(3696, "ifhySlagGrate", WorkshopFilter.Kind.SLAG);
    public static final Item tempersteelFlux = netherMaterial(3690, "ifhyTempersteelFlux");
    public static final Item graphiteFiber = material(3625, "ifhyGraphiteFiber");
    public static final Item rawPlatinum = material(3900, "ifhyRawPlatinum");
    public static final Item rawVulcanite = material(3654, "ifhyRawVulcanite");
    public static final Item rawBorealite = material(3655, "ifhyRawBorealite");
    public static final Item tempersteelIngot = material(3656, "ifhyTempersteelIngot");
    public static final Item vulcaniteIngot = material(3684, "ifhyVulcaniteIngot");
    public static final Item borealiteIngot = material(3685, "ifhyBorealiteIngot");
    public static final Item platinumIngot = material(3901, "ifhyPlatinumIngot");

    private static ItemWaterVessel waterVessel(int id, String name, int capacity, boolean fireproof, boolean infusable) {
        ItemWaterVessel clean = new ItemWaterVessel(id, name, capacity, fireproof, infusable, false, 25);
        clean.setPair(new ItemWaterVessel(id + 1, name + "Dirty", capacity, fireproof, infusable, true, 15));
        return clean;
    }

    static {
        dirtyWoodCup = new ItemWaterVessel(3535, "ifhyWoodCupDirty", 1, false, false, true, 15)
                .placeAsBlock(NMFields.BLOCK_DIRTY_WOOD_CUP);
        clayCup = waterVessel(3536, "ifhyClayCup", 4, false, false)
                .placeAsBlock(NMFields.BLOCK_CLAY_CUP);
        clayCup.dirtyVariant().placeAsBlock(NMFields.BLOCK_DIRTY_CLAY_CUP);
        ironBottle = waterVessel(3538, "ifhyIronBottle", 8, false, false);
        diamondBottle = waterVessel(3540, "ifhyDiamondBottle", 24, true, false);
        coresteelBottle = waterVessel(3542, "ifhyCoresteelBottle", 32, true, false);
        steelBottle = waterVessel(3544, "ifhySteelBottle", 48, true, true);
        phaseSteelBottle = waterVessel(3546, "ifhyPhaseSteelBottle", 64, true, true);
        rawClayCup = new ItemWoodCup(3548, NMFields.BLOCK_RAW_CLAY_CUP)
                .setUnlocalizedName("ifhyRawClayCup").setTextureName("nightmare:ifhyRawClayCup")
                .setCreativeTab(CreativeTabs.tabMaterials);
        brewPowder = material(3549, "ifhyBrewPowder");
        waterleafTea = new ItemWaterVessel(3550, "ifhyWaterleafTea", 1, false, false, false, 30)
                .placeAsBlock(NMFields.BLOCK_WATERLEAF_TEA);
        hydrochloricAcid = material(3575, "ifhyHydrochloricAcid");
        bottledAmmonia = material(3576, "ifhyBottledAmmonia");
        for (com.itlesports.nightmaremode.agriculture.JourneyFlower flower
                : com.itlesports.nightmaremode.agriculture.JourneyFlower.values()) {
            int id = flower.flowerItemConstructorId();
            flower.flower = new ItemJourneyFlower(id, flower, false);
            flower.seeds = new ItemJourneyFlower(id + 1, flower, true);
        }
    }
    public static Item tungstenShears;
    public static Item tungstenFishingRod;
    public static Item tungstenFishingRodBaited;
    public static Item netherResonanceGem;
    public static Item emeraldApple;
    public static Item limitedRecallPotion;
    public static final Item[] journeyJournals = {
            new ItemJourneyJournal(3457, 0),
            new ItemJourneyJournal(3458, 1),
            new ItemJourneyJournal(3459, 2),
            new ItemJourneyJournal(3460, 3),
            new ItemJourneyJournal(3461, 4)
    };
    public static ItemAlloyHorseArmor nickelHorseArmor;
    public static ItemAlloyHorseArmor carbonIronHorseArmor;
    public static ItemAlloyHorseArmor reinforcedIronHorseArmor;
    public static ItemAlloyHorseArmor tungstenHorseArmor;
    public static ItemAlloyHorseArmor quartzglassHorseArmor;
    public static ItemAlloyHorseArmor verdantHorseArmor;
    public static ItemAlloyHorseArmor blackglassHorseArmor;
    public static ItemAlloyHorseArmor coresteelHorseArmor;
    public static ItemAlloyHorseArmor deadzoneAlloyHorseArmor;
    public static ItemAlloyHorseArmor signalAlloyHorseArmor;
    public static ItemAlloyHorseArmor azureCeramicHorseArmor;
    public static ItemAlloyHorseArmor prismaticHorseArmor;
    public static ItemAlloyHorseArmor phaseSteelHorseArmor;
    public static ItemAlloyHorseArmor sealedQuicksilverHorseArmor;
    public static ItemAlloyHorseArmor endstoneHorseArmor;
    public static final int BLOOD_MOON_DURABILITY = 3400;


    public static ItemRPG rpg;
    public static ItemAR rifle;
    public static ItemBandage bandage;
    public static ItemIronKnittingNeedles ironKnittingNeedles;
    public static ItemStructureLocator witchLocator;

    public static ItemBloodOrb bloodOrb;
    public static ItemBloodPickaxe bloodPickaxe;
    public static ItemBloodAxe bloodAxe;
    public static ItemBloodShovel bloodShovel;
    public static ItemBloodHoe bloodHoe;
    public static ItemBloodSword bloodSword;

    public static ItemBloodArmor bloodHelmet;
    public static ItemBloodArmor bloodChestplate;
    public static ItemBloodArmor bloodLeggings;
    public static ItemBloodArmor bloodBoots;
    public static Item bloodIngot;

    public static Item darksunFragment;
    public static Item magicFeather;
    public static ItemBucketMilk bloodMilk;
    public static FoodItem creeperChop;
    public static Item voidSack;
    public static RottenFleshItem charredFlesh;
    public static Item spiderFangs;
    public static Item fireRod;
    public static Item waterRod;
    public static Item sulfur;
    public static Item creeperTear;
    public static Item silverLump;
    public static Item witheredBone;
    public static Item voidMembrane;
    public static RottenFleshItem decayedFlesh;
    public static Item ghastTentacle;
    public static Item elementalRod;
    public static Item shadowRod;
    public static Item speedCoil;
    public static NetherStarItem starOfTheBloodGod;
    public static FoodItem calamari;
    public static FoodItem calamariRoast;
    public static FoodItem friedCalamari;
    public static Item steelBunch;

    public static ItemEclipseBow eclipseBow;
    public static ItemMagicArrow magicArrow;
    public static ItemUpgradeableFishingRod nickelFishingPole;
    public static ItemUpgradeableFishingRod nickelFishingPoleBaited;
    public static ItemUpgradeableFishingRod ironFishingPole;
    public static ItemUpgradeableFishingRod ironFishingPoleBaited;
    public static ItemUpgradeableFishingRod diamondFishingPole;
    public static ItemUpgradeableFishingRod diamondFishingPoleBaited;
    public static ItemUpgradeableFishingRod steelFishingPole;
    public static ItemUpgradeableFishingRod steelFishingPoleBaited;
    public static Item fishingBellUpgrade;
    public static Item fishingLureUpgrade;
    public static Item fishingAutoReelUpgrade;
    public static Item rareFishLureUpgrade;
    public static Item fishingEssence;

    public static FoodItem dungApple;
    public static FoodItem creeperBallSoup;

    public static Item ACHIEVEMENT_SPECIAL_SNOWBALL;
    public static Item ACHIEVEMENT_SPECIAL_HARDMODE;
    public static Item ACHIEVEMENT_SPECIAL_BLOODMOON;
    public static Item ACHIEVEMENT_SPECIAL_BLOODMOON_WITHER;
    public static Item ACHIEVEMENT_SPECIAL_ECLIPSE;
    public static Item ACHIEVEMENT_SPECIAL_MERCHANT;
    public static Item ACHIEVEMENT_SPECIAL_CHICKEN;
    public static Item ACHIEVEMENT_SPECIAL_DIAMOND;
    public static Item ACHIEVEMENT_SPECIAL_SKULL;
    public static Item ACHIEVEMENT_SPECIAL_ARROW_TRIPLE;
    public static Item ACHIEVEMENT_SPECIAL_ARROW_RED;
    public static Item ACHIEVEMENT_SPECIAL_TRIPLE_TEAR;
    public static Item ACHIEVEMENT_SPECIAL_BLOOD_ZOMBIE;

    public static ItemStructureLocator templeLocator;
    public static Item refinedDiamondIngot;
    public static Item lightningBolt;
    public static Item villagerOrb;
    public static Item refinedElement;
    public static Item witherSoul;

    public static Item obsidianShard;
    public static Item honeyBall;

    public static Item lifeFruit;
    public static Item honeyMelon;
    public static Item awakenedStar;
    public static Item hellGem;



    // IFHY

    public static final Item seaweed;
    public static final Item twig;
    public static final Item sharpTwig;
    public static final Item sharpBarkTwig;
    public static final Item woodClump;
    public static final Item leaf;
    public static final Item twigSharpening;
    public static final Item sharpTwigBarkWrapping;
    public static final Item flintChip;
    public static final ItemKnowledgeBook knowledgeBook;

    public static Item woodHammer;
    public static Item stoneHammer;
    public static Item ironHammer;
    public static Item diamondHammer;
    public static Item goldHammer;
    public static Item steelHammer;

    public static Item ironBloom;
    public static Item scrapedBark;
    public static Item woodCup;
    public static Item cupOfSap;
    public static Item thickenedSap;
    public static Item ovenPart;
    public static Item drill;

    public static Item nickelRawRock;
    public static Item nickelCrushedRock;
    public static Item nickelWashedConcentrate;
    public static Item nickelRoastedConcentrate;
    public static Item nickelIngot;
    public static Item nickelPlate;
    public static Item nickelBinding;
    public static Item nickelMachinePart;
    public static Item nickelHeatComponent;

    public static Item lithiumRaw;
    public static Item lithiumHammered;
    public static Item lithiumWashed;
    public static Item lithiumRefined;
    public static Item lithiumSalt;
    public static Item lithiumStabilizer;
    public static Item lithiumHeatCompound;

    public static Item crystalUncleanedShard;
    public static Item crystalCleanShard;
    public static Item crystalPolishedShard;
    public static Item crystalLens;
    public static Item crystalPrecisionGear;

    public static Item diamondBearingRock;
    public static Item crackedDiamondBearingRock;
    public static Item washedDiamondGrit;
    public static Item stabilizedDiamondSlurry;
    public static Item seededDiamondMatrix;
    public static Item nickelBoundDiamondMatrix;
    public static Item diamondBearingMaterial;
    public static Item failedDiamondRefinement;
    public static Item refinementWaste;
    public static ItemOxygenGear oxygenMask;
    public static ItemOxygenGear oxygenTank;
    public static Item airFlask;
    public static Item emptyAirFlask;
    public static Item handBellows;
    public static Item crystalTorch;
    public static Item plantFiber;
    public static Item driedPlantFiber;
    public static Item crudeBedroll;
    public static Item skillBook;
    public static Item grassSeeds;
    public static FoodItem mash;
    public static FoodItem dandelionMush;
    public static FoodItem mushroomSkewer;
    public static FoodItem mushroomOysters;
    public static FoodItem charredBrownMushroom;
    public static FoodItem lavafishMushroomSkewer;
    public static Item flintAxe;
    public static NMProgressiveItem flintAxeCrafting;
    public static Item crudeString;
    public static NMProgressiveItem crudeStringCrafting;
    public static Item primitiveGlue;
    public static Item rawSap;
    public static Item spiderSilk;
    public static NMProgressiveItem stringCrafting;
    public static NMProgressiveItem woodCupCrafting;
    public static NMProgressiveItem unshapedWetClayBrick;
    public static Item reedStem;
    public static NMProgressiveItem reedPeeling;
    public static Item washedPith;
    public static Item wetFusedPlantSheet;
    public static Item plantSheet;
    public static Item washedSugarCane;
    public static Item pileOfSticks;
    public static Item boneShard;
    public static ItemKnife stoneKnife;
    public static ItemKnife ironKnife;
    public static ItemKnife diamondKnife;
    public static ItemKnife goldKnife;
    public static ItemKnife tungstenKnife;
    public static Item ash;
    public static Item ashClump;
    public static Item soulChip;
    public static Item soulFlint;
    public static Item pigHide;
    public static Item pighideString;
    public static NMProgressiveItem pighideStringCrafting;
    public static Item quartzDust;
    public static Item tungstenDust;
    public static Item netherrackChunk;
    public static Item netherWorkbenchPart;
    public static Item netherStick;
    public static Item netherrackPickaxe;
    public static Item netherrackSword;
    public static Item tungstenPickaxe;
    public static Item tungstenShovel;
    public static Item tungstenAxe;
    public static Item tungstenHoe;
    public static ItemAlloyArmor linedHelmet;
    public static ItemAlloyArmor linedChestplate;
    public static ItemAlloyArmor linedLeggings;
    public static ItemAlloyArmor linedBoots;
    public static ItemAlloyArmor anglerHelmet;
    public static ItemAlloyArmor anglerChestplate;
    public static ItemAlloyArmor anglerLeggings;
    public static ItemAlloyArmor anglerBoots;
    public static Item ironScythe;
    public static Item diamondScythe;
    public static Item tungstenScythe;
    public static Item stoneLeafRake;
    public static Item ironLeafRake;
    public static Item diamondLeafRake;
    public static Item aquamarine;
    public static Item netherFishingRod;
    public static Item netherFishingRodBaited;
    public static Item lavafish;
    public static Item netherrackHammer;
    public static Item tungstenHammer;
    public static Item cobaltHammer, platinumHammer, coresteelHammer, deadzoneHammer, phaseSteelHammer, tempersteelHammer;
    public static Item tungstenChunk;
    public static Item crushedTungsten;
    public static Item tungstenConcentrate;
    public static Item brittleTungstenCake;
    public static Item tungstenPowder;
    public static Item pureTungstenChunk;
    public static Item tungstenNugget;
    public static Item tungstenIngot;
    public static Item tungstenBucket;
    public static Item tungstenLavaBucket;
    public static Item obsidianPowder;
    public static Item obsidianPaste;
    public static Item obsidianBrick;
    public static Item rettedHemp;
    public static Item washedHemp;
    public static Item driedHemp;
    public static Item washedScouredLeather;
    public static Item workedScouredLeather;
    public static ItemChunkFertilizer moistureFertilizer;
    public static ItemChunkFertilizer potassiumFertilizer;
    public static ItemChunkFertilizer acidityFertilizer;
    public static ItemChunkFertilizer porosityFertilizer;
    public static ItemChunkFertilizer upgradedNitrogenFertilizer;
    public static ItemChunkFertilizer upgradedMoistureFertilizer;
    public static ItemChunkFertilizer upgradedPotassiumFertilizer;
    public static ItemChunkFertilizer upgradedAcidityFertilizer;
    public static ItemChunkFertilizer upgradedPorosityFertilizer;
    public static Item highSpeedMinecart;
    public static Item highSpeedChestMinecart;
    public static Item highSpeedFurnaceMinecart;

    public static FoodItem mackerel;
    public static FoodItem cod;
    public static FoodItem tuna;
    public static FoodItem swordfish;
    public static FoodItem bass;
    public static FoodItem trout;
    public static FoodItem carp;
    public static FoodItem goldenCarp;
    public static FoodItem mudfish;
    public static FoodItem catfish;
    public static FoodItem swampEel;
    public static FoodItem alligatorGar;
    public static FoodItem piranha;
    public static FoodItem neonTetra;
    public static FoodItem jungleCatfish;
    public static FoodItem arapaima;
    public static FoodItem salmon;
    public static FoodItem perch;
    public static FoodItem icefish;
    public static FoodItem frostfish;
    public static FoodItem desertMinnow;
    public static FoodItem sandfish;
    public static FoodItem tilapia;
    public static FoodItem duneKoi;
    public static NMProgressiveItem fishFlesh;
    public static FoodItem debonedRawFish;
    public static FoodItem jellyfish, babySquid, blobfish, anglerfish, oarfish, electricEel;
    public static FoodItem pufferfish, sunfish, stonefish, lionfish, giantSquidMantle;
    public static Item pearl, twinHookUpgrade, depthWinchUpgrade, wideHookUpgrade;
    public static Item fishingSkimmerUpgrade;
    private static Item[] rawFish;


    public static Item redstoneCrystal;
    public static Item refinedRedstone;
    public static Item azureSalt;
    public static Item azureSlag;
    public static Item brittleAzureCake;
    public static Item rawAzureStone;
    public static Item crushedAzureStone;
    public static Item washedAzureSediment;
    public static Item lapisPrecipitate;
    public static Item hydraulicLens;
    public static Item fluidGauge;
    public static Item searingSilverScale;
    public static Item denseNetherrackCore;
    public static Item deadzoneShard;
//    public static Item netherTradePlaceholder;
    public static Item invocationFragment;
    public static Item invocationSeal;
    public static Item endAccordFragment;
    public static Item endAccord;
    public static Item lateGameMaterial;
    public static Item aetherChunk;
    public static Item aetherNugget;
    public static Item aetherIngot;
    public static Item phaseCell;
    public static Item debugVillagerLevel;
    public static Item debugVillagerProgress;
    public static Item debugVillagerReroll;
    public static Item librarianEnderTreatise;
    public static Item automationEssence;
    public static Item husbandryEssence;
    public static Item infernalEssence;
    public static Item artisanEssence;
    public static Item stoneStick;
    public static Item ironStick;
    public static Item diamondStick;
    public static Item glueSlurry;
    public static Item pressedGlueCake;
    public static Item roughStoneBrick;
    public static Item hammeredStoneBrick;
    public static Item mortaredStoneBrick;
    public static Item ironBrick;
    public static Item diamondBrick;
    public static Item crystalPowder;
    public static Item glassBatch;
    public static Item dyeBlend;
    public static Item potassiumCrystal;
    public static Item nitrogenCrystal;
    public static Item acidCrystal;
    public static Item porosityAggregate;
    public static Item soilSample;
    public static Item brokenHoeFragment;
    public static Item farmersFavoriteHoe;
    public static Item unbakedChocolateCake;
    public static Item chocolateCake;
    public static Item burnedChocolateCake;
    public static Item brokenPickaxeFragment;
    public static Item blacksmithFavoritePickaxe;
    public static Item mechanicalWrench;

    // Post-dragon End / Eclipse progression
    public static Item rawMercuryCrystal;
    public static Item mercuryPowder;
    public static Item washedMercuryConcentrate;
    public static Item mercuryAmalgam;
    public static Item enderCrystal;
    public static Item enderDust;
    public static Item enderShell;
    public static Item enderShellPowder;
    public static Item paleRoot;
    public static Item paleRootSeeds;
    public static Item cinderStalkSeeds, cinderGrain, soulBulbSeeds, soulPetals;
    public static Item paleRootPulp;
    public static Item paleRootResin;
    public static Item firedCrucibleLiner;
    public static Item phaseSteelCharge;
    public static Item phaseSteelIngot;
    public static Item phaseSteelPlate;
    public static Item enderMechanism;
    public static ItemEnderSword enderSword;
    public static ItemEnderPickaxe enderPickaxe;
    public static ItemEnderAxe enderAxe;
    public static ItemEnderShovel enderShovel;
    public static ItemEnderHoe enderHoe;
    public static Item snowPile;
    public static ItemEnderArmor enderHelmet;
    public static ItemEnderArmor enderChestplate;
    public static ItemEnderArmor enderLeggings;
    public static ItemEnderArmor enderBoots;

    // IFHY alloy armor expansion
    public static Item carbonRichIronMix;
    public static Item carburizedIronBloom;
    public static Item carbonIronNugget;
    public static Item carbonIronIngot;
    public static Item carbonIronPlate;
    public static Item lithiumTreatedIronBlank;
    public static Item reinforcedIronIngot;
    public static Item reinforcedIronPlate;
    public static Item wetGasket;
    public static Item waxedGasket;
    public static Item refractoryPaste;
    public static Item wetRefractoryCloth;
    public static Item refractoryCloth;
    public static Item pressureRegulator;
    public static Item thermalLaminate;
    public static ItemCarbonIronArmor carbonIronHelmet;
    public static ItemCarbonIronArmor carbonIronChestplate;
    public static ItemCarbonIronArmor carbonIronLeggings;
    public static ItemCarbonIronArmor carbonIronBoots;
    public static ItemAlloyArmor reinforcedIronHelmet;
    public static ItemAlloyArmor reinforcedIronChestplate;
    public static ItemAlloyArmor reinforcedIronLeggings;
    public static ItemAlloyArmor reinforcedIronBoots;
    public static ItemAlloyArmor nickelWorkLeggings;
    public static ItemAlloyArmor nickelWorkBoots;
    public static ItemHeatResistantArmor heatResistantHelmet;
    public static ItemHeatResistantArmor heatResistantChestplate;
    public static ItemHeatResistantArmor heatResistantLeggings;
    public static ItemHeatResistantArmor heatResistantBoots;
    public static ItemDivingGear divingMask;
    public static ItemDivingGear divingTank;
    public static Item tungstenPlate;
    public static Item thermalChestLining;
    public static Item tankReinforcementCradle;
    public static Item moltenQuartzCompound;
    public static Item quartzglassIngot;
    public static Item quartzglassPlate;
    public static Item crackedEmerald;
    public static Item emeraldGrit;
    public static Item washedEmeraldPowder;
    public static Item verdantIngot;
    public static Item verdantPlate;
    public static Item blackglassCharge;
    public static Item blackglassIngot;
    public static Item blackglassPlate;
    public static Item saturatedCoresteelCharge;
    public static Item cooledCoresteelCharge;
    public static Item coresteelIngot;
    public static Item coresteelPlate;
    public static Item unstableDeadzoneCharge;
    public static Item deadzoneAlloyIngot;
    public static Item deadzoneAlloyPlate;
    public static Item solarCloth;
    public static ItemNetherAlloyArmor tungstenHelmet;
    public static ItemNetherAlloyArmor tungstenChestplate;
    public static ItemNetherAlloyArmor tungstenLeggings;
    public static ItemNetherAlloyArmor tungstenBoots;
    public static ItemCoresteelArmor coresteelHelmet;
    public static ItemCoresteelArmor coresteelChestplate;
    public static ItemCoresteelArmor coresteelLeggings;
    public static ItemCoresteelArmor coresteelBoots;
    public static ItemNetherAlloyArmor deadzoneHelmet;
    public static ItemNetherAlloyArmor deadzoneChestplate;
    public static ItemNetherAlloyArmor deadzoneLeggings;
    public static ItemNetherAlloyArmor deadzoneBoots;
    public static ItemHeatResistantArmor sunHelmet;
    public static ItemHeatResistantArmor sunChestplate;
    public static ItemHeatResistantArmor sunLeggings;
    public static ItemHeatResistantArmor sunBoots;
    public static ItemSunDivingGear sunVisor;
    public static ItemSunDivingGear sunReservoir;
    public static Item signalConductiveCharge;
    public static Item signalAnvilUpgrade;
    public static Item bloodAnvilUpgrade;
    public static Item deadzoneAnvilUpgrade;
    public static Item phaseAnvilUpgrade;
    public static Item signalAlloyIngot;
    public static Item signalAlloyPlate;
    public static Item azureSlip;
    public static Item azureCeramicIngot;
    public static Item azureCeramicPlate;
    public static Item crystalLatticeCharge;
    public static Item setCrystalLattice;
    public static Item prismaticIngot;
    public static Item prismaticPlate;
    public static Item sealedQuicksilverIngot;
    public static Item sealedQuicksilverPlate;
    public static Item endstonePowder;
    public static Item endstoneClay;
    public static Item endstoneIngot;
    public static Item endstonePlate;
    public static Item darkIngot;
    public static ItemChargedArmor signalHelmet;
    public static ItemChargedArmor signalChestplate;
    public static ItemChargedArmor signalLeggings;
    public static ItemChargedArmor signalBoots;
    public static ItemAlloyArmor azureHelmet;
    public static ItemAlloyArmor azureChestplate;
    public static ItemAlloyArmor azureLeggings;
    public static ItemAlloyArmor azureBoots;
    public static ItemAlloyArmor prismaticHelmet;
    public static ItemAlloyArmor prismaticChestplate;
    public static ItemAlloyArmor prismaticLeggings;
    public static ItemAlloyArmor prismaticBoots;
    public static ItemAlloyArmor refinedPrismaHelmet;
    public static ItemAlloyArmor refinedPrismaChestplate;
    public static ItemAlloyArmor refinedPrismaLeggings;
    public static ItemAlloyArmor refinedPrismaBoots;
    public static ItemAlloyArmor verdantHelmet;
    public static ItemAlloyArmor verdantChestplate;
    public static ItemAlloyArmor verdantLeggings;
    public static ItemAlloyArmor verdantBoots;
    public static ItemGlassArmor glassHelmet;
    public static ItemGlassArmor glassChestplate;
    public static ItemGlassArmor glassLeggings;
    public static ItemGlassArmor glassBoots;
    public static ItemNetherAlloyArmor blackglassHelmet;
    public static ItemNetherAlloyArmor blackglassChestplate;
    public static ItemNetherAlloyArmor blackglassLeggings;
    public static ItemNetherAlloyArmor blackglassBoots;
    public static ItemNetherAlloyArmor quartzglassHelmet;
    public static ItemNetherAlloyArmor quartzglassChestplate;
    public static ItemNetherAlloyArmor quartzglassLeggings;
    public static ItemNetherAlloyArmor quartzglassBoots;
    public static ItemNetherAlloyArmor darkHelmet;
    public static ItemNetherAlloyArmor darkChestplate;
    public static ItemNetherAlloyArmor darkLeggings;
    public static ItemNetherAlloyArmor darkBoots;
    public static ItemAlloyArmor quicksilverHelmet;
    public static ItemAlloyArmor quicksilverChestplate;
    public static ItemAlloyArmor quicksilverLeggings;
    public static ItemAlloyArmor quicksilverBoots;
    public static ItemAlloyArmor endstoneHelmet;
    public static ItemAlloyArmor endstoneChest;
    public static ItemAlloyArmor endstoneLeggings;
    public static ItemAlloyArmor endstoneBoots;

    // alloy tool expansion
    public static Item tungstenSword;
    public static Item verdantPickaxe;
    public static Item verdantSword;
    public static Item blackglassSword;
    public static Item blackglassScythe;
    public static ItemKnife blackglassKnife;
    public static Item coresteelSword;
    public static Item coresteelPickaxe;
    public static Item coresteelAxe;
    public static Item coresteelShovel;
    public static Item deadzoneSword;
    public static Item deadzoneScythe;
    public static Item quicksilverPickaxe;
    public static Item quicksilverShovel;
    public static Item quicksilverAxe;
    public static Item endstoneSword;
    public static ItemKnife endstoneKnife;


    static {
        doNightmareModeItems();
        ((api.item.items.ToolItem) Item.shovelWood).setDamageVsEntity(0);
        ((api.item.items.ToolItem) Item.pickaxeWood).setDamageVsEntity(0);
        ((api.item.items.ToolItem) Item.axeWood).setDamageVsEntity(0);
        ((api.item.items.ToolItem) Item.hoeWood).setDamageVsEntity(0);
        // info: due to the order of initialization, NMBlocks fields are null at this time, so NMPlaceAsBlockItem or other initializers that require NMBlocks must be passed a copy of the block ID int registered in NMFields
        // instead of getting the block id from the NMBlocks field. attempting to do so crashes the game with a nullptr

        // ovens multiply furnace fuel time by four, giving seaweed two seconds of oven fuel.
        // relocated from 2600..2650 to 4800..4850 to avoid clashing with Accessories addon item IDs.
        seaweed = new NMItem(4800).setTextureName("nightmare:ifhySeaweed").setUnlocalizedName("ifhySeaweed")
                .setCreativeTab(CreativeTabs.tabMaterials).setBuoyant().setfurnaceburntime(10).setIncineratedInCrucible();
        twig = new NMItem(4801).setTextureName("nightmare:ifhyTwig").setUnlocalizedName("ifhyTwig").setCreativeTab(CreativeTabs.tabMaterials);
        sharpTwig = new NMToolItem(4802, EnumToolMaterial.WOOD, new Block[]{Block.wood}, 1, 0.5f).setTextureName("nightmare:ifhyTwigSharp").setUnlocalizedName("ifhyTwigSharp");
        sharpBarkTwig = new NMToolItem(4803, EnumToolMaterial.WOOD, new Block[]{Block.wood}, 3, 0.75f).setTextureName("nightmare:ifhyTwigSharpBark").setUnlocalizedName("ifhyTwigSharpBark");
        woodClump = new NMProgressiveItem(4804, Item.stick.itemID).setTargetDurability(120).setTextureName("nightmare:ifhyWoodClump").setUnlocalizedName("ifhyWoodClump").setCreativeTab(CreativeTabs.tabMaterials);
        leaf = new NMItem(4805).setTextureName("nightmare:ifhyLeaf").setUnlocalizedName("ifhyLeaf").setCreativeTab(CreativeTabs.tabMaterials);
        twig.setfurnaceburntime(8);
        sharpTwig.setfurnaceburntime(8);
        sharpBarkTwig.setfurnaceburntime(10);
        woodClump.setfurnaceburntime(40);
        leaf.setfurnaceburntime(4);
        Item.itemsList[Block.leaves.blockID].setfurnaceburntime(4);
        twigSharpening = new NMProgressiveItem(4806, NMItems.sharpTwig.itemID).setTargetDurability(200).setTextureName("nightmare:ifhyTwigSharpen").setUnlocalizedName("ifhyTwigSharpen").setCreativeTab(CreativeTabs.tabMaterials);
        sharpTwigBarkWrapping = new NMProgressiveItem(4807, NMItems.sharpBarkTwig.itemID).setTargetDurability(50).setTextureName("nightmare:ifhyTwigWrap").setUnlocalizedName("ifhyTwigWrap").setCreativeTab(CreativeTabs.tabMaterials);
        knowledgeBook = new ItemKnowledgeBook(4873);

        // NMPostItems takes 4808 4809
        diamondHammer = new ItemHammer(4810, EnumToolMaterial.EMERALD).setUnlocalizedName("ifhyDiamondHammer").setTextureName("nightmare:ifhyDiamondHammer").setCreativeTab(CreativeTabs.tabTools);
        goldHammer = new ItemHammer(4811, EnumToolMaterial.GOLD).setUnlocalizedName("ifhyGoldHammer").setTextureName("nightmare:ifhyGoldHammer").setCreativeTab(CreativeTabs.tabTools);
        ironHammer = new ItemHammer(4812, EnumToolMaterial.IRON).setUnlocalizedName("ifhyIronHammer").setTextureName("nightmare:ifhyIronHammer").setCreativeTab(CreativeTabs.tabTools);
        steelHammer = new ItemHammer(4813, EnumToolMaterial.SOULFORGED_STEEL).setUnlocalizedName("ifhySteelHammer").setTextureName("nightmare:ifhySteelHammer").setCreativeTab(CreativeTabs.tabTools);
        woodHammer = new ItemHammer(4814, EnumToolMaterial.WOOD).setUnlocalizedName("ifhyWoodHammer").setTextureName("nightmare:ifhyWoodHammer").setCreativeTab(CreativeTabs.tabTools);
        ((ItemAccessor) woodHammer).invSetMaxDamage(50);
        stoneHammer = new ItemHammer(4815, EnumToolMaterial.STONE).setUnlocalizedName("ifhyStoneHammer").setTextureName("nightmare:ifhyStoneHammer").setCreativeTab(CreativeTabs.tabTools);
        ((ItemAccessor) stoneHammer).invSetMaxDamage(150);
        ((ItemAccessor) Item.pickaxeStone).invSetMaxDamage(100);
        ((ItemAccessor) ironHammer).invSetMaxDamage(1536);

        ironBloom = new NMPlaceAsBlockItem(4816, NMFields.BLOCK_IRON_BLOOM).setUnlocalizedName("ifhyIronBloom").setTextureName("nightmare:ifhyIronBloom").setCreativeTab(CreativeTabs.tabMaterials);
        scrapedBark = new NMItem(4817).setUnlocalizedName("ifhyScrapedBark").setTextureName("nightmare:ifhyScrapedBark").setCreativeTab(CreativeTabs.tabMaterials);
        woodCup = new ItemDrinkingCup(4818, NMFields.BLOCK_WOOD_CUP).setMaxStackSize(4).setUnlocalizedName("ifhyWoodCup").setTextureName("nightmare:ifhyWoodCup").setCreativeTab(CreativeTabs.tabMaterials);
        cupOfSap = new ItemWoodCup(4819, NMFields.BLOCK_CUP_OF_SAP).setMaxStackSize(4).setUnlocalizedName("ifhyCupOfSap").setTextureName("nightmare:ifhyCupOfSap").setCreativeTab(CreativeTabs.tabMaterials);
        thickenedSap = new ItemWoodCup(4820, NMFields.BLOCK_THICKENED_SAP).setMaxStackSize(4).setUnlocalizedName("ifhyThickenedSap").setTextureName("nightmare:ifhyThickenedSap").setCreativeTab(CreativeTabs.tabMaterials);
        scrapedBark.setfurnaceburntime(25);
        woodCup.setfurnaceburntime(40);
        thickenedSap.setfurnaceburntime(15);
        ovenPart = new NMItem(4821).setMaxStackSize(4).setUnlocalizedName("ifhyOvenPart").setTextureName("nightmare:ifhyOvenPart").setCreativeTab(CreativeTabs.tabMaterials);
        drill = new ItemDrill(4822).setUnlocalizedName("ifhyDrill").setTextureName("nightmare:ifhyDrill").setCreativeTab(CreativeTabs.tabTools);

        nickelRawRock = new NMItem(4823).setUnlocalizedName("ifhyRawNickelRock").setTextureName("nightmare:ifhyRawNickelRock").setCreativeTab(CreativeTabs.tabMaterials);
        nickelCrushedRock = new NMItem(4824).setUnlocalizedName("ifhyCrushedNickelRock").setTextureName("nightmare:ifhyCrushedNickelRock").setCreativeTab(CreativeTabs.tabMaterials);
        nickelWashedConcentrate = new NMItem(4825).setUnlocalizedName("ifhyWashedNickelConcentrate").setTextureName("nightmare:ifhyWashedNickelConcentrate").setCreativeTab(CreativeTabs.tabMaterials);
        nickelRoastedConcentrate = new NMItem(4826).setUnlocalizedName("ifhyRoastedNickelConcentrate").setTextureName("nightmare:ifhyRoastedNickelConcentrate").setCreativeTab(CreativeTabs.tabMaterials);
        nickelIngot = new NMItem(4827).setUnlocalizedName("ifhyNickelIngot").setTextureName("nightmare:ifhyNickelIngot").setCreativeTab(CreativeTabs.tabMaterials);
        nickelPlate = new NMItem(4828).setUnlocalizedName("ifhyNickelPlate").setTextureName("nightmare:ifhyNickelPlate").setCreativeTab(CreativeTabs.tabMaterials);
        nickelBinding = new NMItem(4829).setUnlocalizedName("ifhyNickelBinding").setTextureName("nightmare:ifhyNickelBinding").setCreativeTab(CreativeTabs.tabMaterials);
        nickelMachinePart = new NMItem(4830).setUnlocalizedName("ifhyNickelMachinePart").setTextureName("nightmare:ifhyNickelMachinePart").setCreativeTab(CreativeTabs.tabMaterials);
        nickelHeatComponent = new NMItem(4831).setUnlocalizedName("ifhyNickelHeatComponent").setTextureName("nightmare:ifhyNickelHeatComponent").setCreativeTab(CreativeTabs.tabMaterials);

        lithiumRaw = new NMItem(4832).setUnlocalizedName("ifhyRawLithium").setTextureName("nightmare:ifhyRawLithium").setCreativeTab(CreativeTabs.tabMaterials);
        lithiumHammered = new NMItem(4833).setUnlocalizedName("ifhyHammeredLithium").setTextureName("nightmare:ifhyHammeredLithium").setCreativeTab(CreativeTabs.tabMaterials);
        lithiumWashed = new NMItem(4834).setUnlocalizedName("ifhyWashedLithium").setTextureName("nightmare:ifhyWashedLithium").setCreativeTab(CreativeTabs.tabMaterials);
        lithiumRefined = new NMItem(4835).setUnlocalizedName("ifhyRefinedLithium").setTextureName("nightmare:ifhyRefinedLithium").setCreativeTab(CreativeTabs.tabMaterials);
        lithiumSalt = new NMItem(4836).setUnlocalizedName("ifhyLithiumSalt").setTextureName("nightmare:ifhyLithiumSalt").setCreativeTab(CreativeTabs.tabMaterials);
        lithiumStabilizer = new NMItem(4837).setUnlocalizedName("ifhyLithiumStabilizer").setTextureName("nightmare:ifhyLithiumStabilizer").setCreativeTab(CreativeTabs.tabMaterials);
        lithiumHeatCompound = new NMItem(4838).setUnlocalizedName("ifhyLithiumHeatCompound").setTextureName("nightmare:ifhyLithiumHeatCompound").setCreativeTab(CreativeTabs.tabMaterials);

        crystalUncleanedShard = new NMItem(4839).setUnlocalizedName("ifhyUncleanedCrystalShard").setTextureName("nightmare:ifhyUncleanedCrystalShard").setCreativeTab(CreativeTabs.tabMaterials);
        crystalCleanShard = new NMProgressiveItem(4840, () -> crystalPolishedShard.itemID).setTargetDurability(80).setUnlocalizedName("ifhyCleanCrystalShard").setTextureName("nightmare:ifhyCleanCrystalShard").setCreativeTab(CreativeTabs.tabMaterials);
        crystalPolishedShard = new NMItem(4841).setUnlocalizedName("ifhyPolishedCrystalShard").setTextureName("nightmare:ifhyPolishedCrystalShard").setCreativeTab(CreativeTabs.tabMaterials);
        crystalLens = new NMItem(4842).setUnlocalizedName("ifhyCrystalLens").setTextureName("nightmare:ifhyCrystalLens").setCreativeTab(CreativeTabs.tabMaterials);
        crystalPrecisionGear = new NMItem(4843).setUnlocalizedName("ifhyPrecisionCrystalGear").setTextureName("nightmare:ifhyPrecisionCrystalGear").setCreativeTab(CreativeTabs.tabMaterials);

        diamondBearingRock = new NMItem(4844).setUnlocalizedName("ifhyDiamondBearingRock").setTextureName("nightmare:ifhyDiamondBearingRock").setCreativeTab(CreativeTabs.tabMaterials);
        crackedDiamondBearingRock = new NMItem(4845).setUnlocalizedName("ifhyCrackedDiamondBearingRock").setTextureName("nightmare:ifhyCrackedDiamondBearingRock").setCreativeTab(CreativeTabs.tabMaterials);
        washedDiamondGrit = new NMItem(4846).setUnlocalizedName("ifhyWashedDiamondGrit").setTextureName("nightmare:ifhyWashedDiamondGrit").setCreativeTab(CreativeTabs.tabMaterials);
        stabilizedDiamondSlurry = new NMItem(4847).setUnlocalizedName("ifhyStabilizedDiamondSlurry").setTextureName("nightmare:ifhyStabilizedDiamondSlurry").setCreativeTab(CreativeTabs.tabMaterials);
        seededDiamondMatrix = new NMItem(4848).setUnlocalizedName("ifhySeededDiamondMatrix").setTextureName("nightmare:ifhySeededDiamondMatrix").setCreativeTab(CreativeTabs.tabMaterials);
        nickelBoundDiamondMatrix = new NMItem(4849).setUnlocalizedName("ifhyNickelBoundDiamondMatrix").setTextureName("nightmare:ifhyNickelBoundDiamondMatrix").setCreativeTab(CreativeTabs.tabMaterials);
        diamondBearingMaterial = new NMItem(4850).setUnlocalizedName("ifhyDiamondBearingMaterial").setTextureName("nightmare:ifhyDiamondBearingMaterial").setCreativeTab(CreativeTabs.tabMaterials);
        failedDiamondRefinement = new NMItem(2651).setUnlocalizedName("ifhyFailedDiamondRefinement").setTextureName("nightmare:ifhyFailedDiamondRefinement").setCreativeTab(CreativeTabs.tabMaterials);
        refinementWaste = new NMItem(2652).setUnlocalizedName("ifhyRefinementWaste").setTextureName("nightmare:ifhyRefinementWaste").setCreativeTab(CreativeTabs.tabMaterials);
        oxygenMask = (ItemOxygenGear) new ItemOxygenGear(2653, 0, 3, 240, 0.50F, 0.0D, "ifhyOxygenMask")
                .setUnlocalizedName("ifhyOxygenMask").setTextureName("nightmare:ifhyOxygenMask");
        oxygenTank = (ItemOxygenGear) new ItemOxygenGear(2654, 1, 7, 360, 0.75F).setUnlocalizedName("ifhyOxygenTank").setTextureName("nightmare:ifhyOxygenTank");
        airFlask = new ItemAirFlask(3465);
        emptyAirFlask = new NMItem(3466).setMaxStackSize(1).setCreativeTab(CreativeTabs.tabTools)
                .setUnlocalizedName("ifhyEmptyAirFlask").setTextureName("nightmare:ifhyEmptyAirFlask");
        handBellows = new ItemHandBellows(3467);
        crystalTorch = new ItemCrystalTorch(3468);
        plantFiber = new NMPlaceAsBlockItem(2656, NMFields.BLOCK_DRYING_GRASS).setUnlocalizedName("ifhyPlantFiber").setTextureName("nightmare:ifhyPlantFiber").setCreativeTab(CreativeTabs.tabMaterials);
        driedPlantFiber = new NMPlaceAsBlockItem(2657, NMFields.BLOCK_DRYING_GRASS, BlockDryingGrass.META_DRIED).setUnlocalizedName("ifhyDriedPlantFiber").setTextureName("nightmare:ifhyDriedPlantFiber").setCreativeTab(CreativeTabs.tabMaterials);
        plantFiber.setfurnaceburntime(6);
        driedPlantFiber.setfurnaceburntime(10);
        crudeBedroll = new ItemCrudeBedroll(3462, NMFields.BLOCK_CRUDE_BEDROLL);
        skillBook = new ItemSkillBook(2655).setUnlocalizedName("ifhySkillBook").setTextureName("nightmare:ifhySkillBook");
        grassSeeds = new ItemGrassSeeds(2776).setMaxStackSize(16).setUnlocalizedName("ifhyGrassSeeds").setTextureName("nightmare:ifhyGrassSeeds").setCreativeTab(CreativeTabs.tabFood);
        mash = (FoodItem) new NMFoodItem(2777, 2, 0f, false, "ifhyMash", false)
                .setPotionEffect(Potion.poison.id, 15, 0, 0.05f)
                .setMaxStackSize(16)
                .setTextureName("nightmare:ifhyMash")
                .setCreativeTab(CreativeTabs.tabFood);
        dandelionMush = (FoodItem) new NMFoodItem(3463, 1, 0f, false, "ifhyDandelionMush", false)
                .setPotionEffect(Potion.poison.id, 4, 0, 0.05f)
                .setMaxStackSize(16)
                .setTextureName("nightmare:ifhyDandelionMush")
                .setCreativeTab(CreativeTabs.tabFood);
        mushroomSkewer = (FoodItem) new NMFoodItem(3504, 5, 0.25F, false, "ifhyMushroomSkewer", false)
                .setMaxStackSize(16)
                .setTextureName("nightmare:ifhyMushroomSkewer")
                .setCreativeTab(CreativeTabs.tabFood);
        mushroomOysters = (FoodItem) new NMFoodItem(3505, 6, 0.30F, false, "ifhyMushroomOysters", false)
                .setMaxStackSize(16).setTextureName("nightmare:ifhyMushroomOysters").setCreativeTab(CreativeTabs.tabFood);
        charredBrownMushroom = (FoodItem) new NMFoodItem(3506, 1, 0.25F, false, "ifhyCharredBrownMushroom", false)
                .setMaxStackSize(16).setTextureName("nightmare:ifhyCharredBrownMushroom").setCreativeTab(CreativeTabs.tabFood);
        lavafishMushroomSkewer = (FoodItem) new NMFoodItem(3507, 8, 0.50F, false, "ifhyLavafishMushroomSkewer", false)
                .setMaxStackSize(16).setTextureName("nightmare:ifhyLavafishMushroomSkewer").setCreativeTab(CreativeTabs.tabFood);

        mackerel = createRawFish(2658, "nmMackerel");
        cod = createRawFish(2659, "nmCod");
        tuna = createRawFish(2660, "nmTuna");
        swordfish = (FoodItem) new ItemSwordfish(2661).setStandardFoodPoisoningEffect().setTextureName("nightmare:nmSwordfish").setCreativeTab(CreativeTabs.tabFood);
        bass = createRawFish(2662, "nmBass");
        trout = createRawFish(2663, "nmTrout");
        carp = createRawFish(2664, "nmCarp");
        goldenCarp = createRawFish(2665, "nmGoldenCarp");
        mudfish = createRawFish(2666, "nmMudfish");
        catfish = createRawFish(2667, "nmCatfish");
        swampEel = createRawFish(2668, "nmSwampEel");
        alligatorGar = createRawFish(2669, "nmAlligatorGar");
        piranha = createRawFish(2670, "nmPiranha");
        neonTetra = createRawFish(2671, "nmNeonTetra");
        jungleCatfish = createRawFish(2672, "nmJungleCatfish");
        arapaima = createRawFish(2673, "nmArapaima");
        salmon = createRawFish(2674, "nmSalmon");
        perch = createRawFish(4851, "nmPerch");
        icefish = createRawFish(2676, "nmIcefish");
        frostfish = (FoodItem) createRawFish(2677, "nmFrostfish").setPotionEffect(Potion.moveSlowdown.id, 20, 0, 1.0F);
        desertMinnow = createRawFish(2678, "nmDesertMinnow");
        sandfish = createRawFish(2679, "nmSandfish");
        tilapia = createRawFish(2680, "nmTilapia");
        duneKoi = createRawFish(2681, "nmDuneKoi");
        debonedRawFish = createRawFish(2682, "ifhyDebonedRawFish");
        fishFlesh = (NMProgressiveItem) new NMProgressiveItem(2683, debonedRawFish.itemID).setTargetDurability(100).setSoundID("mob.chicken.hurt").setTextureName("fish_raw").setUnlocalizedName("nmFishFlesh").setCreativeTab(CreativeTabs.tabFood);
        jellyfish = (FoodItem) createRawFish(3518, "nmJellyfish").setPotionEffect(Potion.poison.id, 10, 1, 1.0F);
        babySquid = createRawFish(3519, "nmBabySquid");
        blobfish = createRawFish(3520, "nmBlobfish");
        anglerfish = createRawFish(3521, "nmAnglerfish");
        oarfish = createRawFish(3522, "nmOarfish");
        electricEel = (FoodItem) createRawFish(3523, "nmElectricEel").setPotionEffect(Potion.moveSlowdown.id, 10, 2, 1.0F);
        pufferfish = (FoodItem) createRawFish(3524, "nmPufferfish").setPotionEffect(Potion.poison.id, 30, 2, 1.0F);
        sunfish = createRawFish(3525, "nmSunfish");
        stonefish = (FoodItem) createRawFish(3526, "nmStonefish").setPotionEffect(Potion.poison.id, 20, 1, 1.0F);
        lionfish = (FoodItem) createRawFish(3527, "nmLionfish").setPotionEffect(Potion.poison.id, 20, 0, 1.0F);
        giantSquidMantle = createRawFish(3528, "nmGiantSquidMantle");
        pearl = material(3529, "nmPearl");
        twinHookUpgrade = material(3530, "ifhyTwinHookUpgrade");
        depthWinchUpgrade = material(3531, "ifhyDepthWinchUpgrade");
        wideHookUpgrade = material(3532, "ifhyWideHookUpgrade");
        fishingSkimmerUpgrade = material(3630, "ifhyFishingSkimmerUpgrade");
        rawFish = new Item[]{jellyfish,babySquid,blobfish,anglerfish,oarfish,electricEel,pufferfish,sunfish,stonefish,lionfish,giantSquidMantle, mackerel, cod, tuna, swordfish, bass, trout, carp, goldenCarp, mudfish, catfish, swampEel, alligatorGar, piranha, neonTetra, jungleCatfish, arapaima, salmon, perch, icefish, frostfish, desertMinnow, sandfish, tilapia, duneKoi, debonedRawFish};


        flintAxe = new ItemFlintAxe(2684).setTextureName("nightmare:ifhyFlintAxe").setUnlocalizedName("ifhyFlintAxe").setCreativeTab(CreativeTabs.tabTools);
        flintAxeCrafting = (NMProgressiveItem) new NMProgressiveItem(2685, flintAxe.itemID).setTargetDurability(100).setTextureName("nightmare:ifhyFlintAxeCrafting").setUnlocalizedName("ifhyFlintAxeCrafting").setCreativeTab(CreativeTabs.tabMaterials);
        crudeString = new NMItem(2686).setTextureName("nightmare:ifhyCrudeString").setUnlocalizedName("ifhyCrudeString").setCreativeTab(CreativeTabs.tabMaterials);
        crudeStringCrafting = (NMProgressiveItem) new NMProgressiveItem(2687, crudeString.itemID).setTargetDurability(100).setTextureName("nightmare:ifhyCrudeStringCrafting").setUnlocalizedName("ifhyCrudeStringCrafting").setCreativeTab(CreativeTabs.tabMaterials);
        primitiveGlue = new NMItem(2688).setTextureName("nightmare:ifhyPrimitiveGlue").setUnlocalizedName("ifhyPrimitiveGlue").setCreativeTab(CreativeTabs.tabMaterials);
        rawSap = new NMItem(3464).setTextureName("nightmare:ifhyRawSap").setUnlocalizedName("ifhyRawSap").setCreativeTab(CreativeTabs.tabMaterials);
        spiderSilk = new NMItem(2689).setTextureName("nightmare:ifhySpiderSilk").setUnlocalizedName("ifhySpiderSilk").setCreativeTab(CreativeTabs.tabMaterials);
        stringCrafting = (NMProgressiveItem) new NMProgressiveItem(2690, Item.silk.itemID).setTargetDurability(100).setTextureName("nightmare:ifhyStringCrafting").setUnlocalizedName("ifhyStringCrafting").setCreativeTab(CreativeTabs.tabMaterials);
        woodCupCrafting = (NMProgressiveItem) new NMProgressiveItem(2691, woodCup.itemID).setTargetDurability(100).setTextureName("nightmare:ifhyWoodCup").setUnlocalizedName("ifhyWoodCupCrafting").setCreativeTab(CreativeTabs.tabMaterials);
        unshapedWetClayBrick = (NMProgressiveItem) new NMProgressiveItem(2692, () -> BTWItems.unfiredCrudeBrick.itemID).setTargetDurability(100).setTextureName("nightmare:ifhyUnshapedWetClayBrick").setUnlocalizedName("ifhyUnshapedWetClayBrick").setCreativeTab(CreativeTabs.tabMaterials);
        reedStem = new NMItem(2693).setTextureName("nightmare:ifhyReedStem").setUnlocalizedName("ifhyReedStem").setCreativeTab(CreativeTabs.tabMaterials);
        reedPeeling = (NMProgressiveItem) new NMProgressiveItem(2694, reedStem.itemID).setTargetDurability(100).setTextureName("nightmare:ifhyReedPeeling").setUnlocalizedName("ifhyReedPeeling").setCreativeTab(CreativeTabs.tabMaterials);
        washedPith = new NMItem(2695).setTextureName("nightmare:ifhyWashedPith").setUnlocalizedName("ifhyWashedPith").setCreativeTab(CreativeTabs.tabMaterials);
        wetFusedPlantSheet = new NMItem(2696).setTextureName("nightmare:ifhyWetFusedPlantSheet").setUnlocalizedName("ifhyWetFusedPlantSheet").setCreativeTab(CreativeTabs.tabMaterials);
        plantSheet = new NMItem(2697).setTextureName("nightmare:ifhyPlantSheet").setUnlocalizedName("ifhyPlantSheet").setCreativeTab(CreativeTabs.tabMaterials);
        washedSugarCane = new NMItem(2698).setTextureName("nightmare:ifhyWashedSugarCane").setUnlocalizedName("ifhyWashedSugarCane").setCreativeTab(CreativeTabs.tabMaterials);
        pileOfSticks = new NMItem(2699).setTextureName("nightmare:ifhyPileOfSticks").setUnlocalizedName("ifhyPileOfSticks").setCreativeTab(CreativeTabs.tabMaterials);
        reedStem.setfurnaceburntime(20);
        washedPith.setfurnaceburntime(15);
        plantSheet.setfurnaceburntime(15);
        washedSugarCane.setfurnaceburntime(20);
        pileOfSticks.setfurnaceburntime(180);
        // relocated from 2700..2720 to 4852..4872 to avoid clashing with Accessories addon item IDs.
        boneShard = new NetherItem(4852).setTextureName("nightmare:ifhyBoneShard").setUnlocalizedName("ifhyBoneShard").setCreativeTab(CreativeTabs.tabMaterials);
        stoneKnife = (ItemKnife) new ItemKnife(4853, 300, ItemKnife.TIER_STONE, 32).setDamageVsEntity(2).setTextureName("nightmare:ifhyStoneKnife").setUnlocalizedName("ifhyStoneKnife");
        ironKnife = (ItemKnife) new ItemKnife(4854, 160, ItemKnife.TIER_IRON, 96).setDamageVsEntity(3).setTextureName("nightmare:ifhyIronKnife").setUnlocalizedName("ifhyIronKnife");
        diamondKnife = (ItemKnife) new ItemKnife(4855, 80, ItemKnife.TIER_DIAMOND, 350).setDamageVsEntity(4).setTextureName("nightmare:ifhyDiamondKnife").setUnlocalizedName("ifhyDiamondKnife");
        goldKnife = (ItemKnife) new ItemKnife(2742, 60, ItemKnife.TIER_DIAMOND, 128).setDamageVsEntity(2).setTextureName("nightmare:ifhyGoldKnife").setUnlocalizedName("ifhyGoldKnife");
        tungstenKnife = (ItemKnife) new ItemNetherKnife(2743, 80, ItemKnife.TIER_DIAMOND, 3200).setDamageVsEntity(3).setTextureName("nightmare:ifhyTungstenKnife").setUnlocalizedName("ifhyTungstenKnife");

        ash = new NetherItem(4856).setTextureName("nightmare:ifhyAsh").setUnlocalizedName("ifhyAsh").setCreativeTab(CreativeTabs.tabMaterials);
        ashClump = new NetherItem(4857).setTextureName("nightmare:ifhyAshClump").setUnlocalizedName("ifhyAshClump").setCreativeTab(CreativeTabs.tabMaterials);
        soulChip = new NetherItem(4858).setTextureName("nightmare:ifhySoulChip").setUnlocalizedName("ifhySoulChip").setCreativeTab(CreativeTabs.tabMaterials);
        soulFlint = new ItemSoulFlint(4859).setTextureName("nightmare:ifhySoulFlint").setUnlocalizedName("ifhySoulFlint");
        pigHide = new NetherItem(4860).setTextureName("nightmare:ifhyPigHide").setUnlocalizedName("ifhyPigHide").setCreativeTab(CreativeTabs.tabMaterials);
        pighideString = new NetherItem(4861).setTextureName("nightmare:ifhyPighideString").setUnlocalizedName("ifhyPighideString").setCreativeTab(CreativeTabs.tabMaterials);
        pighideStringCrafting = (NMProgressiveItem)new NetherProgressiveItem(4862, pighideString.itemID).setTargetDurability(100).setTextureName("nightmare:ifhyPighideStringCrafting").setUnlocalizedName("ifhyPighideStringCrafting").setCreativeTab(CreativeTabs.tabMaterials);
        quartzDust = new NetherItem(4863).setTextureName("nightmare:ifhyQuartzDust").setUnlocalizedName("ifhyQuartzDust").setCreativeTab(CreativeTabs.tabMaterials);
        tungstenDust = new NetherItem(4864).setTextureName("nightmare:ifhyTungstenDust").setUnlocalizedName("ifhyTungstenDust").setCreativeTab(CreativeTabs.tabMaterials);
        netherrackChunk = new NetherItem(4865).setTextureName("nightmare:ifhyNetherrackChunk").setUnlocalizedName("ifhyNetherrackChunk").setCreativeTab(CreativeTabs.tabMaterials);
        netherWorkbenchPart = new NetherItem(4866).setTextureName("nightmare:ifhyNetherWorkbenchPart").setUnlocalizedName("ifhyNetherWorkbenchPart").setCreativeTab(CreativeTabs.tabMaterials);
        netherStick = new ItemNetherStick(4867).setTextureName("nightmare:ifhyNetherStick").setUnlocalizedName("ifhyNetherStick").setCreativeTab(CreativeTabs.tabMaterials);
        netherStick.setfurnaceburntime(50);
        netherrackPickaxe = new ItemNetherrackPickaxe(4868).setTextureName("nightmare:ifhyNetherrackPickaxe").setUnlocalizedName("ifhyNetherrackPickaxe").setCreativeTab(CreativeTabs.tabTools);
        netherrackSword = new ItemAlloySword(3477, EnumToolMaterial.STONE, 64, 2.0D, 5, netherrackChunk.itemID)
                .setTextureName("nightmare:ifhyNetherrackSword").setUnlocalizedName("ifhyNetherrackSword").setCreativeTab(CreativeTabs.tabCombat);
        netherFishingRod = new ItemNetherFishingRod(4869, false).setTextureName("nightmare:ifhyNetherFishingRod").setUnlocalizedName("ifhyNetherFishingRod").setCreativeTab(CreativeTabs.tabTools);
        netherFishingRodBaited = new ItemNetherFishingRod(4870, true).setTextureName("nightmare:ifhyNetherFishingRodBaited").setUnlocalizedName("ifhyNetherFishingRodBaited").setCreativeTab(null);
        tungstenShears = new ItemTungstenShears(3514).setTextureName("nightmare:ifhyTungstenShears")
                .setUnlocalizedName("ifhyTungstenShears");
        tungstenFishingRod = new ItemNetherFishingRod(3515, 3516, false, 500)
                .setTextureName("nightmare:ifhyTungstenFishingRod").setUnlocalizedName("ifhyTungstenFishingRod");
        tungstenFishingRodBaited = new ItemNetherFishingRod(3516, 3515, true, 500)
                .setTextureName("nightmare:ifhyTungstenFishingRodBaited").setUnlocalizedName("ifhyTungstenFishingRodBaited")
                .setCreativeTab(null);
        netherResonanceGem = new NetherItem(3517).setTextureName("nightmare:ifhyNetherResonanceGem")
                .setUnlocalizedName("ifhyNetherResonanceGem").setCreativeTab(CreativeTabs.tabMaterials);
        emeraldApple = new NMFoodItem(3533, ((ItemFood)Item.appleRed).getHungerRestored(), 0.0F, false, "ifhyEmeraldApple", false)
                .setTextureName("nightmare:ifhyEmeraldApple").setMaxStackSize(16).setCreativeTab(CreativeTabs.tabFood);

        lavafish = new ItemLavafish(4871).setTextureName("nightmare:ifhyLavafish").setCreativeTab(CreativeTabs.tabFood);
        tungstenPickaxe = new ItemTungstenPickaxe(4872).setTextureName("nightmare:ifhyTungstenPickaxe").setUnlocalizedName("ifhyTungstenPickaxe").setCreativeTab(CreativeTabs.tabTools);
        netherrackHammer = new ItemNetherrackHammer(2721).setTextureName("nightmare:ifhyNetherrackHammer").setUnlocalizedName("ifhyNetherrackHammer").setCreativeTab(CreativeTabs.tabTools);
        tungstenHammer = new ItemTungstenHammer(3478).setTextureName("nightmare:ifhyTungstenHammer")
                .setUnlocalizedName("ifhyTungstenHammer").setCreativeTab(CreativeTabs.tabTools);
        cobaltHammer = new ItemHammer(3676, EnumToolMaterial.EMERALD).durable(4200)
                .setTextureName("nightmare:ifhyCobaltHammer").setUnlocalizedName("ifhyCobaltHammer");
        platinumHammer = new ItemHammer(3677, EnumToolMaterial.EMERALD).durable(6200)
                .setTextureName("nightmare:ifhyPlatinumHammer").setUnlocalizedName("ifhyPlatinumHammer");
        coresteelHammer = new ItemHammer(3686, EnumToolMaterial.EMERALD).durable(9000)
                .setTextureName("nightmare:ifhyCoresteelHammer").setUnlocalizedName("ifhyCoresteelHammer");
        deadzoneHammer = new ItemHammer(3687, EnumToolMaterial.SOULFORGED_STEEL).durable(18000)
                .setTextureName("nightmare:ifhyDeadzoneHammer").setUnlocalizedName("ifhyDeadzoneHammer");
        phaseSteelHammer = new ItemHammer(3688, EnumToolMaterial.SOULFORGED_STEEL).durable(24000)
                .setTextureName("nightmare:ifhyPhaseSteelHammer").setUnlocalizedName("ifhyPhaseSteelHammer");
        tempersteelHammer = new ItemHammer(3689, EnumToolMaterial.EMERALD).durable(10000)
                .setTextureName("nightmare:ifhyTempersteelHammer").setUnlocalizedName("ifhyTempersteelHammer");
        tungstenChunk = new NetherItem(2722).setTextureName("nightmare:ifhyTungstenChunk").setUnlocalizedName("ifhyTungstenChunk").setCreativeTab(CreativeTabs.tabMaterials);
        crushedTungsten = new NetherItem(2723).setTextureName("nightmare:ifhyCrushedTungsten").setUnlocalizedName("ifhyCrushedTungsten").setCreativeTab(CreativeTabs.tabMaterials);
        tungstenConcentrate = new NetherItem(2724).setTextureName("nightmare:ifhyTungstenConcentrate").setUnlocalizedName("ifhyTungstenConcentrate").setCreativeTab(CreativeTabs.tabMaterials);
        brittleTungstenCake = new NetherItem(2725).setTextureName("nightmare:ifhyBrittleTungstenCake").setUnlocalizedName("ifhyBrittleTungstenCake").setCreativeTab(CreativeTabs.tabMaterials);
        tungstenPowder = new NetherItem(2726).setTextureName("nightmare:ifhyTungstenPowder").setUnlocalizedName("ifhyTungstenPowder").setCreativeTab(CreativeTabs.tabMaterials);
        pureTungstenChunk = new NetherItem(2727).setTextureName("nightmare:ifhyPureTungstenChunk").setUnlocalizedName("ifhyPureTungstenChunk").setCreativeTab(CreativeTabs.tabMaterials);
        tungstenNugget = new NetherItem(2728).setTextureName("nightmare:ifhyTungstenNugget").setUnlocalizedName("ifhyTungstenNugget").setCreativeTab(CreativeTabs.tabMaterials);
        tungstenIngot = new NetherItem(2729).setTextureName("nightmare:ifhyTungstenIngot").setUnlocalizedName("ifhyTungstenIngot").setCreativeTab(CreativeTabs.tabMaterials);
        tungstenBucket = new ItemTungstenBucket(2730, false).setTextureName("nightmare:ifhyTungstenBucket").setUnlocalizedName("ifhyTungstenBucket");
        tungstenLavaBucket = new ItemTungstenBucket(2731, true).setTextureName("nightmare:ifhyTungstenLavaBucket").setUnlocalizedName("ifhyTungstenLavaBucket");
        obsidianPowder = new NetherItem(2732).setTextureName("nightmare:ifhyObsidianPowder").setUnlocalizedName("ifhyObsidianPowder").setCreativeTab(CreativeTabs.tabMaterials);
        obsidianPaste = new NetherItem(2733).setTextureName("nightmare:ifhyObsidianPaste").setUnlocalizedName("ifhyObsidianPaste").setCreativeTab(CreativeTabs.tabMaterials);
        obsidianBrick = new NetherItem(2734).setTextureName("nightmare:ifhyObsidianBrick").setUnlocalizedName("ifhyObsidianBrick").setCreativeTab(CreativeTabs.tabMaterials);
        rettedHemp = new NMItem(2735).setTextureName("nightmare:ifhyRettedHemp").setUnlocalizedName("ifhyRettedHemp").setCreativeTab(CreativeTabs.tabMaterials);
        washedHemp = new NMItem(2736).setTextureName("nightmare:ifhyWashedHemp").setUnlocalizedName("ifhyWashedHemp").setCreativeTab(CreativeTabs.tabMaterials);
        driedHemp = new NMItem(2737).setTextureName("nightmare:ifhyDriedHemp").setUnlocalizedName("ifhyDriedHemp").setCreativeTab(CreativeTabs.tabMaterials);
        washedScouredLeather = new NMItem(2738).setTextureName("nightmare:ifhyWashedScouredLeather").setUnlocalizedName("ifhyWashedScouredLeather").setCreativeTab(CreativeTabs.tabMaterials);
        workedScouredLeather = new NMItem(2739).setTextureName("nightmare:ifhyWorkedScouredLeather").setUnlocalizedName("ifhyWorkedScouredLeather").setCreativeTab(CreativeTabs.tabMaterials);
        flintChip = new NMItem(2740).setTextureName("nightmare:ifhyFlintChip").setUnlocalizedName("ifhyFlintChip").setCreativeTab(CreativeTabs.tabMaterials);
        tungstenShovel = new NMShovelItem(2741, EnumToolMaterial.IRON, 3200, 0.7f).setTextureName("nightmare:ifhyTungstenShovel").setUnlocalizedName("ifhyTungstenShovel").setCreativeTab(CreativeTabs.tabTools);
        tungstenAxe = new AxeItem(3508, EnumToolMaterial.IRON)
                .setTextureName("nightmare:ifhyTungstenAxe").setUnlocalizedName("ifhyTungstenAxe");
        tungstenHoe = new HoeItem(3509, EnumToolMaterial.IRON)
                .setTextureName("nightmare:ifhyTungstenHoe").setUnlocalizedName("ifhyTungstenHoe");
        linedHelmet = alloyArmor(3650, 0, 1, 1, 480, 10, 0.0D, Item.leather,
                "ifhyLinedArmor", "item.ifhyLinedArmor.bonus", "ifhyLinedHelmet");
        linedChestplate = alloyArmor(3651, 1, 3, 3, 480, 10, 0.0D, Item.leather,
                "ifhyLinedArmor", "item.ifhyLinedArmor.bonus", "ifhyLinedChestplate");
        linedLeggings = alloyArmor(3652, 2, 2, 2, 480, 10, 0.0D, Item.leather,
                "ifhyLinedArmor", "item.ifhyLinedArmor.bonus", "ifhyLinedLeggings");
        linedBoots = alloyArmor(3653, 3, 1, 1, 480, 10, 0.0D, Item.leather,
                "ifhyLinedArmor", "item.ifhyLinedArmor.bonus", "ifhyLinedBoots");
        anglerHelmet = alloyArmor(3510, 0, 1, 1, 400, 12, 0.0D, Item.leather,
                "ifhyAnglerArmor", "item.ifhyAnglerArmor.bonus", "ifhyAnglerHelmet");
        anglerChestplate = alloyArmor(3511, 1, 3, 3, 400, 12, 0.0D, Item.leather,
                "ifhyAnglerArmor", "item.ifhyAnglerArmor.bonus", "ifhyAnglerChestplate");
        anglerLeggings = alloyArmor(3512, 2, 2, 2, 400, 12, 0.0D, Item.leather,
                "ifhyAnglerArmor", "item.ifhyAnglerArmor.bonus", "ifhyAnglerLeggings");
        anglerBoots = alloyArmor(3513, 3, 1, 1, 400, 12, 0.0D, Item.leather,
                "ifhyAnglerArmor", "item.ifhyAnglerArmor.bonus", "ifhyAnglerBoots");
        ironScythe = new ItemScythe(2748, EnumToolMaterial.IRON, 3.5F).setTextureName("nightmare:ifhyIronScythe").setUnlocalizedName("ifhyIronScythe").setCreativeTab(CreativeTabs.tabCombat);
        diamondScythe = new ItemScythe(2749, EnumToolMaterial.EMERALD, 4.0F).setTextureName("nightmare:ifhyDiamondScythe").setUnlocalizedName("ifhyDiamondScythe").setCreativeTab(CreativeTabs.tabCombat);
        tungstenScythe = new ItemTungstenScythe(2750).setTextureName("nightmare:ifhyTungstenScythe").setUnlocalizedName("ifhyTungstenScythe").setCreativeTab(CreativeTabs.tabCombat);
        aquamarine = new NMItem(2751).setTextureName("nightmare:ifhyAquamarine").setUnlocalizedName("ifhyAquamarine").setCreativeTab(CreativeTabs.tabMaterials);
        highSpeedMinecart = new ItemHighSpeedMinecart(2752, 0).setTextureName("nightmare:ifhyHighSpeedMinecart").setUnlocalizedName("ifhyHighSpeedMinecart");
        highSpeedChestMinecart = new ItemHighSpeedMinecart(2753, 1).setTextureName("nightmare:ifhyHighSpeedChestMinecart").setUnlocalizedName("ifhyHighSpeedChestMinecart");
        highSpeedFurnaceMinecart = new ItemHighSpeedMinecart(3257, 2).setTextureName("nightmare:ifhyHighSpeedFurnaceMinecart").setUnlocalizedName("ifhyHighSpeedFurnaceMinecart");
        moistureFertilizer = (ItemChunkFertilizer)new ItemChunkFertilizer(2744, ChunkAttribute.MOISTURE)
                .setTextureName("nightmare:ifhyMoistureFertilizer")
                .setUnlocalizedName("ifhyMoistureFertilizer")
                .setCreativeTab(CreativeTabs.tabMaterials);
        potassiumFertilizer = (ItemChunkFertilizer)new ItemChunkFertilizer(2745, ChunkAttribute.POTASSIUM)
                .setTextureName("nightmare:ifhyPotassiumFertilizer")
                .setUnlocalizedName("ifhyPotassiumFertilizer")
                .setCreativeTab(CreativeTabs.tabMaterials);
        acidityFertilizer = (ItemChunkFertilizer)new ItemChunkFertilizer(2746, ChunkAttribute.ACIDITY)
                .setTextureName("nightmare:ifhyAcidityFertilizer")
                .setUnlocalizedName("ifhyAcidityFertilizer")
                .setCreativeTab(CreativeTabs.tabMaterials);
        porosityFertilizer = (ItemChunkFertilizer)new ItemChunkFertilizer(2747, ChunkAttribute.POROSITY)
                .setTextureName("nightmare:ifhyPorosityFertilizer")
                .setUnlocalizedName("ifhyPorosityFertilizer")
                .setCreativeTab(CreativeTabs.tabMaterials);
        upgradedNitrogenFertilizer = (ItemChunkFertilizer)new ItemChunkFertilizer(3471, ChunkAttribute.NITROGEN,
                ChunkAttributeManager.UPGRADED_FERTILIZER_GAIN, ChunkAttributeManager.UPGRADED_FERTILIZER_PENALTY)
                .setTextureName("nightmare:ifhyUpgradedNitrogenFertilizer").setUnlocalizedName("ifhyUpgradedNitrogenFertilizer")
                .setCreativeTab(CreativeTabs.tabMaterials);
        upgradedMoistureFertilizer = (ItemChunkFertilizer)new ItemChunkFertilizer(3472, ChunkAttribute.MOISTURE,
                ChunkAttributeManager.UPGRADED_FERTILIZER_GAIN, ChunkAttributeManager.UPGRADED_FERTILIZER_PENALTY)
                .setTextureName("nightmare:ifhyUpgradedMoistureFertilizer").setUnlocalizedName("ifhyUpgradedMoistureFertilizer")
                .setCreativeTab(CreativeTabs.tabMaterials);
        upgradedPotassiumFertilizer = (ItemChunkFertilizer)new ItemChunkFertilizer(3473, ChunkAttribute.POTASSIUM,
                ChunkAttributeManager.UPGRADED_FERTILIZER_GAIN, ChunkAttributeManager.UPGRADED_FERTILIZER_PENALTY)
                .setTextureName("nightmare:ifhyUpgradedPotassiumFertilizer").setUnlocalizedName("ifhyUpgradedPotassiumFertilizer")
                .setCreativeTab(CreativeTabs.tabMaterials);
        upgradedAcidityFertilizer = (ItemChunkFertilizer)new ItemChunkFertilizer(3474, ChunkAttribute.ACIDITY,
                ChunkAttributeManager.UPGRADED_FERTILIZER_GAIN, ChunkAttributeManager.UPGRADED_FERTILIZER_PENALTY)
                .setTextureName("nightmare:ifhyUpgradedAcidityFertilizer").setUnlocalizedName("ifhyUpgradedAcidityFertilizer")
                .setCreativeTab(CreativeTabs.tabMaterials);
        upgradedPorosityFertilizer = (ItemChunkFertilizer)new ItemChunkFertilizer(3475, ChunkAttribute.POROSITY,
                ChunkAttributeManager.UPGRADED_FERTILIZER_GAIN, ChunkAttributeManager.UPGRADED_FERTILIZER_PENALTY)
                .setTextureName("nightmare:ifhyUpgradedPorosityFertilizer").setUnlocalizedName("ifhyUpgradedPorosityFertilizer")
                .setCreativeTab(CreativeTabs.tabMaterials);

        redstoneCrystal = new NMItem(2754).setTextureName("nightmare:ifhyRedstoneCrystal").setUnlocalizedName("ifhyRedstoneCrystal").setCreativeTab(CreativeTabs.tabMaterials);
        refinedRedstone = new NMItem(2755).setTextureName("nightmare:ifhyRefinedRedstone").setUnlocalizedName("ifhyRefinedRedstone").setCreativeTab(CreativeTabs.tabMaterials);
        azureSalt = new NetherItem(2756).setTextureName("nightmare:ifhyAzureSalt").setUnlocalizedName("ifhyAzureSalt").setCreativeTab(CreativeTabs.tabMaterials);
        azureSlag = new NetherItem(2757).setTextureName("nightmare:ifhyAzureSlag").setUnlocalizedName("ifhyAzureSlag").setCreativeTab(CreativeTabs.tabMaterials);
        brittleAzureCake = new NMItem(2758).setTextureName("nightmare:ifhyBrittleAzureCake").setUnlocalizedName("ifhyBrittleAzureCake").setCreativeTab(CreativeTabs.tabMaterials);
        rawAzureStone = new NMItem(2759).setTextureName("nightmare:ifhyRawAzureStone").setUnlocalizedName("ifhyRawAzureStone").setCreativeTab(CreativeTabs.tabMaterials);
        crushedAzureStone = new NMItem(2760).setTextureName("nightmare:ifhyCrushedAzureStone").setUnlocalizedName("ifhyCrushedAzureStone").setCreativeTab(CreativeTabs.tabMaterials);
        washedAzureSediment = new NMItem(2761).setTextureName("nightmare:ifhyWashedAzureSediment").setUnlocalizedName("ifhyWashedAzureSediment").setCreativeTab(CreativeTabs.tabMaterials);
        lapisPrecipitate = new NMItem(2762).setTextureName("nightmare:ifhyLapisPrecipitate").setUnlocalizedName("ifhyLapisPrecipitate").setCreativeTab(CreativeTabs.tabMaterials);
        hydraulicLens = new NMItem(2763).setTextureName("nightmare:ifhyHydraulicLens").setUnlocalizedName("ifhyHydraulicLens").setCreativeTab(CreativeTabs.tabMaterials);
        fluidGauge = new NMItem(2764).setTextureName("nightmare:ifhyFluidGauge").setUnlocalizedName("ifhyFluidGauge").setCreativeTab(CreativeTabs.tabMaterials);
        searingSilverScale = new NetherItem(2765).setTextureName("nightmare:ifhySearingSilverScale").setUnlocalizedName("ifhySearingSilverScale").setCreativeTab(CreativeTabs.tabMaterials);
        denseNetherrackCore = new NetherItem(2766).setTextureName("nightmare:ifhyDenseNetherrackCore").setUnlocalizedName("ifhyDenseNetherrackCore").setCreativeTab(CreativeTabs.tabMaterials);
        deadzoneShard = new NetherItem(2767).setTextureName("nightmare:ifhyDeadzoneShard").setUnlocalizedName("ifhyDeadzoneShard").setCreativeTab(CreativeTabs.tabMaterials);
//        netherTradePlaceholder = new NetherItem(2768).setTextureName("nightmare:ifhyNetherTradePlaceholder").setUnlocalizedName("ifhyNetherTradePlaceholder").setCreativeTab(CreativeTabs.tabMaterials);
        invocationFragment = new NetherItem(2769).setTextureName("nightmare:ifhyInvocationFragment").setUnlocalizedName("ifhyInvocationFragment").setCreativeTab(CreativeTabs.tabMaterials);
        invocationSeal = new NetherItem(2770).setTextureName("nightmare:ifhyInvocationSeal").setUnlocalizedName("ifhyInvocationSeal").setCreativeTab(CreativeTabs.tabMaterials);
        endAccordFragment = new NetherItem(2771).setTextureName("nightmare:ifhyEndAccordFragment").setUnlocalizedName("ifhyEndAccordFragment").setCreativeTab(CreativeTabs.tabMaterials);
        endAccord = new NetherItem(2772).setTextureName("nightmare:ifhyEndAccord").setUnlocalizedName("ifhyEndAccord").setCreativeTab(CreativeTabs.tabMaterials);
        debugVillagerLevel = new ItemVillagerDebugTool(2773, ItemVillagerDebugTool.Action.INCREASE_LEVEL)
                .setTextureName("nightmare:ifhyDebugVillagerLevel").setUnlocalizedName("ifhyDebugVillagerLevel");
        debugVillagerProgress = new ItemVillagerDebugTool(2774, ItemVillagerDebugTool.Action.INCREASE_PROGRESS)
                .setTextureName("nightmare:ifhyDebugVillagerProgress").setUnlocalizedName("ifhyDebugVillagerProgress");
        debugVillagerReroll = new ItemVillagerDebugTool(2775, ItemVillagerDebugTool.Action.REROLL_TRADES)
                .setTextureName("nightmare:ifhyDebugVillagerReroll").setUnlocalizedName("ifhyDebugVillagerReroll");
        // Item adds 256 to constructor IDs. Keep these custom IDs away from the densely
        // occupied legacy block/item range; registration is verified before recipes are added.
        librarianEnderTreatise = new NMItem(3200)
                .setMaxStackSize(1)
                .setTextureName("nightmare:ifhyLibrarianEnderTreatise")
                .setUnlocalizedName("ifhyLibrarianEnderTreatise")
                .setCreativeTab(CreativeTabs.tabMaterials);
        automationEssence = new NMItem(3201)
                .setTextureName("nightmare:ifhyAutomationEssence")
                .setUnlocalizedName("ifhyAutomationEssence")
                .setCreativeTab(CreativeTabs.tabMaterials);
        husbandryEssence = new NMItem(3202)
                .setTextureName("nightmare:ifhyHusbandryEssence")
                .setUnlocalizedName("ifhyAgrarianEssence")
                .setCreativeTab(CreativeTabs.tabMaterials);
        infernalEssence = new NetherItem(3203)
                .setTextureName("nightmare:ifhyInfernoEssence")
                .setUnlocalizedName("ifhyInfernalEssence")
                .setCreativeTab(CreativeTabs.tabMaterials);
        artisanEssence = new NMItem(3204)
                .setTextureName("nightmare:ifhyArtificeEssence")
                .setUnlocalizedName("ifhyArtisanEssence")
                .setCreativeTab(CreativeTabs.tabMaterials);
        stoneStick = new ItemPlaceableStick(3205)
                .setTextureName("nightmare:ifhyStoneStick")
                .setUnlocalizedName("ifhyStoneStick")
                .setCreativeTab(CreativeTabs.tabMaterials);
        ironStick = new ItemPlaceableStick(3206)
                .setTextureName("nightmare:ifhyIronStick")
                .setUnlocalizedName("ifhyIronStick")
                .setCreativeTab(CreativeTabs.tabMaterials);
        diamondStick = new ItemPlaceableStick(3207)
                .setTextureName("nightmare:ifhyDiamondStick")
                .setUnlocalizedName("ifhyDiamondStick")
                .setCreativeTab(CreativeTabs.tabMaterials);
        glueSlurry = new NMItem(3208)
                .setTextureName("nightmare:ifhyGlueSlurry")
                .setUnlocalizedName("ifhyGlueSlurry")
                .setCreativeTab(CreativeTabs.tabMaterials);
        pressedGlueCake = new NMItem(3209)
                .setTextureName("nightmare:ifhyPressedGlueCake")
                .setUnlocalizedName("ifhyPressedGlueCake")
                .setCreativeTab(CreativeTabs.tabMaterials);
        roughStoneBrick = new NMItem(3210)
                .setTextureName("nightmare:ifhyRoughStoneBrick")
                .setUnlocalizedName("ifhyRoughStoneBrick")
                .setCreativeTab(CreativeTabs.tabMaterials);
        hammeredStoneBrick = new NMItem(3211)
                .setTextureName("nightmare:ifhyHammeredStoneBrick")
                .setUnlocalizedName("ifhyHammeredStoneBrick")
                .setCreativeTab(CreativeTabs.tabMaterials);
        mortaredStoneBrick = new NMItem(3212)
                .setTextureName("nightmare:ifhyMortaredStoneBrick")
                .setUnlocalizedName("ifhyMortaredStoneBrick")
                .setCreativeTab(CreativeTabs.tabMaterials);
        ironBrick = new NMItem(3213)
                .setTextureName("nightmare:ifhyIronBrick")
                .setUnlocalizedName("ifhyIronBrick")
                .setCreativeTab(CreativeTabs.tabMaterials);
        diamondBrick = new NMItem(3214)
                .setTextureName("nightmare:ifhyDiamondBrick")
                .setUnlocalizedName("ifhyDiamondBrick")
                .setCreativeTab(CreativeTabs.tabMaterials);
        crystalPowder = new NMItem(3215)
                .setTextureName("nightmare:ifhyCrystalPowder")
                .setUnlocalizedName("ifhyCrystalPowder")
                .setCreativeTab(CreativeTabs.tabMaterials);
        glassBatch = new NMItem(3216)
                .setTextureName("nightmare:ifhyGlassBatch")
                .setUnlocalizedName("ifhyGlassBatch")
                .setCreativeTab(CreativeTabs.tabMaterials);
        dyeBlend = new NMItem(3217)
                .setTextureName("nightmare:ifhyDyeBlend")
                .setUnlocalizedName("ifhyDyeBlend")
                .setCreativeTab(CreativeTabs.tabMaterials);
        potassiumCrystal = new NMItem(3218).setTextureName("nightmare:ifhyPotassiumCrystal")
                .setUnlocalizedName("ifhyPotassiumCrystal").setCreativeTab(CreativeTabs.tabMaterials);
        nitrogenCrystal = new NMItem(3219).setTextureName("nightmare:ifhyNitrogenCrystal")
                .setUnlocalizedName("ifhyNitrogenCrystal").setCreativeTab(CreativeTabs.tabMaterials);
        acidCrystal = new NMItem(3220).setTextureName("nightmare:ifhyAcidCrystal")
                .setUnlocalizedName("ifhyAcidCrystal").setCreativeTab(CreativeTabs.tabMaterials);
        porosityAggregate = new NMItem(3221).setTextureName("nightmare:ifhyPorosityAggregate")
                .setUnlocalizedName("ifhyPorosityAggregate").setCreativeTab(CreativeTabs.tabMaterials);
        soilSample = new ItemSoilSample(3222).setTextureName("nightmare:ifhySoilSample")
                .setUnlocalizedName("ifhySoilSample").setCreativeTab(CreativeTabs.tabMaterials);
        brokenHoeFragment = new ItemQuestFragment(3223, 8)
                .setTextureName("nightmare:ifhyBrokenHoeFragment").setUnlocalizedName("ifhyBrokenHoeFragment")
                .setCreativeTab(CreativeTabs.tabTools);
        farmersFavoriteHoe = new NMItem(3224).setMaxStackSize(1).setTextureName("nightmare:ifhyFarmersFavoriteHoe")
                .setUnlocalizedName("ifhyFarmersFavoriteHoe").setCreativeTab(CreativeTabs.tabMaterials);
        unbakedChocolateCake = new NMItem(3225).setMaxStackSize(1).setTextureName("nightmare:ifhyUnbakedChocolateCake")
                .setUnlocalizedName("ifhyUnbakedChocolateCake").setCreativeTab(CreativeTabs.tabFood);
        chocolateCake = new NMItem(3226).setMaxStackSize(1).setTextureName("nightmare:ifhyChocolateCake")
                .setUnlocalizedName("ifhyChocolateCake").setCreativeTab(CreativeTabs.tabFood);
        burnedChocolateCake = new NMItem(3227).setMaxStackSize(1).setTextureName("nightmare:ifhyBurnedChocolateCake")
                .setUnlocalizedName("ifhyBurnedChocolateCake").setCreativeTab(CreativeTabs.tabFood);
        brokenPickaxeFragment = new ItemQuestFragment(3228, 4)
                .setTextureName("nightmare:ifhyBrokenPickaxeFragment").setUnlocalizedName("ifhyBrokenPickaxeFragment")
                .setCreativeTab(CreativeTabs.tabTools);
        blacksmithFavoritePickaxe = new NMItem(3229).setMaxStackSize(1).setTextureName("nightmare:ifhyBlacksmithFavoritePickaxe")
                .setUnlocalizedName("ifhyBlacksmithFavoritePickaxe").setCreativeTab(CreativeTabs.tabMaterials);
        mechanicalWrench = new ItemMechanicalWrench(3230).setTextureName("nightmare:ifhyMechanicalWrench")
                .setUnlocalizedName("ifhyMechanicalWrench").setCreativeTab(CreativeTabs.tabTools);

        rawMercuryCrystal = material(3231, "ifhyRawMercuryCrystal");
        mercuryPowder = material(3232, "ifhyMercuryPowder");
        washedMercuryConcentrate = material(3233, "ifhyWashedMercuryConcentrate");
        mercuryAmalgam = material(3234, "ifhyMercuryAmalgam");
        enderCrystal = material(3235, "ifhyEnderCrystal");
        enderDust = material(3236, "ifhyEnderDust");
        enderShell = material(3237, "ifhyEnderShell");
        enderShellPowder = material(3238, "ifhyEnderShellPowder");
        paleRoot = material(3239, "ifhyPaleRoot");
        cinderStalkSeeds = new NativeCropSeeds(3691, 2682, "ifhyCinderStalkSeeds");
        cinderGrain = netherMaterial(3692, "ifhyCinderGrain");
        soulBulbSeeds = new NativeCropSeeds(3693, 2683, "ifhySoulBulbSeeds");
        soulPetals = netherMaterial(3694, "ifhySoulPetals");
        paleRootSeeds = new api.item.items.SeedItem(3240, 2443)
                .setTextureName("nightmare:ifhyPaleRootSeeds").setUnlocalizedName("ifhyPaleRootSeeds");
        paleRootPulp = material(3241, "ifhyPaleRootPulp");
        paleRootResin = material(3242, "ifhyPaleRootResin");
        firedCrucibleLiner = material(3243, "ifhyFiredCrucibleLiner").setMaxStackSize(1);
        phaseSteelCharge = material(3244, "ifhyPhaseSteelCharge");
        phaseSteelIngot = material(3245, "ifhyPhaseSteelIngot");
        phaseSteelPlate = material(3246, "ifhyPhaseSteelPlate");
        enderMechanism = material(3247, "ifhyEnderMechanism");

        enderSword = (ItemEnderSword)new ItemEnderSword(3248)
                .setTextureName("nightmare:ifhyEnderSword").setUnlocalizedName("ifhyEnderSword");
        enderPickaxe = (ItemEnderPickaxe)new ItemEnderPickaxe(3249)
                .setTextureName("nightmare:ifhyEnderPickaxe").setUnlocalizedName("ifhyEnderPickaxe");
        enderAxe = (ItemEnderAxe)new ItemEnderAxe(3250)
                .setTextureName("nightmare:ifhyEnderAxe").setUnlocalizedName("ifhyEnderAxe");
        enderShovel = (ItemEnderShovel)new ItemEnderShovel(3251)
                .setTextureName("nightmare:ifhyEnderShovel").setUnlocalizedName("ifhyEnderShovel");
        enderHoe = (ItemEnderHoe)new ItemEnderHoe(3252)
                .setTextureName("nightmare:ifhyEnderHoe").setUnlocalizedName("ifhyEnderHoe");
        enderHelmet = (ItemEnderArmor)new ItemEnderArmor(3253, 0, 2)
                .setTextureName("nightmare:ifhyEnderHelmet").setUnlocalizedName("ifhyEnderHelmet");
        enderChestplate = (ItemEnderArmor)new ItemEnderArmor(3254, 1, 4)
                .setTextureName("nightmare:ifhyEnderChestplate").setUnlocalizedName("ifhyEnderChestplate");
        enderLeggings = (ItemEnderArmor)new ItemEnderArmor(3255, 2, 3)
                .setTextureName("nightmare:ifhyEnderLeggings").setUnlocalizedName("ifhyEnderLeggings");
        enderBoots = (ItemEnderArmor)new ItemEnderArmor(3256, 3, 1)
                .setTextureName("nightmare:ifhyEnderBoots").setUnlocalizedName("ifhyEnderBoots");
        snowPile = new NMItem(3258).setTextureName("nightmare:ifhySnowPile").setUnlocalizedName("ifhySnowPile")
                .setCreativeTab(CreativeTabs.tabMaterials);

        lateGameMaterial = new ItemLateGameMaterial(3452);
        phaseCell = new ItemPhaseCell(3453);
        aetherChunk = material(3454, "ifhyAetherChunk");
        aetherNugget = material(3455, "ifhyAetherNugget");
        aetherIngot = material(3456, "ifhyAetherIngot");

        carbonRichIronMix = material(3259, "ifhyCarbonRichIronMix");
        carburizedIronBloom = new NMPlaceAsBlockItem(3260, NMFields.BLOCK_CARBURIZED_IRON_BLOOM)
                .setTextureName("nightmare:ifhyCarburizedIronBloom").setUnlocalizedName("ifhyCarburizedIronBloom")
                .setCreativeTab(CreativeTabs.tabMaterials);
        carbonIronNugget = material(3261, "ifhyCarbonIronNugget");
        carbonIronIngot = material(3262, "ifhyCarbonIronIngot");
        carbonIronPlate = material(3263, "ifhyCarbonIronPlate");
        lithiumTreatedIronBlank = material(3264, "ifhyLithiumTreatedIronBlank");
        reinforcedIronIngot = material(3265, "ifhyReinforcedIronIngot");
        reinforcedIronPlate = material(3266, "ifhyReinforcedIronPlate");
        wetGasket = material(3267, "ifhyWetGasket");
        waxedGasket = material(3268, "ifhyWaxedGasket");
        refractoryPaste = material(3269, "ifhyRefractoryPaste");
        wetRefractoryCloth = material(3270, "ifhyWetRefractoryCloth");
        refractoryCloth = material(3271, "ifhyRefractoryCloth");
        pressureRegulator = material(3272, "ifhyPressureRegulator");
        thermalLaminate = material(3273, "ifhyThermalLaminate");

        carbonIronHelmet = carbonIronArmor(3274, 0, 2, 5, 2500, 5, 0.0D,
                carbonIronNugget, "ifhyCarbonIronArmor", "item.ifhyCarbonIronArmor.bonus", "ifhyCarbonIronHelmet");
        carbonIronChestplate = carbonIronArmor(3275, 1, 7, 9, 2500, 5, 0.0D,
                carbonIronNugget, "ifhyCarbonIronArmor", "item.ifhyCarbonIronArmor.bonus", "ifhyCarbonIronChestplate");
        carbonIronLeggings = carbonIronArmor(3276, 2, 5, 7, 2500, 5, 0.0D,
                carbonIronNugget, "ifhyCarbonIronArmor", "item.ifhyCarbonIronArmor.bonus", "ifhyCarbonIronLeggings");
        carbonIronBoots = carbonIronArmor(3277, 3, 2, 4, 2500, 5, 0.0D,
                carbonIronNugget, "ifhyCarbonIronArmor", "item.ifhyCarbonIronArmor.bonus", "ifhyCarbonIronBoots");

        reinforcedIronHelmet = alloyArmor(3278, 0, 2, 4, 4000, 8, 0.025D,
                reinforcedIronIngot, "ifhyReinforcedIronArmor", "item.ifhyReinforcedIronArmor.bonus", "ifhyReinforcedIronHelmet");
        reinforcedIronChestplate = alloyArmor(3279, 1, 6, 7, 4000, 8, 0.025D,
                reinforcedIronIngot, "ifhyReinforcedIronArmor", "item.ifhyReinforcedIronArmor.bonus", "ifhyReinforcedIronChestplate");
        reinforcedIronLeggings = alloyArmor(3280, 2, 5, 5, 4000, 8, 0.025D,
                reinforcedIronIngot, "ifhyReinforcedIronArmor", "item.ifhyReinforcedIronArmor.bonus", "ifhyReinforcedIronLeggings");
        reinforcedIronBoots = alloyArmor(3281, 3, 2, 3, 4000, 8, 0.025D,
                reinforcedIronIngot, "ifhyReinforcedIronArmor", "item.ifhyReinforcedIronArmor.bonus", "ifhyReinforcedIronBoots");

        nickelWorkLeggings = alloyArmor(3282, 2, 3, 4, 1500, 10, 0.0D,
                nickelPlate, "ifhyNickelArmor","ifhyNickelWorkLeggings");
        nickelWorkBoots = alloyArmor(3283, 3, 1, 2, 1500, 10, 0.0D,
                nickelPlate, "ifhyNickelArmor", "ifhyNickelWorkBoots");

        heatResistantHelmet = heatArmor(3284, 0, 3, 4, 5000,
                "ifhyHeatResistantHelmet");
        heatResistantChestplate = heatArmor(3285, 1, 8, 7, 5000,
                "ifhyHeatResistantChestplate");
        heatResistantLeggings = heatArmor(3286, 2, 6, 6, 5000,
                "ifhyHeatResistantLeggings");
        heatResistantBoots = heatArmor(3287, 3, 3, 3, 5000,
                "ifhyHeatResistantBoots");

        tungstenPlate = new NetherItem(3290).setTextureName("nightmare:ifhyTungstenPlate")
                .setUnlocalizedName("ifhyTungstenPlate").setCreativeTab(CreativeTabs.tabMaterials);

        thermalChestLining = material(3291, "ifhyThermalChestLining");
        tankReinforcementCradle = netherMaterial(3292, "ifhyTankReinforcementCradle");
        moltenQuartzCompound = netherMaterial(3293, "ifhyMoltenQuartzCompound");
        quartzglassIngot = netherMaterial(3294, "ifhyQuartzglassIngot");
        quartzglassPlate = netherMaterial(3295, "ifhyQuartzglassPlate");
        divingMask = (ItemDivingGear)new ItemDivingGear(3288, 0, 2, 3, 5000, 8, 0.0D,
                quartzglassPlate.itemID, 0.60F, 0, "ifhyDivingMask", "item.ifhyDivingGear.bonus")
                .setTextureName("nightmare:ifhyDivingMask").setUnlocalizedName("ifhyDivingMask");
        divingTank = (ItemDivingGear)new ItemDivingGear(3289, 1, 0, 7, 8000, 8, 0.0D,
                tungstenPlate.itemID, 0.75F, 20 * 60 * 4, "ifhyDivingGear", "item.ifhyDivingGear.bonus")
                .setTextureName("nightmare:ifhyDivingTank").setUnlocalizedName("ifhyDivingTank");
        crackedEmerald = material(3296, "ifhyCrackedEmerald");
        emeraldGrit = material(3297, "ifhyEmeraldGrit");
        washedEmeraldPowder = material(3298, "ifhyWashedEmeraldPowder");
        verdantIngot = material(3299, "ifhyVerdantIngot");
        verdantPlate = material(3300, "ifhyVerdantPlate");
        blackglassCharge = netherMaterial(3301, "ifhyBlackglassCharge");
        blackglassIngot = netherMaterial(3302, "ifhyBlackglassIngot");
        blackglassPlate = netherMaterial(3303, "ifhyBlackglassPlate");
        saturatedCoresteelCharge = netherMaterial(3304, "ifhySaturatedCoresteelCharge");
        cooledCoresteelCharge = netherMaterial(3305, "ifhyCooledCoresteelCharge");
        coresteelIngot = netherMaterial(3306, "ifhyCoresteelIngot");
        coresteelPlate = netherMaterial(3307, "ifhyCoresteelPlate");
        unstableDeadzoneCharge = netherMaterial(3308, "ifhyUnstableDeadzoneCharge");
        deadzoneAlloyIngot = netherMaterial(3309, "ifhyDeadzoneAlloyIngot");
        deadzoneAlloyPlate = netherMaterial(3310, "ifhyDeadzoneAlloyPlate");
        solarCloth = netherMaterial(3311, "ifhySolarBaffle");

        tungstenHelmet = netherArmor(3312, 0, 3, 7, 3200, 6, 0.055D, tungstenIngot,
                "ifhyTungstenArmor", "item.ifhyTungstenArmor.bonus", "ifhyTungstenHelmet");
        tungstenChestplate = netherArmor(3313, 1, 8, 12, 3200, 6, 0.055D, tungstenIngot,
                "ifhyTungstenArmor", "item.ifhyTungstenArmor.bonus", "ifhyTungstenChestplate");
        tungstenLeggings = netherArmor(3314, 2, 6, 10, 3200, 6, 0.055D, tungstenIngot,
                "ifhyTungstenArmor", "item.ifhyTungstenArmor.bonus", "ifhyTungstenLeggings");
        tungstenBoots = netherArmor(3315, 3, 3, 6, 3200, 6, 0.055D, tungstenIngot,
                "ifhyTungstenArmor", "item.ifhyTungstenArmor.bonus", "ifhyTungstenBoots");

        coresteelHelmet = coresteelArmor(3316, 0, 3, 6, 24000, 4800, "ifhyCoresteelHelmet");
        coresteelChestplate = coresteelArmor(3317, 1, 8, 10, 24000, 9600, "ifhyCoresteelChestplate");
        coresteelLeggings = coresteelArmor(3318, 2, 6, 8, 24000, 7200, "ifhyCoresteelLeggings");
        coresteelBoots = coresteelArmor(3319, 3, 3, 5, 24000, 4800, "ifhyCoresteelBoots");

        deadzoneHelmet = netherArmor(3320, 0, 3, 4, 42000, 8, 0.05D, deadzoneAlloyIngot,
                "ifhyDeadzoneArmor", "item.ifhyDeadzoneArmor.bonus", "ifhyDeadzoneHelmet");
        deadzoneChestplate = netherArmor(3321, 1, 9, 7, 42000, 8, 0.05D, deadzoneAlloyIngot,
                "ifhyDeadzoneArmor", "item.ifhyDeadzoneArmor.bonus", "ifhyDeadzoneChestplate");
        deadzoneLeggings = netherArmor(3322, 2, 7, 6, 42000, 8, 0.05D, deadzoneAlloyIngot,
                "ifhyDeadzoneArmor", "item.ifhyDeadzoneArmor.bonus", "ifhyDeadzoneLeggings");
        deadzoneBoots = netherArmor(3323, 3, 3, 3, 42000, 8, 0.05D, deadzoneAlloyIngot,
                "ifhyDeadzoneArmor", "item.ifhyDeadzoneArmor.bonus", "ifhyDeadzoneBoots");

        sunHelmet = sunArmorPiece(3324, 0, 3, 3, "ifhySunHelmet");
        sunChestplate = sunArmorPiece(3325, 1, 8, 6, "ifhySunChestplate");
        sunLeggings = sunArmorPiece(3326, 2, 6, 5, "ifhySunLeggings");
        sunBoots = sunArmorPiece(3327, 3, 3, 3, "ifhySunBoots");
        sunVisor = (ItemSunDivingGear)new ItemSunDivingGear(3328, 0, 3, 3, 40000, 10, 0.05D,
                deadzoneAlloyIngot.itemID, 0.90F, 0, "ifhySunVisor", "item.ifhySunArmor.bonus", 0.15F)
                .setTextureName("nightmare:ifhySunVisor").setUnlocalizedName("ifhySunVisor");
        sunReservoir = (ItemSunDivingGear)new ItemSunDivingGear(3329, 1, 8, 6, 40000, 10, 0.05D,
                coresteelIngot.itemID, 0.90F, 20 * 60 * 6, "ifhySunArmor", "item.ifhySunArmor.bonus", 0.15F)
                .setTextureName("nightmare:ifhySunReservoir").setUnlocalizedName("ifhySunReservoir");

        signalConductiveCharge = material(3330, "ifhySignalConductiveCharge");
        signalAlloyIngot = material(3331, "ifhySignalAlloyIngot");
        signalAlloyPlate = material(3332, "ifhySignalAlloyPlate");
        azureSlip = material(3333, "ifhyAzureSlip");
        azureCeramicIngot = material(3334, "ifhyAzureCeramicIngot");
        azureCeramicPlate = material(3335, "ifhyAzureCeramicPlate");
        crystalLatticeCharge = material(3336, "ifhyCrystalLatticeCharge");
        setCrystalLattice = material(3337, "ifhySetCrystalLattice");
        prismaticIngot = material(3338, "ifhyPrismaticIngot");
        prismaticPlate = material(3339, "ifhyPrismaticPlate");
        sealedQuicksilverIngot = material(3340, "ifhySealedQuicksilverIngot");
        sealedQuicksilverPlate = material(3341, "ifhySealedQuicksilverPlate");
        endstonePowder = material(3342, "ifhyEndstonePowder");
        endstoneClay = material(3343, "ifhyEndstoneClay");
        endstoneIngot = material(3344, "ifhyEndstoneIngot");
        endstonePlate = material(3345, "ifhyEndstonePlate");
        darkIngot = netherMaterial(3346, "ifhyDarkIngot");

        signalHelmet = chargedArmor(3347, 0, 2, 2, 6000, signalAlloyIngot, "ifhySignalArmor", "item.ifhySignalArmor.bonus", "ifhySignalHelmet");
        signalChestplate = chargedArmor(3348, 1, 6, 4, 6000, signalAlloyIngot, "ifhySignalArmor", "item.ifhySignalArmor.bonus", "ifhySignalChestplate");
        signalLeggings = chargedArmor(3349, 2, 5, 3, 6000, signalAlloyIngot, "ifhySignalArmor", "item.ifhySignalArmor.bonus", "ifhySignalLeggings");
        signalBoots = chargedArmor(3350, 3, 2, 1, 6000, signalAlloyIngot, "ifhySignalArmor", "item.ifhySignalArmor.bonus", "ifhySignalBoots");
        azureHelmet = alloyArmor(3351, 0, 2, 2, 7000, 22, 0.0D, azureCeramicIngot, "ifhyAzureArmor", "item.ifhyAzureArmor.bonus", "ifhyAzureHelmet");
        azureChestplate = alloyArmor(3352, 1, 5, 4, 7000, 22, 0.0D, azureCeramicIngot, "ifhyAzureArmor", "item.ifhyAzureArmor.bonus", "ifhyAzureChestplate");
        azureLeggings = alloyArmor(3353, 2, 4, 3, 7000, 22, 0.0D, azureCeramicIngot, "ifhyAzureArmor", "item.ifhyAzureArmor.bonus", "ifhyAzureLeggings");
        azureBoots = alloyArmor(3354, 3, 2, 1, 7000, 22, 0.0D, azureCeramicIngot, "ifhyAzureArmor", "item.ifhyAzureArmor.bonus", "ifhyAzureBoots");
        prismaticHelmet = alloyArmor(3355, 0, 2, 1, 5500, 16, 0.0D, prismaticIngot, "ifhyPrismaticArmor", "item.ifhyPrismaticArmor.bonus", "ifhyPrismaticHelmet");
        prismaticChestplate = alloyArmor(3356, 1, 5, 3, 5500, 16, 0.0D, prismaticIngot, "ifhyPrismaticArmor", "item.ifhyPrismaticArmor.bonus", "ifhyPrismaticChestplate");
        prismaticLeggings = alloyArmor(3357, 2, 4, 2, 5500, 16, 0.0D, prismaticIngot, "ifhyPrismaticArmor", "item.ifhyPrismaticArmor.bonus", "ifhyPrismaticLeggings");
        prismaticBoots = alloyArmor(3358, 3, 2, 1, 5500, 16, 0.0D, prismaticIngot, "ifhyPrismaticArmor", "item.ifhyPrismaticArmor.bonus", "ifhyPrismaticBoots");
        refinedPrismaHelmet = alloyArmor(3359, 0, 3, 3, 30000, 24, 0.02D, prismaticIngot, "ifhyRefinedPrismaArmor", "item.ifhyRefinedPrismaArmor.bonus", "ifhyRefinedPrismaHelmet");
        refinedPrismaChestplate = alloyArmor(3360, 1, 8, 5, 30000, 24, 0.02D, prismaticIngot, "ifhyRefinedPrismaArmor", "item.ifhyRefinedPrismaArmor.bonus", "ifhyRefinedPrismaChestplate");
        refinedPrismaLeggings = alloyArmor(3361, 2, 6, 4, 30000, 24, 0.02D, prismaticIngot, "ifhyRefinedPrismaArmor", "item.ifhyRefinedPrismaArmor.bonus", "ifhyRefinedPrismaLeggings");
        refinedPrismaBoots = alloyArmor(3362, 3, 3, 2, 30000, 24, 0.02D, prismaticIngot, "ifhyRefinedPrismaArmor", "item.ifhyRefinedPrismaArmor.bonus", "ifhyRefinedPrismaBoots");
        verdantHelmet = alloyArmor(3363, 0, 2, 1, 4000, 30, 0.0D, verdantIngot, "ifhyVerdantArmor", "item.ifhyVerdantArmor.bonus", "ifhyVerdantHelmet");
        verdantChestplate = alloyArmor(3364, 1, 5, 3, 4000, 30, 0.0D, verdantIngot, "ifhyVerdantArmor", "item.ifhyVerdantArmor.bonus", "ifhyVerdantChestplate");
        verdantLeggings = alloyArmor(3365, 2, 3, 2, 4000, 30, 0.0D, verdantIngot, "ifhyVerdantArmor", "item.ifhyVerdantArmor.bonus", "ifhyVerdantLeggings");
        verdantBoots = alloyArmor(3366, 3, 1, 1, 4000, 30, 0.0D, verdantIngot, "ifhyVerdantArmor", "item.ifhyVerdantArmor.bonus", "ifhyVerdantBoots");
        glassHelmet = glassArmor(3367, 0, 1, "ifhyGlassHelmet");
        glassChestplate = glassArmor(3368, 1, 2, "ifhyGlassChestplate");
        glassLeggings = glassArmor(3369, 2, 1, "ifhyGlassLeggings");
        glassBoots = glassArmor(3370, 3, 0, "ifhyGlassBoots");
        blackglassHelmet = netherArmor(3371, 0, 3, 9, 7000, 6, 0.08D, blackglassIngot, "ifhyBlackglassArmor", "item.ifhyBlackglassArmor.bonus", "ifhyBlackglassHelmet");
        blackglassChestplate = netherArmor(3372, 1, 8, 15, 7000, 6, 0.08D, blackglassIngot, "ifhyBlackglassArmor", "item.ifhyBlackglassArmor.bonus", "ifhyBlackglassChestplate");
        blackglassLeggings = netherArmor(3373, 2, 6, 12, 7000, 6, 0.08D, blackglassIngot, "ifhyBlackglassArmor", "item.ifhyBlackglassArmor.bonus", "ifhyBlackglassLeggings");
        blackglassBoots = netherArmor(3374, 3, 3, 7, 7000, 6, 0.08D, blackglassIngot, "ifhyBlackglassArmor", "item.ifhyBlackglassArmor.bonus", "ifhyBlackglassBoots");
        quartzglassHelmet = netherArmor(3375, 0, 2, 1, 2500, 14, 0.0D, quartzglassIngot, "ifhyQuartzglassArmor", "item.ifhyQuartzglassArmor.bonus", "ifhyQuartzglassHelmet");
        quartzglassChestplate = netherArmor(3376, 1, 4, 2, 2500, 14, 0.0D, quartzglassIngot, "ifhyQuartzglassArmor", "item.ifhyQuartzglassArmor.bonus", "ifhyQuartzglassChestplate");
        quartzglassLeggings = netherArmor(3377, 2, 3, 2, 2500, 14, 0.0D, quartzglassIngot, "ifhyQuartzglassArmor", "item.ifhyQuartzglassArmor.bonus", "ifhyQuartzglassLeggings");
        quartzglassBoots = netherArmor(3378, 3, 1, 1, 2500, 14, 0.0D, quartzglassIngot, "ifhyQuartzglassArmor", "item.ifhyQuartzglassArmor.bonus", "ifhyQuartzglassBoots");
        darkHelmet = netherArmor(3379, 0, 3, 2, 32000, 12, 0.06D, darkIngot, "ifhyDarkArmor", "item.ifhyDarkArmor.bonus", "ifhyDarkHelmet");
        darkChestplate = netherArmor(3380, 1, 9, 4, 32000, 12, 0.06D, darkIngot, "ifhyDarkArmor", "item.ifhyDarkArmor.bonus", "ifhyDarkChestplate");
        darkLeggings = netherArmor(3381, 2, 7, 3, 32000, 12, 0.06D, darkIngot, "ifhyDarkArmor", "item.ifhyDarkArmor.bonus", "ifhyDarkLeggings");
        darkBoots = netherArmor(3382, 3, 3, 2, 32000, 12, 0.06D, darkIngot, "ifhyDarkArmor", "item.ifhyDarkArmor.bonus", "ifhyDarkBoots");
        quicksilverHelmet = alloyArmor(3383, 0, 2, 0, 24000, 18, 0.0D, sealedQuicksilverIngot, "ifhyQuicksilverArmor", "item.ifhyQuicksilverArmor.bonus", "ifhyQuicksilverHelmet");
        quicksilverChestplate = alloyArmor(3384, 1, 5, 1, 24000, 18, 0.0D, sealedQuicksilverIngot, "ifhyQuicksilverArmor", "item.ifhyQuicksilverArmor.bonus", "ifhyQuicksilverChestplate");
        quicksilverLeggings = alloyArmor(3385, 2, 4, 1, 24000, 18, 0.0D, sealedQuicksilverIngot, "ifhyQuicksilverArmor", "item.ifhyQuicksilverArmor.bonus", "ifhyQuicksilverLeggings");
        quicksilverBoots = alloyArmor(3386, 3, 2, 0, 24000, 18, 0.0D, sealedQuicksilverIngot, "ifhyQuicksilverArmor", "item.ifhyQuicksilverArmor.bonus", "ifhyQuicksilverBoots");
        endstoneHelmet = alloyArmor(3387, 0, 3, 9, 20000, 6, 0.10D, endstoneIngot, "ifhyAnchorArmor", "item.ifhyAnchorArmor.bonus", "ifhyAnchorHelmet");
        endstoneChest = alloyArmor(3388, 1, 8, 15, 20000, 6, 0.10D, endstoneIngot, "ifhyAnchorArmor", "item.ifhyAnchorArmor.bonus", "ifhyAnchorChestplate");
        endstoneLeggings = alloyArmor(3389, 2, 6, 12, 20000, 6, 0.10D, endstoneIngot, "ifhyAnchorArmor", "item.ifhyAnchorArmor.bonus", "ifhyAnchorLeggings");
        endstoneBoots = alloyArmor(3390, 3, 3, 7, 20000, 6, 0.10D, endstoneIngot, "ifhyAnchorArmor", "item.ifhyAnchorArmor.bonus", "ifhyAnchorBoots");

        tungstenSword = new ItemAlloySword(3435, EnumToolMaterial.IRON, 3200, 4.5D, 14, tungstenIngot.itemID, tungstenPlate.itemID)
                .setTextureName("nightmare:ifhyTungstenSword").setUnlocalizedName("ifhyTungstenSword").setCreativeTab(CreativeTabs.tabCombat);
        verdantPickaxe = new ItemAlloyPickaxe(3436, EnumToolMaterial.IRON, 4000, 4, 0.76F, 30, verdantIngot.itemID, verdantPlate.itemID)
                .setTextureName("nightmare:ifhyVerdantPickaxe").setUnlocalizedName("ifhyVerdantPickaxe").setCreativeTab(CreativeTabs.tabTools);
        verdantSword = new ItemAlloySword(3437, EnumToolMaterial.EMERALD, 4000, 5.0D, 30, verdantIngot.itemID, verdantPlate.itemID)
                .setTextureName("nightmare:ifhyVerdantSword").setUnlocalizedName("ifhyVerdantSword").setCreativeTab(CreativeTabs.tabCombat);
        blackglassSword = new ItemAlloySword(3438, EnumToolMaterial.EMERALD, 7000, 5.5D, 6, blackglassIngot.itemID, blackglassPlate.itemID)
                .setTextureName("nightmare:ifhyBlackglassSword").setUnlocalizedName("ifhyBlackglassSword").setCreativeTab(CreativeTabs.tabCombat);
        blackglassScythe = new ItemAlloyScythe(3439, 5F, 7000)
                .setTextureName("nightmare:ifhyBlackglassScythe").setUnlocalizedName("ifhyBlackglassScythe").setCreativeTab(CreativeTabs.tabCombat);
        blackglassKnife = (ItemKnife) new ItemKnife(3440, 48, ItemKnife.TIER_DIAMOND, 7000).setDamageVsEntity(5)
                .setTextureName("nightmare:ifhyBlackglassKnife").setUnlocalizedName("ifhyBlackglassKnife");
        coresteelSword = new ItemAlloySword(3441, EnumToolMaterial.EMERALD, 18000, 6, 10, coresteelIngot.itemID, coresteelPlate.itemID)
                .setTextureName("nightmare:ifhyCoresteelSword").setUnlocalizedName("ifhyCoresteelSword").setCreativeTab(CreativeTabs.tabCombat);
        coresteelPickaxe = new ItemAlloyPickaxe(3442, EnumToolMaterial.EMERALD, 18000, 5, 1.0F, 10, coresteelIngot.itemID, coresteelPlate.itemID)
                .setTextureName("nightmare:ifhyCoresteelPickaxe").setUnlocalizedName("ifhyCoresteelPickaxe").setCreativeTab(CreativeTabs.tabTools);
        coresteelAxe = new ItemAlloyAxe(3443, 18000, 5, 1.0F, 10, coresteelIngot.itemID, coresteelPlate.itemID)
                .setTextureName("nightmare:ifhyCoresteelAxe").setUnlocalizedName("ifhyCoresteelAxe").setCreativeTab(CreativeTabs.tabTools);
        coresteelShovel = new ItemAlloyShovel(3444, 18000, 4, 1.0F, 10, coresteelIngot.itemID, coresteelPlate.itemID)
                .setTextureName("nightmare:ifhyCoresteelShovel").setUnlocalizedName("ifhyCoresteelShovel").setCreativeTab(CreativeTabs.tabTools);
        deadzoneSword = new ItemAlloySword(3445, EnumToolMaterial.EMERALD, 42000, 7.5D, 8, deadzoneAlloyIngot.itemID, deadzoneAlloyPlate.itemID)
                .setTextureName("nightmare:ifhyDeadzoneSword").setUnlocalizedName("ifhyDeadzoneSword").setCreativeTab(CreativeTabs.tabCombat);
        deadzoneScythe = new ItemAlloyScythe(3446, 6.0F, 42000)
                .setTextureName("nightmare:ifhyDeadzoneScythe").setUnlocalizedName("ifhyDeadzoneScythe").setCreativeTab(CreativeTabs.tabCombat);
        quicksilverPickaxe = new ItemAlloyPickaxe(3447, EnumToolMaterial.EMERALD, 24000, 4, 2.0F, 18, sealedQuicksilverIngot.itemID, sealedQuicksilverPlate.itemID)
                .setTextureName("nightmare:ifhyQuicksilverPickaxe").setUnlocalizedName("ifhyQuicksilverPickaxe").setCreativeTab(CreativeTabs.tabTools);
        quicksilverShovel = new ItemAlloyShovel(3448, 24000, 5, 2.0F, 18, sealedQuicksilverIngot.itemID, sealedQuicksilverPlate.itemID)
                .setTextureName("nightmare:ifhyQuicksilverShovel").setUnlocalizedName("ifhyQuicksilverShovel").setCreativeTab(CreativeTabs.tabTools);
        quicksilverAxe = new ItemAlloyAxe(3449, 24000, 6, 2.0F, 18, sealedQuicksilverIngot.itemID, sealedQuicksilverPlate.itemID)
                .setTextureName("nightmare:ifhyQuicksilverAxe").setUnlocalizedName("ifhyQuicksilverAxe").setCreativeTab(CreativeTabs.tabTools);
        endstoneSword = new ItemAlloySword(3450, EnumToolMaterial.EMERALD, 20000, 8.0D, 6, endstoneIngot.itemID, endstonePlate.itemID)
                .setTextureName("nightmare:ifhyEndstoneSword").setUnlocalizedName("ifhyEndstoneSword").setCreativeTab(CreativeTabs.tabCombat);
        endstoneKnife = (ItemKnife) new ItemKnife(3451, 32, ItemKnife.TIER_DIAMOND, 20000).setDamageVsEntity(6)
                .setTextureName("nightmare:ifhyEndstoneKnife").setUnlocalizedName("ifhyEndstoneKnife");

        nickelFishingPole = (ItemUpgradeableFishingRod) new ItemUpgradeableFishingRod(3469, 3470, false, 250)
                .setTextureName("nightmare:ifhyNickelFishingRod").setUnlocalizedName("ifhyNickelFishingRod").setCreativeTab(CreativeTabs.tabTools);
        nickelFishingPoleBaited = (ItemUpgradeableFishingRod) new ItemUpgradeableFishingRod(3470, 3469, true, 250)
                .setTextureName("nightmare:ifhyNickelFishingRodBaited").setUnlocalizedName("ifhyNickelFishingRodBaited").setCreativeTab(null);
        ironFishingPoleBaited = (ItemUpgradeableFishingRod) new ItemUpgradeableFishingRod(3405, 2352, true, 250)
                .setTextureName("nightmare:ifhyIronFishingRodBaited").setUnlocalizedName("ifhyIronFishingRodBaited");
        diamondFishingPole = (ItemUpgradeableFishingRod) new ItemUpgradeableFishingRod(3406, 3407, false, 768)
                .setTextureName("nightmare:ifhyDiamondFishingRod").setUnlocalizedName("ifhyDiamondFishingRod").setCreativeTab(CreativeTabs.tabTools);
        diamondFishingPoleBaited = (ItemUpgradeableFishingRod) new ItemUpgradeableFishingRod(3407, 3406, true, 768)
                .setTextureName("nightmare:ifhyDiamondFishingRodBaited").setUnlocalizedName("ifhyDiamondFishingRodBaited");
        steelFishingPole = (ItemUpgradeableFishingRod) new ItemUpgradeableFishingRod(3408, 3409, false, 1024)
                .setTextureName("nightmare:ifhySteelFishingRod").setUnlocalizedName("ifhySteelFishingRod").setCreativeTab(CreativeTabs.tabTools);
        steelFishingPoleBaited = (ItemUpgradeableFishingRod) new ItemUpgradeableFishingRod(3409, 3408, true, 1024)
                .setTextureName("nightmare:ifhySteelFishingRodBaited").setUnlocalizedName("ifhySteelFishingRodBaited");
        fishingBellUpgrade = material(3410, "ifhyFishingBellUpgrade");
        fishingLureUpgrade = material(3411, "ifhyFishingLureUpgrade");
        fishingAutoReelUpgrade = material(3412, "ifhyFishingAutoReelUpgrade");
        rareFishLureUpgrade = material(3413, "ifhyRareFishLureUpgrade");
        fishingEssence = material(3414, "ifhyFishingEssence");
        signalAnvilUpgrade = new ItemAnvilUpgrade(3500, AutoAnvilUpgrade.SIGNAL);
        bloodAnvilUpgrade = new ItemAnvilUpgrade(3501, AutoAnvilUpgrade.BLOOD);
        deadzoneAnvilUpgrade = new ItemAnvilUpgrade(3502, AutoAnvilUpgrade.DEADZONE);
        phaseAnvilUpgrade = new ItemAnvilUpgrade(3503, AutoAnvilUpgrade.PHASE);

        limitedRecallPotion = new ItemLimitedRecallPotion(3418);
        stoneLeafRake = new ItemLeafRake(3415, EnumToolMaterial.STONE, 50, 0.4F, 0.08F, 1).setTextureName("nightmare:ifhyStoneRake").setUnlocalizedName("ifhyLeafRake").setCreativeTab(CreativeTabs.tabTools);
        ironLeafRake = new ItemLeafRake(3416, EnumToolMaterial.IRON, 250, 0.7F, 0.15F, 2).setTextureName("nightmare:ifhyIronRake").setUnlocalizedName("ifhyIronLeafRake").setCreativeTab(CreativeTabs.tabTools);
        diamondLeafRake = new ItemLeafRake(3417, EnumToolMaterial.EMERALD, 768, 1.0F, 0.50F, 3).setTextureName("nightmare:ifhyDiamondRake").setUnlocalizedName("ifhyDiamondLeafRake").setCreativeTab(CreativeTabs.tabTools);
    }

    public static Item treeBark(int id, String name, int wood) {
        Item bark = material(id, name);
        bark.setBuoyant();
        bark.setfurnaceburntime(api.crafting.FurnaceBurnTime.KINDLING);
        switch (wood) {
            case 1 -> BTWTags.highTanninBarks.add(bark);
            case 2 -> BTWTags.lowTanninBarks.add(bark);
            case 3 -> BTWTags.veryHighTanninBarks.add(bark);
            default -> BTWTags.mediumTanninBarks.add(bark);
        }
        return bark;
    }

    private static Item material(int id, String name) {
        return new NMItem(id).setTextureName(NMFields.modID + ":" + name).setUnlocalizedName(name).setCreativeTab(CreativeTabs.tabMaterials);
    }

    private static Item netherMaterial(int id, String name) {
        return new NetherItem(id).setTextureName(NMFields.modID + ":" + name).setUnlocalizedName(name).setCreativeTab(CreativeTabs.tabMaterials);
    }

    private static ItemAlloyArmor alloyArmor(int id, int armorType, int protection, int weight, int maxUses, int enchantability, double knockbackResistance, Item repairItem, String wornTexture, String bonusKey, String name) {
        return (ItemAlloyArmor)new ItemAlloyArmor(id, armorType, protection, weight, maxUses, enchantability, knockbackResistance, repairItem.itemID, wornTexture, bonusKey).setTextureName("nightmare:" + name).setUnlocalizedName(name);
    }
    private static ItemAlloyArmor alloyArmor(int id, int armorType, int protection, int weight, int maxUses, int enchantability, double knockbackResistance, Item repairItem, String wornTexture, String name) {
        return (ItemAlloyArmor)new ItemAlloyArmor(id, armorType, protection, weight, maxUses, enchantability,
                knockbackResistance, repairItem.itemID, wornTexture, null)
                .setTextureName("nightmare:" + name).setUnlocalizedName(name);
    }

    private static ItemCarbonIronArmor carbonIronArmor(int id, int armorType, int protection, int weight, int maxUses, int enchantability, double knockbackResistance, Item repairItem, String wornTexture, String bonusKey, String name) {
        return (ItemCarbonIronArmor)new ItemCarbonIronArmor(id, armorType, protection, weight, maxUses,
                enchantability, knockbackResistance, repairItem.itemID, wornTexture, bonusKey)
                .setTextureName("nightmare:" + name).setUnlocalizedName(name);
    }

    private static ItemHeatResistantArmor heatArmor(int id, int armorType, int protection, int weight, int maxUses, String name) {
        return (ItemHeatResistantArmor)new ItemHeatResistantArmor(id, armorType, protection, weight, maxUses,
                10, 0.0D, nickelPlate.itemID, "ifhyHeatResistantArmor",
                "item.ifhyHeatResistantArmor.bonus", 0.12F)
                .setTextureName("nightmare:" + name).setUnlocalizedName(name);
    }

    private static ItemNetherAlloyArmor netherArmor(int id, int armorType, int protection, int weight,
                                                     int maxUses, int enchantability, double knockbackResistance,
                                                     Item repairItem, String wornTexture, String bonusKey, String name) {
        return (ItemNetherAlloyArmor)new ItemNetherAlloyArmor(id, armorType, protection, weight, maxUses,
                enchantability, knockbackResistance, repairItem.itemID, wornTexture, bonusKey)
                .setTextureName("nightmare:" + name).setUnlocalizedName(name);
    }

    private static ItemCoresteelArmor coresteelArmor(int id, int armorType, int protection, int weight,
                                                      int maxUses, int heatCapacity, String name) {
        return (ItemCoresteelArmor)new ItemCoresteelArmor(id, armorType, protection, weight, maxUses,
                7, 0.055D, coresteelIngot.itemID, "ifhyCoresteelArmor",
                "item.ifhyCoresteelArmor.bonus", heatCapacity)
                .setTextureName("nightmare:" + name).setUnlocalizedName(name);
    }

    private static ItemChargedArmor chargedArmor(int id, int armorType, int protection, int weight, int maxUses,
                                                  Item repairItem, String wornTexture, String bonusKey, String name) {
        return (ItemChargedArmor)new ItemChargedArmor(id, armorType, protection, weight, maxUses, 12, 0.0D,
                repairItem.itemID, wornTexture, bonusKey, 4000)
                .setTextureName("nightmare:" + name).setUnlocalizedName(name);
    }

    private static ItemGlassArmor glassArmor(int id, int armorType, int protection, String name) {
        return (ItemGlassArmor)new ItemGlassArmor(id, armorType, protection, 0, 75, 8, 0.0D,
                Block.glass.blockID, "ifhyGlassArmor", "item.ifhyGlassArmor.bonus")
                .setTextureName("nightmare:" + name).setUnlocalizedName(name);
    }

    private static ItemHeatResistantArmor sunArmorPiece(int id, int armorType, int protection, int weight,
                                                         String name) {
        return (ItemHeatResistantArmor)new ItemHeatResistantArmor(id, armorType, protection, weight, 40000,
                10, 0.05D, deadzoneAlloyIngot.itemID, "ifhySunArmor", "item.ifhySunArmor.bonus", 0.15F)
                .setTextureName("nightmare:" + name).setUnlocalizedName(name);
    }

    private static FoodItem createRawFish(int id, String name) {
        return (FoodItem) new NMFoodItem(id, 1, 0.1f, false, name, true)
                .setStandardFoodPoisoningEffect()
                .setIconName(("nightmare:" + name))
                .setCreativeTab(CreativeTabs.tabFood);
    }

    public static Item[] getRawFish() {
        return rawFish.clone();
    }
    private static void doNightmareModeItems() {
        rpg = (ItemRPG) (new ItemRPG(2309)).setTextureName("nightmare:nmRPG");
        rifle = (ItemAR) (new ItemAR(2310)).setTextureName("nightmare:nmRifle");
        bandage = (ItemBandage) (new ItemBandage(2311, 0, 0f, false)).setTextureName("nightmare:nmBandage");
        ironKnittingNeedles = (ItemIronKnittingNeedles) (new ItemIronKnittingNeedles(2312)).setTextureName("nightmare:nmNeedles");
        witchLocator = (ItemStructureLocator) (new ItemStructureLocator(2314, true, 0x84bdb8)).setTextureName("nightmare:nmWitchDust").setUnlocalizedName("nmItemWitchLocator");

        bloodOrb = (ItemBloodOrb) (new ItemBloodOrb(2315)).setTextureName("nightmare:nmBloodOrb");
        bloodPickaxe = (ItemBloodPickaxe) (new ItemBloodPickaxe(2316, EnumToolMaterial.EMERALD, BLOOD_MOON_DURABILITY)).setTextureName("nightmare:nmBloodPickaxe");
        bloodAxe = (ItemBloodAxe) (new ItemBloodAxe(2317, EnumToolMaterial.EMERALD, BLOOD_MOON_DURABILITY)).setTextureName("nightmare:nmBloodAxe");
        bloodShovel = (ItemBloodShovel) (new ItemBloodShovel(2318, EnumToolMaterial.EMERALD, BLOOD_MOON_DURABILITY)).setTextureName("nightmare:nmBloodShovel");
        bloodHoe = (ItemBloodHoe) (new ItemBloodHoe(2319, EnumToolMaterial.EMERALD, BLOOD_MOON_DURABILITY)).setTextureName("nightmare:nmBloodHoe");
        bloodSword = (ItemBloodSword) (new ItemBloodSword(2320, EnumToolMaterial.EMERALD, BLOOD_MOON_DURABILITY)).setTextureName("nightmare:nmBloodSword");

        bloodHelmet = (ItemBloodArmor) (new ItemBloodArmor(2321, EnumArmorMaterial.IRON, 0, 2, BLOOD_MOON_DURABILITY, 0.05d)).setTextureName("nightmare:nmBloodHelmet").setUnlocalizedName("nmBloodHelmet");
        bloodChestplate = (ItemBloodArmor) (new ItemBloodArmor(2322, EnumArmorMaterial.DIAMOND, 1, 4, BLOOD_MOON_DURABILITY, 0.05d)).setTextureName("nightmare:nmBloodChestplate").setUnlocalizedName("nmBloodChestplate");
        bloodLeggings = (ItemBloodArmor) (new ItemBloodArmor(2323, EnumArmorMaterial.IRON, 2, 3, BLOOD_MOON_DURABILITY, 0.05d)).setTextureName("nightmare:nmBloodLeggings").setUnlocalizedName("nmBloodLeggings");
        bloodBoots = (ItemBloodArmor) (new ItemBloodArmor(2324, EnumArmorMaterial.IRON, 3, 1, BLOOD_MOON_DURABILITY, 0d)).setTextureName("nightmare:nmBloodBoots").setUnlocalizedName("nmBloodBoots");

        bloodIngot = (new NMItem(2325)).setTextureName("nightmare:nmBloodIngot").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmBloodIngot");

        darksunFragment = (new NMItem(2326)).setTextureName("nightmare:nmDarksunFragment").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmDarksunFragment");

        magicFeather = (new NMItem(2327)).setIndestructible().setTextureName("nightmare:nmMagicFeather").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmMagicFeather");
        bloodMilk = (NMItemBucketMilk) (new NMItemBucketMilk(2328)).setTextureName("nightmare:nmBloodMilk").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmBloodMilk");
        creeperChop = (NMFoodItem) (new NMFoodItem(2329, 6, 0.25f, false, "nmCreeperChop", false)).setTextureName("nightmare:nmCreeperChop").setCreativeTab(CreativeTabs.tabFood);
        voidSack = (new NMItem(2330)).setTextureName("nightmare:nmVoidSack").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmVoidSack");
        voidMembrane = (new NMItem(2331)).setTextureName("nightmare:nmVoidMembrane").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmVoidMembrane");
        charredFlesh = (NMRottenFleshItem) (new NMRottenFleshItem(2332)).setMaxStackSize(64).setTextureName("nightmare:nmCharredFlesh").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmCharredFlesh");
        spiderFangs = (new NMItem(2333)).setTextureName("nightmare:nmSpiderFangs").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmSpiderFangs");
        fireRod = (new NMItem(2334)).setTextureName("nightmare:nmHellFireRod").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmHellFireRod");
        waterRod = (new NMItem(2335)).setTextureName("nightmare:nmWaterRod").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmWaterRod");
        sulfur = (new NMItem(2336)).setTextureName("nightmare:nmSulfur").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmSulfur");
        creeperTear = (new NMItem(2337)).setTextureName("nightmare:nmCreeperTear").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmCreeperTear");
        silverLump = (new NMItem(2338)).setTextureName("nightmare:nmSilverLump").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmSilverLump");
        witheredBone = (new NMItem(2339)).setTextureName("nightmare:nmWitheredBone").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmWitheredBone");
        decayedFlesh = (NMRottenFleshItem) (new NMRottenFleshItem(2340)).setMaxStackSize(64).setTextureName("nightmare:nmDecayedFlesh").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmDecayedFlesh");
        ghastTentacle = (new NMItem(2341)).setTextureName("nightmare:nmGhastTentacle").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmGhastTentacle");
        elementalRod = (new NMItem(2342)).setTextureName("nightmare:nmElementalRod").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmElementalRod");
        shadowRod = (new NMItem(2343)).setTextureName("nightmare:nmShadowRod").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmShadowRod");
        speedCoil = (new NMItem(2344)).setTextureName("nightmare:nmSpeedCoil").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmSpeedCoil");
        starOfTheBloodGod = (NMBloodStarItem) new NMBloodStarItem(2345).setMaxStackSize(1).setTextureName("nightmare:nmStarOfTheBloodGod").setCreativeTab(CreativeTabs.tabMaterials).setUnlocalizedName("nmStarOfTheBloodGod");

        calamari = (NMFoodItem) new NMFoodItem(2346, 2, 0f, true, "nmCalamari", true).setStandardFoodPoisoningEffect().setTextureName("nightmare:nmCalamari").setCreativeTab(CreativeTabs.tabFood);
        calamariRoast = (NMFoodItem) new NMFoodItem(2347, 5, 0.25f, true, "nmCalamariRoast", true).setTextureName("nightmare:nmCalamariRoast").setCreativeTab(CreativeTabs.tabFood);
        friedCalamari = (NMFoodItem) new NMFoodItem(2348, 9, 0.5f, true, "nmFriedCalamari", true).setTextureName("nightmare:nmFriedCalamari").setCreativeTab(CreativeTabs.tabFood);

        steelBunch = new NMItem(2349).setTextureName("nightmare:nmSteelBunch").setUnlocalizedName("nmSteelBunch").setCreativeTab(CreativeTabs.tabMaterials);
        eclipseBow = (ItemEclipseBow) new ItemEclipseBow(2350).setCreativeTab(CreativeTabs.tabCombat);
        magicArrow = (ItemMagicArrow) new ItemMagicArrow(2351).setTextureName("nightmare:nmMagicArrow").setUnlocalizedName("nmMagicArrow").setCreativeTab(CreativeTabs.tabCombat);
        ironFishingPole = (ItemUpgradeableFishingRod) new ItemUpgradeableFishingRod(2352, 3405, false, 250)
                .setTextureName("nightmare:ifhyIronFishingRod").setUnlocalizedName("ifhyIronFishingRod").setCreativeTab(CreativeTabs.tabTools);

        dungApple = (NMFoodItem) new NMFoodItem(2353, 2, 0.25f, false, "nmDungApple", false).setPotionEffect(Potion.poison.id, 1, 128, 1.0f).setTextureName("nightmare:nmDungApple").setCreativeTab(CreativeTabs.tabFood);
        creeperBallSoup = (NMFoodItem) new NMFoodItem(2354, 6, 1f, false, "nmOysterSoup", false).setPotionEffect(Potion.regeneration.id, 10, 4, 1.0f).setTextureName("nightmare:nmOysterSoup").hideFromEMI();

        templeLocator = (ItemStructureLocator) (new ItemStructureLocator(2355, false, 0xFFFF00)).setTextureName("nightmare:nmTempleDust").setUnlocalizedName("nmTempleDust");


        obsidianShard = new NMItem(2356).setTextureName("nightmare:nmObsidianShard").setUnlocalizedName("nmObsidianShard").setCreativeTab(CreativeTabs.tabMaterials);

        // this code is done in ItemMixin to replace horse armor
    //        ironHorseArmorAdvanced      = new ItemAdvancedHorseArmor(2357, ItemAdvancedHorseArmor.ArmorTier.IRON).setUnlocalizedName("nmHorseArmorIron").setTextureName("nmHorseArmorIron");
    //        goldHorseArmorAdvanced      = new ItemAdvancedHorseArmor(2358, ItemAdvancedHorseArmor.ArmorTier.GOLD).setUnlocalizedName("nmHorseArmorGold").setTextureName("nmHorseArmorGold");
    //        diamondHorseArmorAdvanced   = new ItemAdvancedHorseArmor(2359, ItemAdvancedHorseArmor.ArmorTier.DIAMOND).setUnlocalizedName("nmHorseArmorDiamond").setTextureName("nmHorseArmorDiamond");

        refinedDiamondIngot = new NMItem(2360).setTextureName("nightmare:nmRefinedDiamondIngot").setUnlocalizedName("nmRefinedDiamondIngot").setCreativeTab(CreativeTabs.tabMaterials);

        lightningBolt = new ItemLightningBolt(2361).setTextureName("nightmare:nmLightning").setUnlocalizedName("nmLightning").setCreativeTab(CreativeTabs.tabMisc);

        villagerOrb = new ItemVillagerOrb(2362).setUnlocalizedName("nmVillagerOrb");

        refinedElement = new NMItem(2363).setTextureName("nightmare:refinedElement").setUnlocalizedName("nmRefinedElement").setCreativeTab(CreativeTabs.tabMaterials).hideFromEMI();

        witherSoul = new NMItem(2364).setIndestructible().setTextureName("nightmare:nmWitherSoul").setUnlocalizedName("nmWitherSoul").setCreativeTab(CreativeTabs.tabMaterials);

        honeyBall = new NMItem(2365).setTextureName("nightmare:nmHoneyBall").setUnlocalizedName("nmHoneyBall").setCreativeTab(CreativeTabs.tabMaterials);

        lifeFruit = new ItemLifeFruit(2366, "nmLifeFruit").setTextureName("nightmare:nmLifeFruit").setCreativeTab(CreativeTabs.tabFood);

        honeyMelon = new ItemLifeFruit(2367, "nmHoneyMelon").setTextureName("nightmare:nmHoneyMelon").setCreativeTab(CreativeTabs.tabFood);

        awakenedStar = new NMBloodStarItem(2368).setTextureName("nightmare:nmAwakenedStar").setUnlocalizedName("nmAwakenedStar").setCreativeTab(CreativeTabs.tabMaterials);

        hellGem = new NMItem(2369).setIndestructible().setTextureName("nightmare:nmHellGem").setUnlocalizedName("nmHellGem").setCreativeTab(CreativeTabs.tabMaterials);





        ACHIEVEMENT_SPECIAL_SNOWBALL = new NMItem(2400).setTextureName("nightmare:nmAchievementSpecialSnowball").hideFromEMI();
        ACHIEVEMENT_SPECIAL_HARDMODE = new NMItem(2405).setTextureName("nightmare:nmAchievementHardmode").hideFromEMI();
        ACHIEVEMENT_SPECIAL_BLOODMOON = new NMItem(2406).setTextureName("nightmare:nmAchievementBloodMoon").hideFromEMI();
        ACHIEVEMENT_SPECIAL_BLOODMOON_WITHER = new NMItem(2409).setTextureName("nightmare:nmAchievementBloodMoonWither").hideFromEMI();
        ACHIEVEMENT_SPECIAL_ECLIPSE = new NMItem(2410).setTextureName("nightmare:nmAchievementEclipse").hideFromEMI();
        ACHIEVEMENT_SPECIAL_MERCHANT = new NMItem(2411).setTextureName("nightmare:nmAchievementMerchant").hideFromEMI();
        ACHIEVEMENT_SPECIAL_CHICKEN = new NMItem(2412).setTextureName("nightmare:nmAchievementChicken").hideFromEMI();
        ACHIEVEMENT_SPECIAL_DIAMOND = new NMItem(2413).setTextureName("nightmare:nmAchievementDiamond").hideFromEMI();
        ACHIEVEMENT_SPECIAL_SKULL = new NMItem(2415).setTextureName("nightmare:nmAchievementBloodSkull").hideFromEMI();
        ACHIEVEMENT_SPECIAL_ARROW_TRIPLE = new NMItem(2416).setTextureName("nightmare:nmAchievementTripleArrow").hideFromEMI();
        ACHIEVEMENT_SPECIAL_ARROW_RED = new NMItem(2417).setTextureName("nightmare:nmAchievementArrowRed").hideFromEMI();
        ACHIEVEMENT_SPECIAL_TRIPLE_TEAR = new NMItem(2418).setTextureName("nightmare:nmAchievementTripleTear").hideFromEMI();
        ACHIEVEMENT_SPECIAL_BLOOD_ZOMBIE = new NMItem(2419).setTextureName("nightmare:nmAchievementBloodZombie").hideFromEMI();
    }

    static {
        nickelHorseArmor = (ItemAlloyHorseArmor) new ItemAlloyHorseArmor(3420, ItemAlloyHorseArmor.Material.NICKEL)
                .setUnlocalizedName("nmNickelHorseArmor");
        carbonIronHorseArmor = (ItemAlloyHorseArmor) new ItemAlloyHorseArmor(3421, ItemAlloyHorseArmor.Material.CARBON_IRON)
                .setUnlocalizedName("nmCarbonIronHorseArmor");
        reinforcedIronHorseArmor = (ItemAlloyHorseArmor) new ItemAlloyHorseArmor(3422, ItemAlloyHorseArmor.Material.REINFORCED_IRON)
                .setUnlocalizedName("nmReinforcedIronHorseArmor");
        tungstenHorseArmor = (ItemAlloyHorseArmor) new ItemAlloyHorseArmor(3423, ItemAlloyHorseArmor.Material.TUNGSTEN)
                .setUnlocalizedName("nmTungstenHorseArmor");
        quartzglassHorseArmor = (ItemAlloyHorseArmor) new ItemAlloyHorseArmor(3424, ItemAlloyHorseArmor.Material.QUARTZGLASS)
                .setUnlocalizedName("nmQuartzglassHorseArmor");
        verdantHorseArmor = (ItemAlloyHorseArmor) new ItemAlloyHorseArmor(3425, ItemAlloyHorseArmor.Material.VERDANT)
                .setUnlocalizedName("nmVerdantHorseArmor");
        blackglassHorseArmor = (ItemAlloyHorseArmor) new ItemAlloyHorseArmor(3426, ItemAlloyHorseArmor.Material.BLACKGLASS)
                .setUnlocalizedName("nmBlackglassHorseArmor");
        coresteelHorseArmor = (ItemAlloyHorseArmor) new ItemAlloyHorseArmor(3427, ItemAlloyHorseArmor.Material.CORESTEEL)
                .setUnlocalizedName("nmCoresteelHorseArmor");
        deadzoneAlloyHorseArmor = (ItemAlloyHorseArmor) new ItemAlloyHorseArmor(3428, ItemAlloyHorseArmor.Material.DEADZONE_ALLOY)
                .setUnlocalizedName("nmDeadzoneAlloyHorseArmor");
        signalAlloyHorseArmor = (ItemAlloyHorseArmor) new ItemAlloyHorseArmor(3429, ItemAlloyHorseArmor.Material.SIGNAL_ALLOY)
                .setUnlocalizedName("nmSignalAlloyHorseArmor");
        azureCeramicHorseArmor = (ItemAlloyHorseArmor) new ItemAlloyHorseArmor(3430, ItemAlloyHorseArmor.Material.AZURE_CERAMIC)
                .setUnlocalizedName("nmAzureCeramicHorseArmor");
        prismaticHorseArmor = (ItemAlloyHorseArmor) new ItemAlloyHorseArmor(3431, ItemAlloyHorseArmor.Material.PRISMATIC)
                .setUnlocalizedName("nmPrismaticHorseArmor");
        phaseSteelHorseArmor = (ItemAlloyHorseArmor) new ItemAlloyHorseArmor(3432, ItemAlloyHorseArmor.Material.PHASE_STEEL)
                .setUnlocalizedName("nmPhaseSteelHorseArmor");
        sealedQuicksilverHorseArmor = (ItemAlloyHorseArmor) new ItemAlloyHorseArmor(3433, ItemAlloyHorseArmor.Material.SEALED_QUICKSILVER)
                .setUnlocalizedName("nmSealedQuicksilverHorseArmor");
        endstoneHorseArmor = (ItemAlloyHorseArmor) new ItemAlloyHorseArmor(3434, ItemAlloyHorseArmor.Material.ENDSTONE)
                .setUnlocalizedName("nmEndstoneHorseArmor");
    }

    public static void runItemInit(){
        JourneyAlloys.registerEquipment();
    }





    public static void hideItems(){
        lightningBolt.hideFromEMI().setCreativeTab(null);
        refinedElement.hideFromEMI().setCreativeTab(null);
        honeyBall.hideFromEMI().setCreativeTab(null);
        honeyMelon.hideFromEMI().setCreativeTab(null);
        lifeFruit.hideFromEMI().setCreativeTab(null);
        awakenedStar.hideFromEMI().setCreativeTab(null);
    }

    public static void addItemsToTags(){
        // adds all the NM items to their respective tag. mostly food

        BTWTags.foods.add(calamari);
        BTWTags.foods.add(calamariRoast);
        BTWTags.foods.add(friedCalamari);
        BTWTags.foods.add(creeperChop);
        BTWTags.foods.add(dungApple);
        BTWTags.foods.add(creeperBallSoup);
        BTWTags.foods.add(mash);
        BTWTags.foods.add(dandelionMush);
        BTWTags.foods.add(mushroomSkewer);
        BTWTags.foods.add(mushroomOysters);
        BTWTags.foods.add(charredBrownMushroom);
        BTWTags.foods.add(lavafishMushroomSkewer);
        BTWTags.lowQualityAxes.addIgnoringMeta(flintAxe);
        BTWTags.highQualityAxes.addIgnoringMeta(bloodAxe, enderAxe, coresteelAxe, quicksilverAxe, tungstenAxe);
        JourneyAlloys.addToTags();
    }

}
