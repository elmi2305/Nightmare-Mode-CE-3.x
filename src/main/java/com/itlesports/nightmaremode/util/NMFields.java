package com.itlesports.nightmaremode.util;

import net.minecraft.src.Icon;
import java.util.UUID;

// a collection of static fields used around the codebase
public class NMFields {
    public static final double SOLAR_RADIATION_HEIGHT = 120.0D;
    public static final UUID SKILL_MOVEMENT_SPEED_ID = UUID.fromString("d4b548c6-c2ee-4d22-a714-d95095210c50");

    // mod ID
    public static final String modID = "nightmare";

    // dimension
    public static final int UNDERWORLD_DIMENSION = 2;

    // color (hexadecimal)
    public static final int CRIMSON_COLOR = 0xD81F1F;

    // creeper variants
    public static final int PACKET_CREEPER_FIRE = 18;
    public static final int PACKET_CREEPER_OBSIDIAN = 19;
    public static final int PACKET_CREEPER_SUPERCRITICAL = 20;
    public static final int PACKET_CREEPER_DUNG = 21;
    public static final int PACKET_CREEPER_LIGHTNING = 22;
    public static final int PACKET_CREEPER_FLOWER = 23;
    public static final int PACKET_CREEPER_VOID = 24;
    public static final int PACKET_CREEPER_GEL = 25;
    public static final int PACKET_CREEPER_GLITCH = 26;

    // other entities
    public static final int PACKET_SPORE = 40; // EntityPollenCloud
    public static final int PACKET_BLACKHOLE = 41; // EntityBlackHole
    public static final int PACKET_BLOOD_ALTAR = 42; // EntityBloodAltar
    public static final int PACKET_RITUAL_ENTITY = 43; // EntityRitualPortal
    public static final int PACKET_RIFT = 44; // EntityRift

    // vehicle types
    public static final int VEHICLE_SPORE = 2300;
    public static final int VEHICLE_MAGIC = 2301;

    // skeleton types
    public static final int SKELETON_WITHER = 1;
    public static final int SKELETON_ICE = 2;
    public static final int SKELETON_FIRE = 3;
    public static final int SKELETON_ENDER = 4;
    public static final int SKELETON_JUNGLE = 5;
    public static final int SKELETON_SUPERCRITICAL = 6;
    public static final int SKELETON_LIGHTNING = 7;
    public static final int SKELETON_ICE_OUTER = 8;
    public static final int SKELETON_INFERNO_OUTER = 9;

    // blaze types
    public static final int BLAZE_SHADOW = 1;
    public static final int BLAZE_AQUA = 2;

    // custom flower names
    public static final String[] FLOWER_NAMES = {"dandelion", "dandelion2", "dandelion3", "dandelion4", "dandelion5", "hellFlower", "voidShrub", "dandelion8"};

    // portal ritual duration
    public static final int UW_PORTAL_DURATION = 20 * 65;

    // world state ints for readability
    public static final int PREHARDMODE = 0;
    public static final int HARDMODE = 1;
    public static final int POSTWITHER = 2;
    public static final int POSTDRAGON = 3;

    // slime types
    public static final int SLIME_HONEY = 0;
    public static final int SLIME_VOID = 1;

    // food and hunger related
    public static final int MAX_FOOD_FROM_FRUITS = 90;
    public static final int MAX_HEALTH_FROM_FRUITS = 30;

    // sanity
    public static final double MAX_SANITY = 2000.0;
    public static final double CRITICAL_SANITY = 1500.0;

    // sanity drain
    public static final double LIGHT_DRAIN_MULTIPLIER = 0.02;
    public static final double HEIGHT_DRAIN_MULTIPLIER = 0.012;
    public static final double BIOME_DRAIN_MULTIPLIER = 0.04;
    public static final double ENEMY_DRAIN_MULTIPLIER = 0.015;

    // cached item IDs (kept above 4095 and clear of Accessories addon 2600..2720)
    public static final int ITEM_WASHED_IRON = 4808;
    public static final int ITEM_STOMPED_CRUSHED_IRON = 4809;

    // Knowledge books use one item ID; these zero-based metadata pools control structure loot.
    public static final int KNOWLEDGE_BOOK_COUNT = 8;
    public static final int[] KNOWLEDGE_BOOKS_DESERT_TEMPLE = {0, 1, 2};
    public static final int[] KNOWLEDGE_BOOKS_MINESHAFT = {1, 2, 3, 4};
    public static final int[] KNOWLEDGE_BOOKS_DUNGEON = {0, 1, 2, 3, 4, 5};
    public static final int[] KNOWLEDGE_BOOKS_NETHER_FORTRESS = {4, 5, 6, 7};
    public static final int[] KNOWLEDGE_BOOKS_OCEAN_TEMPLE = {0, 1, 2}; // TODO: initialize
    public static final int[] KNOWLEDGE_BOOKS_NETHER_TEMPLE = {0, 1, 2}; // TODO: initialize

    // cached block IDs - only add here if a NMProgressiveCraftItem needs to reference a block ID
    public static final int BLOCK_IRON_BLOOM = 2403;
    public static final int BLOCK_STONE_ANVIL = 2404;
    public static final int BLOCK_DIAMOND_ANVIL = 2405;
    public static final int BLOCK_DRYING_GRASS = 2410;
    public static final int BLOCK_CRUDE_BEDROLL = 2460;
    public static final int BLOCK_TUNGSTEN_ORE = 2411;
    public static final int BLOCK_NETHER_WORKBENCH = 2412;
    public static final int BLOCK_NETHER_SHRUB = 2413;
    public static final int BLOCK_NETHERRACK_ANVIL = 2414;
    public static final int BLOCK_IRON_ANVIL = 2436;
    public static final int BLOCK_TERRAIN_EXTRACTOR = 2438;
    public static final int BLOCK_CARBURIZED_IRON_BLOOM = 2447;
    public static final int BLOCK_WOOD_CUP = 2461;
    public static final int BLOCK_CUP_OF_SAP = 2462;
    public static final int BLOCK_THICKENED_SAP = 2463;
    public static final int BLOCK_DIRTY_WOOD_CUP = 2490;
    public static final int BLOCK_CLAY_CUP = 2491;
    public static final int BLOCK_DIRTY_CLAY_CUP = 2492;
    public static final int BLOCK_RAW_CLAY_CUP = 2493;
    public static final int BLOCK_WATERLEAF_TEA = 2494;
    // icons - registered in TextureMapMixin
    public static Icon ICON_SLURRY;
    public static Icon ICON_BRINE;
    public static Icon ICON_ACID;
    public static Icon ICON_HEAT_1;
    public static Icon ICON_HEAT_2;
    public static Icon ICON_HEAT_3;
    public static Icon ICON_STIRRING;
    public static Icon ICON_SKILL_REQUIREMENT_BACKGROUND;

}
