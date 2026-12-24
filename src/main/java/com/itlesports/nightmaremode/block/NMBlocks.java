package com.itlesports.nightmaremode.block;

import api.block.blocks.MouldingAndDecorativeWallBlock;
import api.item.items.PlaceAsBlockItem;
import com.itlesports.nightmaremode.item.items.ItemStation;
import btw.block.BTWBlocks;
import btw.community.nightmaremode.NightmareMode;
import com.itlesports.nightmaremode.block.blocks.*;
import com.itlesports.nightmaremode.block.blocks.templates.BlockCustomLog;
import com.itlesports.nightmaremode.block.blocks.templates.BlockMetaMultiTextured;
import com.itlesports.nightmaremode.block.blocks.templates.NMBlock;
import com.itlesports.nightmaremode.block.blocks.templates.NMBlockGroundLayer;
import com.itlesports.nightmaremode.item.JourneyAlloys;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.itemblock.NMNetherItemBlock;
import com.itlesports.nightmaremode.item.itemblock.NMNetherItemBlockMeta;
import com.itlesports.nightmaremode.item.items.ItemVillagerContainer;
import com.itlesports.nightmaremode.item.items.ItemLateGameMaterial;
import com.itlesports.nightmaremode.item.itemblock.ItemBlockTallFlower;
import com.itlesports.nightmaremode.item.itemblock.NMItemBlock;
import com.itlesports.nightmaremode.item.itemblock.ItemBlockColoredChest;
import com.itlesports.nightmaremode.item.itemblock.NMItemBlockMeta;
import com.itlesports.nightmaremode.item.itemblock.ItemBlockTerrainExtractor;
import com.itlesports.nightmaremode.item.itemblock.ItemBlockPhasePortalFrame;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.src.*;

public class NMBlocks {
    public static BlockRainBarrel woodenRainBarrel, stoneRainBarrel, ironRainBarrel;
    public static Block platinumBlock;
    public static Block placedNetherBrick;
    public static Block steelOre;
    public static Block bloodBones;
    public static Block bloodBonesUpgraded;
    public static Block cryingObsidian;
    public static Block specialObsidian;
    public static BlockUnderworldPortal underworldPortal;
    public static BlockBloodChest bloodChest;
    public static BlockSteelLocker steelLocker;
    public static BlockSteelFrame steelFrame;
    public static BlockRoad blockRoad;
    public static BlockRoad blockAsphalt;
    public static BlockCustomLadder stoneLadder;
    public static BlockCustomLadder ironLadder;

    public static Block hellforge;
    public static Block tungstenForge;
    public static CustomBasketBlock customWickerBasket;

    public static BlockAsphaltCarpet asphaltLayer;
    public static BlockBloodSaw bloodSaw;
    public static BlockVillagerBase villagerBlock;

    public static Block underrock;
    public static Block understoneSmooth;
    public static Block underCobble;
    public static BlockUnderGrass underGrass;

    public static Block yellowFlowerRoots;
    public static Block plantMatter;
    public static Block disenchantmentTable;
    public static Block portalCore;
    public static Block honeyCover;

    // -------------------------------------------------------------------------
    // Underworld grass / dirt  (Material.grass)
    // -------------------------------------------------------------------------

    public static BlockMetaMultiTextured underFlowerDirts;
    public static final int META_UNDER_DIRT   = 0;
    public static final int META_FLOWER_GRASS = 1;
    public static final int META_FLOWER_DIRT  = 2;

    // -------------------------------------------------------------------------
    // Mushroom structure blocks (Material.rock, indestructible)
    // -------------------------------------------------------------------------

    public static BlockMetaMultiTextured mushBlocks;
    public static final int META_MUSH_STEM                 = 0;
    public static final int META_MUSH_FLOOR_PARTIAL_YELLOW = 1;
    public static final int META_MUSH_PURPLE               = 2;
    public static final int META_MUSH_TOP_FLOOR_YELLOW     = 3;
    public static final int META_MUSH_FLOOR_YELLOW         = 4;
    public static final int META_MUSH_WALL_YELLOW          = 5;
    public static final int META_MUSH_FLOOR_PARTIAL_PURPLE = 6;
    public static final int META_MUSH_WALL_PURPLE          = 7;
    public static final int META_MUSH_TOP_FLOOR_PURPLE     = 8;
    public static final int META_MUSH_CAP_YELLOW           = 9;
    public static final int META_MUSH_CAP_WHITE            = 10;

    // -------------------------------------------------------------------------
    // Mushroom innards blocks (Material.rock, destructible)
    // -------------------------------------------------------------------------

    public static BlockMetaMultiTextured mushInnards;
    public static final int META_MUSH_INNARDS_BREAKABLE = 0;
    public static final int META_MUSH_INNARDS_EXPLOSIVE = 1;

    public static Block mushBookshelf;

    // -------------------------------------------------------------------------
    // Misc UW stones (Material.rock), mostly unused
    // -------------------------------------------------------------------------
    public static BlockMetaMultiTextured underStones;

    public static final int META_VOID_STONE  = 0;
    public static final int META_LIGHT_STONE = 1;

    // -------------------------------------------------------------------------
    // Misc hell stones (Material.rock)
    // -------------------------------------------------------------------------
    public static BlockMetaMultiTextured hellStones;
    public static final int META_HELLSTONE = 0;



    public static Block customLog;
    public static Block blockBloodIngot;
    public static Block blockRefinedDiamondIngot;
    public static CisternBlock cistern;
    public static Block nickelOre;
    public static Block lithiumOre;
    public static Block potashOre;
    public static CrystalTorchBlock crystalTorch;
    public static SubmergedCrystalTorchBlock submergedCrystalTorch;
    public static Block crystalPocket;



    // ifhy blocks
    public static Block blockCrushedIronLayer;
    public static Block blockWashedIronLayer;
    public static Block ironBloom;
    public static Block sapTap;
    public static Block woodCup;
    public static Block cupOfSap;
    public static Block thickenedSap;
    public static Block dirtyWoodCup;
    public static Block clayCup;
    public static Block dirtyClayCup;
    public static Block rawClayCup;
    public static Block waterleafTea;
    public static Block stoneAnvil;
    public static Block glassAnvil;
    public static Block diamondAnvil;
    public static Block dryingGrass;
    public static Block crudeBedroll;
    public static Block tungstenOre;
    public static Block netherWorkbench;
    public static Block netherShrub;
    public static Block netherrackAnvil;
    public static Block obsidianMillstone;
    public static Block prismarine;
    public static Block prismarineStairs;
    public static Block aquamarineOre;
    public static Block chunkLoader;
    public static Block chuteHopper;
    public static Block tungstenOreNode;
    public static Block minerDrill;
    public static Block minerDrillTier2;
    public static Block minerDrillTier3;
    public static Block cisternInterface;
    public static Block brewingInterface;
    public static Block graphiteBlock;
    public static Block refractoryGraphiteBricks;
    public static BlockMetaMultiTextured netherProgressionGems;
    public static Block fertileNetherrack;
    public static Block netherFarmland;
    public static Block cisternStirrer;
    public static Block cisternDrain;
    public static final int META_RED_GEM = 0;
    public static final int META_PURPLE_GEM = 1;
    public static final int META_BLACK_GEM = 2;
    public static Block coalOreNode;
    public static Block denseNetherrackCoreOre;
    public static Block denseNetherrackCoreNode;
    public static Block deadzoneShardOre;
    public static Block deadzoneShardNode;
    public static Block nickelOreNode;
    public static Block lithiumOreNode;
    public static Block ironAnvil;
    public static Block lithiumAnvil;
    public static Block lithiumBlock;
    public static BlockStationRail stationRail;
    public static Block terrainExtractor;
    public static DualInputGearBoxBlock dualInputGearBox;
    public static Block mercuryOre;
    public static Block mercuryOreNode;
    public static Block endFarmland;
    public static Block paleRootCrop;
    public static BlockMetaMultiTextured enderCeramic;
    public static Block enderAssembler;
    public static Block minerDrillTier4;
    public static Block carburizedIronBloom;
    public static Block phasePortalFrame;
    public static Block phasePortal;
    public static Block gravititeNode;
    public static Block solarQuartzNode;
    public static Block abyssNode;
    public static Block cryoliteNode;
    public static Block voidExtractor;
    public static Block ziggurathBrick;
    public static Block platinumOre;
    public static Block batchGovernor;
    public static Block expeditionAirPump;
    public static Block solarCabinet;
    public static Block diamondSolarCabinet;

    public static ReinforcedGearBoxBlock reinforcedGearBox;
    public static SafetyClutchBlock safetyClutch;
    public static SafetyClutchBlock safetyClutchTripped;
    public static AlloyMillstoneBlock platinumMillstone;
    public static AlloyMillstoneBlock refinedPrismaticMillstone;
    public static AlloyMillstoneBlock enderMillstone;
    public static AlloySawBlock platinumSaw;
    public static AlloySawBlock diamondSaw;
    public static AlloyBloodSawBlock steelSaw;
    public static AlloyBloodSawBlock deadzoneSaw;
    public static AlloyBloodSawBlock enderSaw;
    public static AlloyCisternBlock platinumCistern;
    public static AlloyCisternBlock refinedDiamondCistern;
    public static AlloyCisternBlock bloodCistern;
    public static AlloyCisternBlock steelCistern;
    public static AlloyCisternBlock phaseSteelCistern;
    public static AlloyCauldronBlock coresteelCauldron;
    public static AlloyCauldronBlock soulforgedCauldron;
    public static AlloyCauldronBlock phaseSteelCauldron;
    public static AlloyAnvilBlock coresteelAnvil;
    public static AlloyAnvilBlock platinumAnvil;
    public static AlloyForgeBlock deadzoneForge;
    public static AlloyForgeBlock enderForge;
    public static AlloyCrucibleBlock soulforgedCrucible;
    public static AlloyCrucibleBlock enderCrucible;
    public static DeepCoreExtractorBlock deepCoreExtractor;
    public static BlockEventCondenser bloodCondenser;
    public static BlockEventCondenser steelBloodCondenser;
    public static BlockEventCondenser darkBloodCondenser;
    public static BlockEventCondenser eclipseCondenser;
    public static BlockEventCondenser quicksilverEclipseCondenser;
    public static BlockEventCondenser phaseEclipseCondenser;
    public static AlchemicalColumnBlock alchemicalColumn;
    public static Block cinderStalk;
    public static Block soulBulb;
    public static Block vulcaniteOre;
    public static Block borealiteOre;
    public static Block charredVent;
    public static Block packedGlacialIce;





    // -------------------------------------------------------------------------
    // INITIALIZE THE BLOCKS
    // -------------------------------------------------------------------------

    public static void initNightmareBlocks(){
        for (JourneyAlloys alloy : JourneyAlloys.values()) {
            if (alloy.storageId < 0) continue;
            if (Block.blocksList[alloy.storageId] != null || Item.itemsList[alloy.storageId] != null) {
                throw new IllegalStateException("occupied storage block id " + alloy.storageId + " for " + alloy);
            }
            Block storage = new NMBlock(alloy.storageId, Material.iron)
                    .setHardness(5.0F).setResistance(10.0F).setStepSound(BTWBlocks.oreStepSound)
                    .setPicksEffectiveOn().setCreativeTab(CreativeTabs.tabBlock)
                    .setUnlocalizedName(alloy.storageName()).setTextureName("nightmare:" + alloy.storageName());
            Item.itemsList[storage.blockID] = new NMItemBlock(storage.blockID - 256);
            alloy.bindStorage(storage);
            if (alloy == JourneyAlloys.PLATINUM) platinumBlock = storage;
        }
        woodenRainBarrel = new BlockRainBarrel(2472, "ifhyWoodenRainBarrel", 64, 1500, Material.wood);
        stoneRainBarrel = new BlockRainBarrel(2473, "ifhyStoneRainBarrel", 4, 900, Material.rock);
        ironRainBarrel = new BlockRainBarrel(2474, "ifhyIronRainBarrel", 512, 2400, Material.iron);
        batchGovernor = new BlockBatchGovernor(2540).setCreativeTab(null).hideFromEMI();
        Item.itemsList[batchGovernor.blockID] = new NMItemBlock(batchGovernor.blockID - 256).hideFromEMI();
        // reserve the retired prototype id for existing stacks and saved emi entries.
        Block retired = new NMBlock(2541, Material.rock) {
            { initBlockBounds(0.1875, 0, 0.1875, 0.8125, 0.4375, 0.8125); }
            @Override public boolean isOpaqueCube() { return false; }
            @Override public boolean renderAsNormalBlock() { return false; }
        }.setUnlocalizedName("ifhyInactive")
                .setTextureName("nightmare:ifhyInactive").setHardness(1.5F).setCreativeTab(null).hideFromEMI();
        Item.itemsList[retired.blockID] = new NMItemBlock(retired.blockID - 256).hideFromEMI();
        expeditionAirPump = new BlockExpeditionAirPump(2543);
        solarCabinet = new BlockSolarCabinet(2544);

        for (Block block : new Block[]{woodenRainBarrel, stoneRainBarrel, ironRainBarrel,
                expeditionAirPump, solarCabinet}) {
            Item.itemsList[block.blockID] = new NMItemBlock(block.blockID - 256);
        }
        for (com.itlesports.nightmaremode.agriculture.JourneyFlower flower
                : com.itlesports.nightmaremode.agriculture.JourneyFlower.values()) {
            flower.block = new BlockJourneyFlower(flower.cropBlockId(), flower);
            Item.itemsList[flower.block.blockID] = new NMItemBlock(flower.block.blockID - 256) {
                @Override public int getMetadata(int damage) { return BlockJourneyFlower.WILD; }
            };
        }
        platinumOre = new BlockPlatinumOre(2500);
        Item.itemsList[platinumOre.blockID] = new NMItemBlock(platinumOre.blockID - 256);
        for (int id = 2626; id <= 2638; id++) {
            if (id == 2636) continue; // reserved by JourneyAlloys.TEMPERSTEEL storage block
            if (Block.blocksList[id] != null || Item.itemsList[id] != null)
                throw new IllegalStateException("occupied expedition block id " + id);
        }
        vulcaniteOre = new BlockExpeditionOre(2634, "ifhyVulcaniteOre", NMItems.rawVulcanite);
        borealiteOre = new BlockExpeditionOre(2635, "ifhyBorealiteOre", NMItems.rawBorealite);
        charredVent = new BlockJourneyTerrain(2637, Material.rock).setHardness(2.0F).setResistance(5.0F)
                .setPicksEffectiveOn().setStepSound(Block.soundStoneFootstep).setLightValue(0.5F)
                .setUnlocalizedName("ifhyCharredVent").setTextureName("nightmare:ifhyCharredVent")
                .setCreativeTab(CreativeTabs.tabBlock);
        packedGlacialIce = new BlockJourneyTerrain(2638, Material.rock).setHardness(1.2F).setResistance(4.0F)
                .setPicksEffectiveOn().setStepSound(Block.soundGlassFootstep)
                .setUnlocalizedName("ifhyPackedGlacialIce").setTextureName("nightmare:ifhyPackedGlacialIce")
                .setCreativeTab(CreativeTabs.tabBlock);
        packedGlacialIce.slipperiness = 0.98F;
        for (Block block : new Block[]{vulcaniteOre, borealiteOre, charredVent, packedGlacialIce}) {
            Item.itemsList[block.blockID] = new NMItemBlock(block.blockID - 256);
        }
        com.itlesports.nightmaremode.worldgen.JourneyBiome.registerBlocks();


        blockCrushedIronLayer = new NMCrushedIronLayer(2400, Material.grass).setDriesOut(false).setDropItemID(NMFields.ITEM_STOMPED_CRUSHED_IRON + 256).setHardness(6f).setCreativeTab(CreativeTabs.tabBlock).setResistance(2f).setStepSound(BTWBlocks.stoneStepSound).setUnlocalizedName("ifhyCrushedIron").setTextureName("ifhyCrushedIron");
        Item.itemsList[blockCrushedIronLayer.blockID] = new NMItemBlock(NMBlocks.blockCrushedIronLayer.blockID - 256);
//
        blockWashedIronLayer = new NMBlockGroundLayer(2401, Material.grass).setDriesOut(false).setDropItemID(NMFields.ITEM_WASHED_IRON + 256).setHardness(1f).setCreativeTab(CreativeTabs.tabBlock).setResistance(1f).setStepSound(BTWBlocks.stoneStepSound).setUnlocalizedName("ifhyWashedCrushedIron").setTextureName("ifhyWashedCrushedIron");
        Item.itemsList[blockWashedIronLayer.blockID] = new NMItemBlock(NMBlocks.blockWashedIronLayer.blockID - 256);

        sapTap = new BlockSapTap(2402);
        Item.itemsList[sapTap.blockID] = new NMItemBlock(NMBlocks.sapTap.blockID - 256);

        woodCup = new BlockWoodCup(NMFields.BLOCK_WOOD_CUP, NMItems.woodCup.itemID, "ifhyWoodCup",
                "nightmare:ifhyWoodCup", null, true, -1, 1, Block.soundWoodFootstep);
        cupOfSap = new BlockWoodCup(NMFields.BLOCK_CUP_OF_SAP, NMItems.cupOfSap.itemID, "ifhyCupOfSap", "nightmare:ifhyCupOfSap");
        thickenedSap = new BlockWoodCup(NMFields.BLOCK_THICKENED_SAP, NMItems.thickenedSap.itemID, "ifhyThickenedSap", "nightmare:ifhyThickenedSap");
        dirtyWoodCup = new BlockWoodCup(NMFields.BLOCK_DIRTY_WOOD_CUP, NMItems.dirtyWoodCup.itemID, "ifhyWoodCupDirty",
                "nightmare:ifhyWoodCup", null, true, 0x7A5C38, 1, Block.soundWoodFootstep);
        clayCup = new BlockWoodCup(NMFields.BLOCK_CLAY_CUP, NMItems.clayCup.itemID, "ifhyClayCup",
                "minecraft:hardened_clay", null, true, -1, 4, Block.soundStoneFootstep);
        dirtyClayCup = new BlockWoodCup(NMFields.BLOCK_DIRTY_CLAY_CUP, NMItems.clayCup.dirtyVariant().itemID, "ifhyClayCupDirty",
                "minecraft:hardened_clay", null, true, 0x7A5C38, 4, Block.soundStoneFootstep);
        rawClayCup = new BlockWoodCup(NMFields.BLOCK_RAW_CLAY_CUP, NMItems.rawClayCup.itemID, "ifhyRawClayCup",
                "minecraft:clay", null, false, 0xFFFFFF, 0, Block.soundGravelFootstep);
        waterleafTea = new BlockWoodCup(NMFields.BLOCK_WATERLEAF_TEA, NMItems.waterleafTea.itemID, "ifhyWaterleafTea",
                "nightmare:ifhyWoodCup", null, true, 0x6E9C3C, 1, Block.soundWoodFootstep);
        Item.itemsList[woodCup.blockID] = new NMItemBlock(woodCup.blockID - 256).hideFromEMI();
        Item.itemsList[cupOfSap.blockID] = new NMItemBlock(cupOfSap.blockID - 256).hideFromEMI();
        Item.itemsList[thickenedSap.blockID] = new NMItemBlock(thickenedSap.blockID - 256).hideFromEMI();
        Item.itemsList[dirtyWoodCup.blockID] = new NMItemBlock(dirtyWoodCup.blockID - 256).hideFromEMI();
        Item.itemsList[clayCup.blockID] = new NMItemBlock(clayCup.blockID - 256).hideFromEMI();
        Item.itemsList[dirtyClayCup.blockID] = new NMItemBlock(dirtyClayCup.blockID - 256).hideFromEMI();
        Item.itemsList[rawClayCup.blockID] = new NMItemBlock(rawClayCup.blockID - 256).hideFromEMI();
        Item.itemsList[waterleafTea.blockID] = new NMItemBlock(waterleafTea.blockID - 256).hideFromEMI();

        ironBloom = new BlockIronBloom(NMFields.BLOCK_IRON_BLOOM);
        Item.itemsList[ironBloom.blockID] = new NMItemBlock(NMBlocks.ironBloom.blockID - 256).hideFromEMI();

        carburizedIronBloom = new BlockMaterialBloom(NMFields.BLOCK_CARBURIZED_IRON_BLOOM,
                NMItems.carburizedIronBloom.itemID, "ifhyCarburizedIronBloom", "nightmare:ifhyCarburizedIronBloom");
        Item.itemsList[carburizedIronBloom.blockID] = new NMItemBlock(carburizedIronBloom.blockID - 256).hideFromEMI();

        stoneAnvil = new BlockStoneAnvil(NMFields.BLOCK_STONE_ANVIL);
        Item.itemsList[stoneAnvil.blockID] = new NMItemBlock(NMBlocks.stoneAnvil.blockID - 256);

        glassAnvil = new BlockGlassAnvil(2470);
        Item.itemsList[glassAnvil.blockID] = new NMItemBlock(glassAnvil.blockID - 256);

        diamondAnvil = new BlockDiamondAnvil(NMFields.BLOCK_DIAMOND_ANVIL);
        Item.itemsList[diamondAnvil.blockID] = new NMItemBlock(NMBlocks.diamondAnvil.blockID - 256);

        nickelOre = new ProcessingOreBlock(2406, NMItems.nickelRawRock.itemID, 2).setHardness(4.0F).setResistance(8.0F).setStepSound(BTWBlocks.oreStepSound).setUnlocalizedName("ifhyNickelOre").setTextureName("nightmare:ifhyNickelOre");
        Item.itemsList[nickelOre.blockID] = new NMItemBlock(nickelOre.blockID - 256);

        lithiumOre = new LithiumOreBlock(2407).setHardness(2.5F).setResistance(5.0F).setStepSound(BTWBlocks.oreStepSound).setUnlocalizedName("ifhyLithiumOre").setTextureName("nightmare:ifhyLithiumOre");
        Item.itemsList[lithiumOre.blockID] = new NMItemBlock(lithiumOre.blockID - 256);

        crystalPocket = new CrystalPocketBlock(2408).setStepSound(BTWBlocks.oreStepSound).setUnlocalizedName("ifhyCrystalPocket").setTextureName("nightmare:ifhyCrystalPocket");
        Item.itemsList[crystalPocket.blockID] = new NMItemBlock(crystalPocket.blockID - 256);

        cistern = (CisternBlock) new CisternBlock(2409).setUnlocalizedName("ifhyCistern").setTextureName("cauldron");

        ((PlaceAsBlockItem)Item.cauldron).setAssociatedBlockID(cistern.blockID);
        Item.itemsList[cistern.blockID] = new NMItemBlock(cistern.blockID - 256).hideFromEMI();

        dryingGrass = new BlockDryingGrass(NMFields.BLOCK_DRYING_GRASS);
        Item.itemsList[dryingGrass.blockID] = new NMItemBlock(NMBlocks.dryingGrass.blockID - 256).hideFromEMI();

        crudeBedroll = new BlockCrudeBedroll(NMFields.BLOCK_CRUDE_BEDROLL);
        Item.itemsList[crudeBedroll.blockID] = new NMItemBlock(crudeBedroll.blockID - 256).hideFromEMI();

        tungstenOre = new BlockTungstenOre(NMFields.BLOCK_TUNGSTEN_ORE);
        Item.itemsList[tungstenOre.blockID] = new NMNetherItemBlock(tungstenOre.blockID - 256);
        
        netherWorkbench = new BlockNetherWorkbench(NMFields.BLOCK_NETHER_WORKBENCH);
        Item.itemsList[netherWorkbench.blockID] = new NMNetherItemBlock(netherWorkbench.blockID - 256);

        netherShrub = new BlockNetherShrub(NMFields.BLOCK_NETHER_SHRUB);
        Item.itemsList[netherShrub.blockID] = new NMNetherItemBlock(netherShrub.blockID - 256);

        netherrackAnvil = new BlockNetherrackAnvil(NMFields.BLOCK_NETHERRACK_ANVIL);
        Item.itemsList[netherrackAnvil.blockID] = new NMNetherItemBlock(netherrackAnvil.blockID - 256);

        obsidianMillstone = new BlockObsidianMillstone(2415);
        Item.itemsList[obsidianMillstone.blockID] = new NMItemBlock(obsidianMillstone.blockID - 256);

        prismarine = new NMBlock(2416, Material.rock).setHardness(1.5F).setResistance(10.0F).setStepSound(BTWBlocks.stoneStepSound).setUnlocalizedName("ifhyPrismarine").setTextureName("nightmare:ifhyPrismarine").setCreativeTab(CreativeTabs.tabBlock);
        Item.itemsList[prismarine.blockID] = new NMItemBlock(prismarine.blockID - 256);

        prismarineStairs = new BlockPrismarineStairs(2417, prismarine).setTextureName("nightmare:ifhyPrismarine");
        Item.itemsList[prismarineStairs.blockID] = new NMItemBlock(prismarineStairs.blockID - 256);

        aquamarineOre = new AquamarineOreBlock(2418).setHardness(3.0F).setResistance(5.0F).setStepSound(BTWBlocks.oreStepSound).setUnlocalizedName("ifhyAquamarineOre").setTextureName("nightmare:ifhyAquamarineOre");
        Item.itemsList[aquamarineOre.blockID] = new NMItemBlock(aquamarineOre.blockID - 256);

        chunkLoader = new BlockChunkLoader(2419);
        Item.itemsList[chunkLoader.blockID] = new NMNetherItemBlock(chunkLoader.blockID - 256);

        chuteHopper = new BlockChuteHopper(2420);
        Item.itemsList[chuteHopper.blockID] = new NMNetherItemBlock(chuteHopper.blockID - 256);

        tungstenOreNode = new BlockOreNode(2421, NMItems.tungstenChunk.itemID, Block.obsidian,
                "ifhyTungstenOreNode", "nightmare:ifhyTungstenOreNode");
        Item.itemsList[tungstenOreNode.blockID] = new NMNetherItemBlock(tungstenOreNode.blockID - 256);

        minerDrill = new BlockMinerDrill(2422);
        Item.itemsList[minerDrill.blockID] = new NMNetherItemBlock(minerDrill.blockID - 256);

        coalOreNode = new BlockOreNode(2423, Item.coal.itemID, Block.oreCoal,
                "ifhyCoalOreNode", "nightmare:ifhyCoalOreNode");
        Item.itemsList[coalOreNode.blockID] = new NMNetherItemBlock(coalOreNode.blockID - 256);

        denseNetherrackCoreOre = new BlockNetherResourceOre(2424, NMItems.denseNetherrackCore.itemID, 8.0F,
                "ifhyDenseNetherrackCoreOre", "nightmare:ifhyDenseNetherrackCoreOre");
        Item.itemsList[denseNetherrackCoreOre.blockID] = new NMNetherItemBlock(denseNetherrackCoreOre.blockID - 256);

        denseNetherrackCoreNode = new BlockNetherOreNode(2425, NMItems.denseNetherrackCore.itemID, 2, 24.0F,
                "ifhyDenseNetherrackCoreNode", "nightmare:ifhyDenseNetherrackCoreNode");
        Item.itemsList[denseNetherrackCoreNode.blockID] = new NMNetherItemBlock(denseNetherrackCoreNode.blockID - 256);

        deadzoneShardOre = new BlockNetherResourceOre(2426, NMItems.deadzoneShard.itemID, 16.0F,
                "ifhyDeadzoneShardOre", "nightmare:ifhyDeadzoneShardOre");
        Item.itemsList[deadzoneShardOre.blockID] = new NMNetherItemBlock(deadzoneShardOre.blockID - 256);

        deadzoneShardNode = new BlockNetherOreNode(2427, NMItems.deadzoneShard.itemID, 3, 48.0F,
                "ifhyDeadzoneShardNode", "nightmare:ifhyDeadzoneShardNode");
        Item.itemsList[deadzoneShardNode.blockID] = new NMNetherItemBlock(deadzoneShardNode.blockID - 256);

        minerDrillTier2 = new BlockMinerDrill(2428, 2, "ifhyMinerDrillTier2", "nightmare:ifhyMinerDrillTier2");
        Item.itemsList[minerDrillTier2.blockID] = new NMNetherItemBlock(minerDrillTier2.blockID - 256);

        minerDrillTier3 = new BlockMinerDrill(2429, 3, "ifhyMinerDrillTier3", "nightmare:ifhyMinerDrillTier3");
        Item.itemsList[minerDrillTier3.blockID] = new NMNetherItemBlock(minerDrillTier3.blockID - 256);

        graphiteBlock = new NMBlock(2488, Material.rock).setHardness(4.0F).setPicksEffectiveOn()
                .setStepSound(Block.soundStoneFootstep).setCreativeTab(CreativeTabs.tabBlock)
                .setUnlocalizedName("ifhyGraphiteBlock").setTextureName("nightmare:ifhyGraphiteBlock");
        Item.itemsList[graphiteBlock.blockID] = new NMItemBlock(graphiteBlock.blockID - 256);
        if (Block.blocksList[2649] != null || Item.itemsList[2649] != null)
            throw new IllegalStateException("occupied refractory brick id 2649");
        refractoryGraphiteBricks = new NMBlock(2649, Material.rock).setHardness(3.5F).setResistance(18.0F)
                .setPicksEffectiveOn().setStepSound(Block.soundStoneFootstep).setFireProperties(0, 0)
                .setCreativeTab(CreativeTabs.tabBlock)
                .setUnlocalizedName("ifhyRefractoryGraphiteBricks").setTextureName("nightmare:ifhyRefractoryGraphiteBricks");
        Item.itemsList[refractoryGraphiteBricks.blockID] = new NMItemBlock(refractoryGraphiteBricks.blockID - 256);
        brewingInterface = new BlockBrewingInterface(2487);
        Item.itemsList[brewingInterface.blockID] = new NMNetherItemBlock(brewingInterface.blockID - 256);
        cisternInterface = new BlockCisternInterface(2430);
        Item.itemsList[cisternInterface.blockID] = new NMNetherItemBlock(cisternInterface.blockID - 256);

        netherProgressionGems = new BlockNetherProgressionGems(2431);
        Item.itemsList[netherProgressionGems.blockID] = new NMNetherItemBlockMeta(netherProgressionGems.blockID - 256, netherProgressionGems);

        fertileNetherrack = new BlockFertileNetherrack(2432);
        Item.itemsList[fertileNetherrack.blockID] = new NMNetherItemBlock(fertileNetherrack.blockID - 256);

        netherFarmland = new BlockNetherFarmland(2433);
        Item.itemsList[netherFarmland.blockID] = new NMNetherItemBlock(netherFarmland.blockID - 256);

        cisternStirrer = new BlockCisternStirrer(2434);
        Item.itemsList[cisternStirrer.blockID] = new NMNetherItemBlock(cisternStirrer.blockID - 256);

        cisternDrain = new BlockCisternDrain(2435);
        Item.itemsList[cisternDrain.blockID] = new NMNetherItemBlock(cisternDrain.blockID - 256);

        ironAnvil = new BlockIronAnvil(NMFields.BLOCK_IRON_ANVIL);
        Item.itemsList[ironAnvil.blockID] = new NMItemBlock(NMBlocks.ironAnvil.blockID - 256);

        stationRail = new BlockStationRail(2437);
        Item.itemsList[stationRail.blockID] = new NMItemBlock(NMBlocks.stationRail.blockID - 256);

        terrainExtractor = new BlockTerrainExtractor(NMFields.BLOCK_TERRAIN_EXTRACTOR);
        Item.itemsList[terrainExtractor.blockID] = new ItemBlockTerrainExtractor(terrainExtractor.blockID - 256);

        reinforcedGearBox = new ReinforcedGearBoxBlock(2546);
        Item.itemsList[reinforcedGearBox.blockID] = new NMItemBlock(reinforcedGearBox.blockID - 256);
        safetyClutch = new SafetyClutchBlock(2547, false);
        Item.itemsList[safetyClutch.blockID] = new NMItemBlock(safetyClutch.blockID - 256);
        safetyClutchTripped = new SafetyClutchBlock(2652, true);
        Item.itemsList[safetyClutchTripped.blockID] = new NMItemBlock(safetyClutchTripped.blockID - 256).hideFromEMI();

        platinumMillstone = new AlloyMillstoneBlock(2549, AlloyMillstoneBlock.Tier.PLATINUM);
        Item.itemsList[platinumMillstone.blockID] = new NMItemBlock(platinumMillstone.blockID - 256);
        refinedPrismaticMillstone = new AlloyMillstoneBlock(2550, AlloyMillstoneBlock.Tier.REFINED_PRISMATIC);
        Item.itemsList[refinedPrismaticMillstone.blockID] = new NMNetherItemBlock(refinedPrismaticMillstone.blockID - 256);
        enderMillstone = new AlloyMillstoneBlock(2653, AlloyMillstoneBlock.Tier.ENDER);
        Item.itemsList[enderMillstone.blockID] = new NMNetherItemBlock(enderMillstone.blockID - 256);

        platinumSaw = new AlloySawBlock(2640, AlloySawBlock.Tier.PLATINUM);
        Item.itemsList[platinumSaw.blockID] = new NMItemBlock(platinumSaw.blockID - 256);
        diamondSaw = new AlloySawBlock(2654, AlloySawBlock.Tier.DIAMOND);
        Item.itemsList[diamondSaw.blockID] = new NMItemBlock(diamondSaw.blockID - 256);
        steelSaw = new AlloyBloodSawBlock(2655, AlloyBloodSawBlock.Tier.STEEL);
        Item.itemsList[steelSaw.blockID] = new NMNetherItemBlock(steelSaw.blockID - 256);
        deadzoneSaw = new AlloyBloodSawBlock(2780, AlloyBloodSawBlock.Tier.DEADZONE);
        Item.itemsList[deadzoneSaw.blockID] = new NMNetherItemBlock(deadzoneSaw.blockID - 256);
        enderSaw = new AlloyBloodSawBlock(2781, AlloyBloodSawBlock.Tier.ENDER);
        Item.itemsList[enderSaw.blockID] = new NMNetherItemBlock(enderSaw.blockID - 256);

        platinumCistern = new AlloyCisternBlock(2641, AlloyCisternBlock.Tier.PLATINUM);
        ItemStation.register(platinumCistern, false);
        refinedDiamondCistern = new AlloyCisternBlock(2642, AlloyCisternBlock.Tier.REFINED_DIAMOND);
        ItemStation.register(refinedDiamondCistern, true);
        bloodCistern = new AlloyCisternBlock(2658, AlloyCisternBlock.Tier.BLOOD);
        ItemStation.register(bloodCistern, true);
        steelCistern = new AlloyCisternBlock(2659, AlloyCisternBlock.Tier.STEEL);
        ItemStation.register(steelCistern, true);
        phaseSteelCistern = new AlloyCisternBlock(2782, AlloyCisternBlock.Tier.PHASE_STEEL);
        ItemStation.register(phaseSteelCistern, true);

        coresteelCauldron = new AlloyCauldronBlock(2643, AlloyCauldronBlock.Tier.CORESTEEL);
        Item.itemsList[coresteelCauldron.blockID] = new NMNetherItemBlock(coresteelCauldron.blockID - 256);
        soulforgedCauldron = new AlloyCauldronBlock(2644, AlloyCauldronBlock.Tier.SOULFORGED);
        Item.itemsList[soulforgedCauldron.blockID] = new NMNetherItemBlock(soulforgedCauldron.blockID - 256);
        phaseSteelCauldron = new AlloyCauldronBlock(2783, AlloyCauldronBlock.Tier.PHASE_STEEL);
        Item.itemsList[phaseSteelCauldron.blockID] = new NMNetherItemBlock(phaseSteelCauldron.blockID - 256);

        coresteelAnvil = new AlloyAnvilBlock(2645, false);
        Item.itemsList[coresteelAnvil.blockID] = new NMNetherItemBlock(coresteelAnvil.blockID - 256);
        platinumAnvil = new AlloyAnvilBlock(2646, true);
        Item.itemsList[platinumAnvil.blockID] = new NMNetherItemBlock(platinumAnvil.blockID - 256);

        diamondSolarCabinet = new BlockSolarCabinet(2784, true);
        Item.itemsList[diamondSolarCabinet.blockID] = new NMItemBlock(diamondSolarCabinet.blockID - 256);

        deadzoneForge = new AlloyForgeBlock(2785, AlloyForgeBlock.Tier.DEADZONE);
        Item.itemsList[deadzoneForge.blockID] = new NMNetherItemBlock(deadzoneForge.blockID - 256);
        enderForge = new AlloyForgeBlock(2786, AlloyForgeBlock.Tier.ENDER);
        Item.itemsList[enderForge.blockID] = new NMNetherItemBlock(enderForge.blockID - 256);
        soulforgedCrucible = new AlloyCrucibleBlock(2787, AlloyCrucibleBlock.Tier.SOULFORGED);
        Item.itemsList[soulforgedCrucible.blockID] = new NMNetherItemBlock(soulforgedCrucible.blockID - 256);
        enderCrucible = new AlloyCrucibleBlock(2788, AlloyCrucibleBlock.Tier.ENDER);
        Item.itemsList[enderCrucible.blockID] = new NMNetherItemBlock(enderCrucible.blockID - 256);

        deepCoreExtractor = new DeepCoreExtractorBlock(2660);
        Item.itemsList[deepCoreExtractor.blockID] = new ItemBlockTerrainExtractor(deepCoreExtractor.blockID - 256);

        bloodCondenser = new BlockEventCondenser(2789, BlockEventCondenser.Tier.BLOOD_BASE);
        steelBloodCondenser = new BlockEventCondenser(2790, BlockEventCondenser.Tier.BLOOD_STEEL);
        darkBloodCondenser = new BlockEventCondenser(2791, BlockEventCondenser.Tier.BLOOD_DARK);
        eclipseCondenser = new BlockEventCondenser(2792, BlockEventCondenser.Tier.ECLIPSE_BASE);
        quicksilverEclipseCondenser = new BlockEventCondenser(2793, BlockEventCondenser.Tier.ECLIPSE_QUICKSILVER);
        phaseEclipseCondenser = new BlockEventCondenser(2794, BlockEventCondenser.Tier.ECLIPSE_PHASE);
        for (Block condenser : new Block[]{bloodCondenser, steelBloodCondenser, darkBloodCondenser,
                eclipseCondenser, quicksilverEclipseCondenser, phaseEclipseCondenser}) {
            Item.itemsList[condenser.blockID] = new NMNetherItemBlock(condenser.blockID - 256);
        }

        alchemicalColumn = new AlchemicalColumnBlock(2676);
        ItemStation.register(alchemicalColumn, true);

        dualInputGearBox = new DualInputGearBoxBlock(2439);
        Item.itemsList[dualInputGearBox.blockID] = new NMItemBlock(dualInputGearBox.blockID - 256);

        mercuryOre = new ProcessingOreBlock(2440, NMItems.rawMercuryCrystal.itemID, 3)
                .setHardness(8.0F).setResistance(30.0F).setStepSound(BTWBlocks.oreStepSound)
                .setUnlocalizedName("ifhyMercuryOre").setTextureName("nightmare:ifhyMercuryOre");
        Item.itemsList[mercuryOre.blockID] = new NMItemBlock(mercuryOre.blockID - 256);

        mercuryOreNode = new BlockOreNode(2441, NMItems.rawMercuryCrystal.itemID, Block.whiteStone, 4,
                "ifhyMercuryOreNode", "nightmare:ifhyMercuryOreNode").requireSteelPickaxe();
        Item.itemsList[mercuryOreNode.blockID] = new NMItemBlock(mercuryOreNode.blockID - 256);

        endFarmland = new BlockEndFarmland(2442);
        Item.itemsList[endFarmland.blockID] = new NMItemBlock(endFarmland.blockID - 256);

        paleRootCrop = new BlockPaleRootCrop(2443);
        cinderStalk = new BlockFrontierCrop(2682, "ifhyCinderStalk", -1, () -> netherFarmland,
                () -> NMItems.cinderStalkSeeds, () -> NMItems.cinderGrain);
        soulBulb = new BlockFrontierCrop(2683, "ifhySoulBulb", -1, () -> fertileNetherrack,
                () -> NMItems.soulBulbSeeds, () -> NMItems.soulPetals);

        enderCeramic = new BlockEnderCeramic(2444);
        Item.itemsList[enderCeramic.blockID] = new NMItemBlockMeta(enderCeramic.blockID - 256, enderCeramic);

        enderAssembler = new BlockEnderAssembler(2445);
        Item.itemsList[enderAssembler.blockID] = new NMItemBlock(enderAssembler.blockID - 256);

        minerDrillTier4 = new BlockMinerDrill(2446, 4, "ifhyMinerDrillTier4", "nightmare:ifhyMinerDrillTier4");
        Item.itemsList[minerDrillTier4.blockID] = new NMItemBlock(minerDrillTier4.blockID - 256);

        nickelOreNode = new BlockOreNode(2449, NMItems.nickelRawRock.itemID, Block.oreIron,
                "ifhyNickelOreNode", "nightmare:ifhyNickelOreNode");
        Item.itemsList[nickelOreNode.blockID] = new NMNetherItemBlock(nickelOreNode.blockID - 256);

        lithiumOreNode = new BlockOreNode(2450, NMItems.lithiumRaw.itemID, Block.oreIron,
                "ifhyLithiumOreNode", "nightmare:ifhyLithiumOreNode");
        Item.itemsList[lithiumOreNode.blockID] = new NMNetherItemBlock(lithiumOreNode.blockID - 256);

        phasePortalFrame = new BlockPhasePortalFrame(2451);
        Item.itemsList[phasePortalFrame.blockID] = new ItemBlockPhasePortalFrame(phasePortalFrame.blockID - 256);
        phasePortal = new BlockPhasePortal(2452);
        gravititeNode = new BlockOreNode(2453, NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.GRAVITITE_CHUNK, Block.whiteStone, 4,
                "ifhyGravititeNode", "nightmare:ifhyMercuryOreNode", 0x7866A8).requireSteelPickaxe();
        solarQuartzNode = new BlockOreNode(2454, NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.SOLAR_QUARTZ_CHUNK, Block.whiteStone, 4,
                "ifhySolarQuartzNode", "nightmare:ifhyMercuryOreNode", 0xF0B95A).requireSteelPickaxe();
        abyssNode = new BlockOreNode(2455, NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.ABYSS_CHUNK, Block.whiteStone, 4,
                "ifhyAbyssNode", "nightmare:ifhyMercuryOreNode", 0x204654).requireSteelPickaxe();
        cryoliteNode = new BlockOreNode(2456, NMItems.lateGameMaterial.itemID, ItemLateGameMaterial.CRYOLITE_CHUNK, Block.whiteStone, 4,
                "ifhyCryoliteNode", "nightmare:ifhyMercuryOreNode", 0xA7E8F6).requireSteelPickaxe();
        Item.itemsList[gravititeNode.blockID] = new NMItemBlock(gravititeNode.blockID - 256);
        Item.itemsList[solarQuartzNode.blockID] = new NMItemBlock(solarQuartzNode.blockID - 256);
        Item.itemsList[abyssNode.blockID] = new NMItemBlock(abyssNode.blockID - 256);
        Item.itemsList[cryoliteNode.blockID] = new NMItemBlock(cryoliteNode.blockID - 256);
        voidExtractor = new BlockVoidExtractor(2457);
        Item.itemsList[voidExtractor.blockID] = new NMItemBlock(voidExtractor.blockID - 256);

        ziggurathBrick = new BlockZiggurathBrick(2458);
        Item.itemsList[ziggurathBrick.blockID] = new NMItemBlock(NMBlocks.ziggurathBrick.blockID - 256);

        placedNetherBrick = new BlockPlacedNetherBrick(2464);
        Item.itemsList[placedNetherBrick.blockID] = new NMNetherItemBlock(placedNetherBrick.blockID - 256);

        potashOre = new PotashOreBlock(2465).setStepSound(BTWBlocks.oreStepSound);
        Item.itemsList[potashOre.blockID] = new NMItemBlock(potashOre.blockID - 256);
        crystalTorch = new CrystalTorchBlock(2466);
        submergedCrystalTorch = new SubmergedCrystalTorchBlock(2467);

        lithiumBlock = new BlockLithium(2468);
        Item.itemsList[lithiumBlock.blockID] = new NMItemBlock(lithiumBlock.blockID - 256);
        lithiumAnvil = new BlockLithiumAnvil(2469);
        Item.itemsList[lithiumAnvil.blockID] = new NMItemBlock(lithiumAnvil.blockID - 256);





        // REGULAR NM BLOCKS

        steelOre = (new SteelOre(2305)).setHardness(13.0F).setResistance(200.0F).setStepSound(BTWBlocks.oreStepSound).setUnlocalizedName("nmSteelOre").setTextureName("nightmare:steel_ore");
        Item.itemsList[steelOre.blockID] = new NMItemBlock(NMBlocks.steelOre.blockID - 256);

        bloodBones = new NMBlock(2306, Material.rock).setHardness(4f).setTextureName("nightmare:nmBloodBone").setUnlocalizedName("nmBloodBone").setCreativeTab(CreativeTabs.tabBlock);
        Item.itemsList[bloodBones.blockID] = new NMItemBlock(NMBlocks.bloodBones.blockID - 256);

        cryingObsidian = new BlockCryingObsidian(2307).setTextureName("nightmare:nmCryingObsidian").setUnlocalizedName("nmCryingObsidian").setHardness(-1.0F).setResistance(6000000.0F).setCreativeTab(CreativeTabs.tabBlock);
        Item.itemsList[cryingObsidian.blockID] = new NMItemBlock(NMBlocks.cryingObsidian.blockID - 256);

        specialObsidian = new BlockCryingObsidian(2308).setTextureName("nightmare:nmSpecialObsidian").setUnlocalizedName("nmSpecialObsidian").setHardness(-1.0F).setResistance(6000000.0F).setCreativeTab(CreativeTabs.tabBlock);
        Item.itemsList[specialObsidian.blockID] = new NMItemBlock(NMBlocks.specialObsidian.blockID - 256);

        underworldPortal = (BlockUnderworldPortal) new BlockUnderworldPortal(2309).setUnlocalizedName("underworld_portal").setTextureName("nightmare:underworld_portal");
        Item.itemsList[underworldPortal.blockID] = new NMItemBlock(NMBlocks.underworldPortal.blockID - 256);

        bloodChest = (BlockBloodChest) new BlockBloodChest(2310, 1).setTextureName("nightmare:chestBlood").setUnlocalizedName("nmBloodChest");
        Item.itemsList[bloodChest.blockID] = new ItemBlockColoredChest(NMBlocks.bloodChest.blockID - 256);

        steelLocker = (BlockSteelLocker) new BlockSteelLocker(2355, 1).setTextureName("nightmare:lockerSteel").setUnlocalizedName("nmSteelLocker");
        Item.itemsList[steelLocker.blockID] = new ItemBlockColoredChest(NMBlocks.steelLocker.blockID - 256);

        steelFrame = (BlockSteelFrame) new BlockSteelFrame(2360).setCreativeTab(CreativeTabs.tabBlock);
        Item.itemsList[steelFrame.blockID] = new NMItemBlock(NMBlocks.steelFrame.blockID - 256);

        blockRoad = (BlockRoad) new BlockRoad(2311, 1.5f).setUnlocalizedName("nmRoad").setTextureName("nightmare:nmRoad");
        Item.itemsList[blockRoad.blockID] = new NMItemBlock(NMBlocks.blockRoad.blockID - 256);

        blockAsphalt = (BlockRoad) new BlockRoad(2312, 1.85f).setUnlocalizedName("nmAsphalt").setTextureName("nightmare:nmAsphalt");
        Item.itemsList[blockAsphalt.blockID] = new NMItemBlock(NMBlocks.blockAsphalt.blockID - 256);

        stoneLadder = (BlockCustomLadder) new BlockCustomLadder(2313, 1.5f).setUnlocalizedName("nmStoneLadder").setTextureName("nightmare:nmStoneLadder");
        Item.itemsList[stoneLadder.blockID] = new NMItemBlock(NMBlocks.stoneLadder.blockID - 256);

        ironLadder = (BlockCustomLadder) new BlockCustomLadder(2314, 2.2f).setUnlocalizedName("nmIronLadder").setTextureName("nightmare:nmIronLadder");
        Item.itemsList[ironLadder.blockID] = new NMItemBlock(NMBlocks.ironLadder.blockID - 256);

        hellforge = new BlockHellforge(2315, true);
        Item.itemsList[hellforge.blockID] = new NMNetherItemBlock(NMBlocks.hellforge.blockID - 256);
        tungstenForge = new BlockTungstenForge(2471);
        Item.itemsList[tungstenForge.blockID] = new NMNetherItemBlock(tungstenForge.blockID - 256);

        customWickerBasket = new CustomBasketBlock(2316);
        Item.itemsList[customWickerBasket.blockID] = new NMItemBlock(NMBlocks.customWickerBasket.blockID - 256);

        asphaltLayer = (BlockAsphaltCarpet) new BlockAsphaltCarpet(2318).setHardness(2f).setUnlocalizedName("nmAsphaltLayer").setCreativeTab(CreativeTabs.tabDecorations);
        Item.itemsList[asphaltLayer.blockID] = new NMItemBlock(NMBlocks.asphaltLayer.blockID - 256);

        bloodSaw = (BlockBloodSaw) new BlockBloodSaw(2319).setHardness(8f);
        Item.itemsList[bloodSaw.blockID] = new NMItemBlock(NMBlocks.bloodSaw.blockID - 256);

        villagerBlock = new BlockVillagerBase(2320);
        Item.itemsList[villagerBlock.blockID] = new ItemVillagerContainer(NMBlocks.villagerBlock.blockID - 256);

        underrock = new NMBlock(2321, Material.rock).setTextureName("nightmare:nmUnderworldRock").setUnlocalizedName("nmUnderworldRock").setCreativeTab(CreativeTabs.tabBlock).setHardness(50f).setResistance(300f);
        Item.itemsList[underrock.blockID] = new NMItemBlock(NMBlocks.underrock.blockID - 256);

        understoneSmooth = new NMBlock(2322, Material.rock).setTextureName("nightmare:nmUnderworldRockSmooth").setUnlocalizedName("nmUnderworldRockSmooth").setCreativeTab(CreativeTabs.tabBlock).setHardness(20f).setResistance(10f);
        Item.itemsList[understoneSmooth.blockID] = new NMItemBlock(NMBlocks.understoneSmooth.blockID - 256);

        underCobble = new NMBlock(2323, Material.rock).setTextureName("nightmare:nmUnderworldRockCobble").setUnlocalizedName("nmUnderworldRockCobble").setCreativeTab(CreativeTabs.tabBlock).setHardness(10f).setResistance(5f);
        Item.itemsList[underCobble.blockID] = new NMItemBlock(NMBlocks.underCobble.blockID - 256);

        underGrass = new BlockUnderGrass(2324, Material.ground);
        Item.itemsList[underGrass.blockID] = new NMItemBlock(NMBlocks.underGrass.blockID - 256);

        // Underworld grass / dirt group
        underFlowerDirts = new BlockMetaMultiTextured(2325, Material.ground,
                /* 0: underDirt      */ BlockMetaMultiTextured.Variant
                .allSides("nightmare:blight_level_4_roots")
                .name("nmUnderDirt")
                .build(),

                /* 1: flowerGrass    */ BlockMetaMultiTextured.Variant
                .topBotSides("nightmare:nmFlowerGrassTop", "nightmare:nmFlowerDirt", "nightmare:nmFlowerGrassSide")
                .growsVegetation()
                .name("nmFlowerGrass")
                .build(),

                /* 2: flowerDirt     */ BlockMetaMultiTextured.Variant
                .allSides("nightmare:nmFlowerDirt")
                .growsVegetation()
                .name("nmFlowerDirt")
                .build()
        );
        underFlowerDirts.setStepSound(BTWBlocks.dirtStepSound);
        Item.itemsList[underFlowerDirts.blockID] = new NMItemBlockMeta(underFlowerDirts.blockID - 256, underFlowerDirts);

        yellowFlowerRoots = new BlockTallFlower(2328);
        Item.itemsList[yellowFlowerRoots.blockID] = new ItemBlockTallFlower(NMBlocks.yellowFlowerRoots.blockID - 256);

        plantMatter = new NMBlock(2329, Material.wood).setTextureName("nightmare:nmPlantMatter").setUnlocalizedName("nmPlantMatter").setCreativeTab(CreativeTabs.tabBlock);
        Item.itemsList[plantMatter.blockID] = new NMItemBlock(NMBlocks.plantMatter.blockID - 256);

        disenchantmentTable = new BlockDisenchantmentTable(2330).setTextureName("nightmare:nmDisenchantmentTable").setUnlocalizedName("nmDisenchantmentTable").setCreativeTab(CreativeTabs.tabBlock);
        Item.itemsList[disenchantmentTable.blockID] = new NMItemBlock(NMBlocks.disenchantmentTable.blockID - 256);

        // Mushroom structure blocks
        mushBlocks = new BlockMetaMultiTextured(2331, Material.rock,
                /* 0: mushroomStem                */ BlockMetaMultiTextured.Variant
                .allSides("nightmare:nmMushStem")
                .hardness(-1f).resistance(1000f)
                .name("nmMushStem")
                .build(),
                /* 1: mushroomFloorPartialYellow  */ BlockMetaMultiTextured.Variant
                .topBotSides("nightmare:nmMushFloorYellow", "nightmare:nmMushStem", "nightmare:nmMushFloorYellow")
                .hardness(-1f).resistance(1000f)
                .name("mushroomFloorPartial")
                .build(),
                /* 2: mushroomPurple              */ BlockMetaMultiTextured.Variant
                .allSides("nightmare:nmMushPurple")
                .hardness(-1f).resistance(1000f)
                .name("mushroomFloor")
                .build(),
                /* 3: mushroomTopFloorYellow      */ BlockMetaMultiTextured.Variant
                .topBotSides("nightmare:nmMushPurple", "nightmare:nmMushInnardsYellow", "nightmare:nmMushPurple")
                .hardness(-1f).resistance(1000f)
                .name("mushroomFloorSecond")
                .build(),
                /* 4: mushroomFloorYellow         */ BlockMetaMultiTextured.Variant
                .allSides("nightmare:nmMushYellow")
                .hardness(-1f).resistance(1000f)
                .name("mushroomFloorYellow")
                .build(),
                /* 5: mushroomWallYellow          */ BlockMetaMultiTextured.Variant
                .allSides("nightmare:nmMushYellow")
                .hardness(-1f).resistance(1000f)
                .name("mushroomWall")
                .build(),
                /* 6: mushroomFloorPartialPurple  */ BlockMetaMultiTextured.Variant
                .topBotSides("nightmare:nmMushPurple", "nightmare:nmMushStem", "nightmare:nmMushPurple")
                .hardness(-1f).resistance(1000f)
                .name("mushroomFloorPartialPurple")
                .build(),
                /* 7: mushroomWallPurple          */ BlockMetaMultiTextured.Variant
                .allSides("nightmare:nmMushPurple")
                .hardness(-1f).resistance(1000f)
                .name("nmMushWallPurple")
                .build(),
                /* 8: mushroomTopFloorPurple      */ BlockMetaMultiTextured.Variant
                .allSides("nightmare:nmMushPurple")
                .hardness(-1f).resistance(1000f)
                .name("nmMushTopPurple")
                .build(),
                /* 9: mushroomCapYellow           */ BlockMetaMultiTextured.Variant
                .allSides("nightmare:nmMushCapYellow")
                .hardness(-1f).resistance(1000f)
                .name("nmMushCapYellow")
                .build(),
                /* 10: mushroomCapWhite           */ BlockMetaMultiTextured.Variant
                .allSides("nightmare:nmMushCapWhite")
                .hardness(-1f).resistance(1000f)
                .name("nmMushCapWhite")
                .build()
        );
        Item.itemsList[mushBlocks.blockID] = new NMItemBlockMeta(mushBlocks.blockID - 256, mushBlocks);

        // Mushroom innards block group
        mushInnards = new BlockMetaMultiTextured(2334, Material.rock,
                /* 0: mushInnardsBreakable         */ BlockMetaMultiTextured.Variant
                .allSides("nightmare:nmMushStemBreakable")
                .hardness(5f).resistance(10f)
                .name("mushInnardsBreakable")
                .build(),
                /* 1: mushInnardsBreakableExplosive */ BlockMetaMultiTextured.Variant
                .allSides("nightmare:nmMushStemBreakable")
                .hardness(2f).resistance(0f)
                .explosive()
                .name("mushInnardsBreakableExplosive")
                .build()
        );
        Item.itemsList[mushInnards.blockID] = new NMItemBlockMeta(mushInnards.blockID - 256, mushInnards);

        mushBookshelf = new BlockMushBookshelf(2344).setHardness(-1f).setResistance(10f).setUnlocalizedName("nmMushBookshelf").setTextureName("nightmare:nmMushBookshelf");
        Item.itemsList[mushBookshelf.blockID] = new NMItemBlock(NMBlocks.mushBookshelf.blockID - 256);

        // Underworld stones
        underStones = new BlockMetaMultiTextured(2345, Material.rock,
                /* 0: voidStone  */ BlockMetaMultiTextured.Variant
                .allSides("nightmare:nmVoidStone")
                .name("nmVoidStone")
                .build(),
                /* 1: lightStone */ BlockMetaMultiTextured.Variant
                .allSides("nightmare:nmLightStone")
                .name("nmLightStone")
                .build()
        );
        Item.itemsList[underStones.blockID] = new NMItemBlockMeta(underStones.blockID - 256, underStones);

        // Misc hell stones group
        hellStones = new BlockMetaMultiTextured(2346, Material.rock,
                /* 0: hellstone */ BlockMetaMultiTextured.Variant
                .allSides("nightmare:hellfire")
                .name("nmHellstone")
                .build()
        );
        Item.itemsList[hellStones.blockID] = new NMItemBlockMeta(hellStones.blockID - 256, hellStones);

        bloodBonesUpgraded = new BloodBoneBlock(2347).setHardness(4f).setTextureName("nightmare:nmBloodBone").setUnlocalizedName("nmBloodBone").setCreativeTab(CreativeTabs.tabBlock).setResistance(200f);
        Item.itemsList[bloodBonesUpgraded.blockID] = new NMItemBlock(NMBlocks.bloodBonesUpgraded.blockID - 256);

        portalCore = new BlockPortalCore(2348).setHardness(4f).setTextureName("nightmare:nmPortalCoreSide").setUnlocalizedName("nmPortalCore").setCreativeTab(CreativeTabs.tabBlock).setResistance(200f);
        Item.itemsList[portalCore.blockID] = new NMItemBlock(NMBlocks.portalCore.blockID - 256);

        honeyCover = new NMBlockGroundLayer(2349, Material.grass).setDropItemID(NMItems.honeyBall.itemID).setHardness(1f).setCreativeTab(CreativeTabs.tabBlock).setResistance(2f).setStepSound(BTWBlocks.clayStepSound).setUnlocalizedName("nmHoneyCover").setTextureName("honey");
        Item.itemsList[honeyCover.blockID] = new NMItemBlock(NMBlocks.honeyCover.blockID - 256);

        customLog = new BlockCustomLog(2350).setCreativeTab(CreativeTabs.tabBlock).setStepSound(Block.soundWoodFootstep).setUnlocalizedName("nmUnderworldLog").setTextureName("nightmare:nmLog").setHardness(1000f).setResistance(1000f);
        Item.itemsList[customLog.blockID] = new ItemMultiTextureTile(customLog.blockID - 256, customLog, BlockCustomLog.woodType).setUnlocalizedName("nmLog");

        blockBloodIngot = new NMBlock(2351, BTWBlocks.soulforgedSteelMaterial).setHardness(20f).setCreativeTab(CreativeTabs.tabBlock).setResistance(10f).setStepSound(BTWBlocks.gemStepSound).setUnlocalizedName("nmBloodIngotBlock").setTextureName("nightmare:nmBloodIngotBlock");
        Item.itemsList[blockBloodIngot.blockID] = new NMItemBlock(blockBloodIngot.blockID - 256);

        blockRefinedDiamondIngot = new NMBlock(2352, Material.iron).setHardness(5f).setCreativeTab(CreativeTabs.tabBlock).setResistance(10f).setStepSound(BTWBlocks.gemStepSound).setUnlocalizedName("nmRefinedDiamondBlock").setTextureName("nightmare:nmRefinedDiamondBlock");
        Item.itemsList[blockRefinedDiamondIngot.blockID] = new NMItemBlock(blockRefinedDiamondIngot.blockID - 256);
        // nether item protection also applies to these components while placed.
        for (Block block : Block.blocksList) {
            if (block != null && Item.itemsList[block.blockID] instanceof com.itlesports.nightmaremode.util.interfaces.INetherItem) {
                block.setFireProperties(0, 0);
            }
        }
        BTWBlocks.bloodWoodLog.setFireProperties(0, 0);
        BTWBlocks.bloodWoodLeaves.setFireProperties(0, 0);

    }

    public static void hideBlocks(){
        if(NightmareMode.devMode) return;

        // hiding by groups instead of individually. again, this is just to keep nosy people from asking me what certain things do
        underworldPortal = (BlockUnderworldPortal) underworldPortal.hideFromEMI().setCreativeTab(null);
        yellowFlowerRoots = yellowFlowerRoots.hideFromEMI().setCreativeTab(null);
        plantMatter       = plantMatter.hideFromEMI().setCreativeTab(null);
        disenchantmentTable = disenchantmentTable.hideFromEMI().setCreativeTab(null);

        underFlowerDirts = (BlockMetaMultiTextured) underFlowerDirts.hideFromEMI().setCreativeTab(null);

        mushBlocks = (BlockMetaMultiTextured) mushBlocks.hideFromEMI().setCreativeTab(null);

        mushInnards = (BlockMetaMultiTextured) mushInnards.hideFromEMI().setCreativeTab(null);

        mushBookshelf = mushBookshelf.hideFromEMI().setCreativeTab(null);

        underStones = (BlockMetaMultiTextured) underStones.hideFromEMI().setCreativeTab(null);

        hellStones = (BlockMetaMultiTextured) hellStones.hideFromEMI().setCreativeTab(null);

        underGrass = (BlockUnderGrass) underGrass.hideFromEMI().setCreativeTab(null);
        underrock        = underrock.hideFromEMI().setCreativeTab(null);
        understoneSmooth = understoneSmooth.hideFromEMI().setCreativeTab(null);
        underCobble      = underCobble.hideFromEMI().setCreativeTab(null);

        portalCore = portalCore.hideFromEMI().setCreativeTab(null);
        honeyCover = honeyCover.hideFromEMI().setCreativeTab(null);
        customLog = customLog.hideFromEMI().setCreativeTab(null);
        bloodBonesUpgraded = bloodBonesUpgraded.hideFromEMI().setCreativeTab(null);
        steelFrame = (BlockSteelFrame) steelFrame.hideFromEMI().setCreativeTab(null);
    }
}
