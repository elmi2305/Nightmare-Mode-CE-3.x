package com.itlesports.nightmaremode.item;

import api.item.tag.Tag;
import btw.block.BTWBlocks;
import btw.item.BTWItems;
import btw.item.BTWTags;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.worldgen.JourneyBiome;
import net.minecraft.src.Block;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import net.minecraft.src.ResourceLocation;


public class NMTags {
    public static final Tag fishingAttachments = Tag.of(loc("fishing_attachments"),
            NMItems.fishingBellUpgrade, NMItems.fishingLureUpgrade, NMItems.fishingAutoReelUpgrade,
            NMItems.rareFishLureUpgrade, NMItems.twinHookUpgrade, NMItems.depthWinchUpgrade, NMItems.wideHookUpgrade);
    public static final Tag sandwichMeats = Tag.of(loc("sandwich_meats"), Item.beefCooked, Item.chickenCooked, Item.porkCooked, BTWItems.cookedMutton, BTWItems.cookedCheval, BTWItems.cookedWolfChop, BTWItems.cookedMysteryMeat, BTWItems.hamAndEggs);
    public static final Tag eclipseDrops = Tag.of(loc("eclipse_drops"),
            NMItems.darksunFragment,
            NMItems.magicFeather,
            NMItems.bloodMilk,
            NMItems.creeperChop,
            NMItems.voidSack,
            NMItems.charredFlesh,
            NMItems.spiderFangs,
            NMItems.fireRod,
            NMItems.waterRod,
            NMItems.sulfur,
            NMItems.creeperTear,
            NMItems.silverLump,
            NMItems.witheredBone,
            NMItems.voidMembrane,
            NMItems.decayedFlesh,
            NMItems.ghastTentacle,
            NMItems.elementalRod,
            NMItems.shadowRod,
            NMItems.speedCoil
    );

    public static final Tag toolStrings = Tag.of(loc("tool_strings"),
            Item.silk,
            BTWItems.hempFibers,
            NMItems.pighideString,
            BTWItems.sinew
    );
    public static final Tag toolStringsWithCrude = Tag.of(loc("tool_strings_with_crude"),
            toolStrings
    ).add(NMItems.crudeString);
    public static final Tag bookLeather = Tag.of(loc("book_leather"),
            BTWItems.cutTannedLeather,
            BTWItems.cutScouredLeather
    );

    public static final Tag choppingBlocks = Tag.of(loc("chopping_blocks"),
            new ItemStack(BTWBlocks.aestheticOpaque.blockID, 1, 13),
            new ItemStack(BTWBlocks.aestheticOpaque.blockID, 1, 12)
    );
    public static final Tag knifeStrings = Tag.of(loc("knife_strings"),
            Item.silk,
            NMItems.pighideString
    );
    public static final Tag netherCompatibleStrings = Tag.of(loc("nether_compatible_strings")
    ).add(NMItems.pighideString).add(Item.silk).add(BTWItems.sinew);
    public static final Tag netherCompatibleSticks = Tag.of(loc("nether_compatible_sticks"),
            Item.stick,
            NMItems.netherStick
    );
    public static final Tag reinforcedIronIngots = Tag.of(loc("reinforced_iron_ingots"),
            NMItems.carbonIronIngot,
            NMItems.reinforcedIronIngot
    );
    public static final Tag netherKilnMasonry = Tag.of(loc("nether_kiln_masonry"),
            BTWTags.stoneBrickItems
    ).add(Item.netherrackBrick);
    public static final Tag netherRailPressurePlates = Tag.of(loc("nether_rail_pressure_plates"),
            BTWTags.stonePressurePlates,
            BTWTags.woodenPressurePlates
    );
    public static final Tag highSpeedCartReinforcements = Tag.of(loc("high_speed_cart_reinforcements"),
            NMItems.tungstenNugget,
            NMItems.azureCeramicPlate
    );
    public static final Tag netherCartFurnaces = Tag.of(loc("nether_cart_furnaces"),
            BTWBlocks.idleLooseOven,
            NMBlocks.hellforge
    );
    public static final Tag stationRailFrames = Tag.of(loc("station_rail_frames"),
            NMItems.ironBrick,
            NMItems.tungstenPlate
    );
    public static final Tag ironTungstenIngots = Tag.of(loc("iron_tungsten_ingots"),
            Item.ingotIron,
            NMItems.carbonIronIngot,
            NMItems.reinforcedIronIngot,
            NMItems.tungstenIngot
    );
    public static final Tag ironTungstenNuggets = Tag.of(loc("iron_tungsten_nuggets"),
            BTWItems.ironNugget,
            NMItems.carbonIronNugget,
            NMItems.tungstenNugget
    );
    public static final Tag ironRailNuggets = Tag.of(loc("iron_rail_nuggets"),
            BTWItems.ironNugget,
            NMItems.carbonIronNugget
    );
    public static final Tag netherSignalBinders = Tag.of(loc("nether_signal_binders"),
            NMItems.azureSalt,
            NMItems.searingSilverScale
    );
    public static final Tag hammers = Tag.of(loc("hammers"),
            NMItems.woodHammer,
            NMItems.stoneHammer,
            NMItems.ironHammer,
            NMItems.diamondHammer,
            NMItems.goldHammer,
            NMItems.steelHammer,
            NMItems.netherrackHammer,
            NMItems.tungstenHammer,
            NMItems.cobaltHammer,
            NMItems.platinumHammer,
            NMItems.coresteelHammer,
            NMItems.deadzoneHammer,
            NMItems.phaseSteelHammer,
            NMItems.tempersteelHammer
    );
    public static final Tag anvils = Tag.of(loc("anvils"),
            net.minecraft.src.Block.anvil,
            NMBlocks.stoneAnvil,
            NMBlocks.lithiumAnvil,
            NMBlocks.ironAnvil,
            NMBlocks.diamondAnvil,
            NMBlocks.netherrackAnvil,
            NMBlocks.coresteelAnvil,
            NMBlocks.platinumAnvil
    );

    private static ResourceLocation loc(String name) {
        return new ResourceLocation("nightmare", name);
    }


    public static void initTags(){
        BTWTags.shears.addIgnoringMeta(NMItems.tungstenShears);
        BTWTags.fishingRods.addIgnoringMeta(NMItems.tungstenFishingRod, NMItems.tungstenFishingRodBaited);
        for (JourneyBiome biome : JourneyBiome.values()) {
            Block log = biome.logBlock();
            if (!BTWTags.logs.test(new ItemStack(log))) BTWTags.logs.add(log);
        }
    }
}
