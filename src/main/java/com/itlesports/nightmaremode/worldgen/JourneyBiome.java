package com.itlesports.nightmaremode.worldgen;

import btw.util.hardcorespawn.HardcoreSpawnUtils;
import com.itlesports.nightmaremode.agriculture.JourneyFlower;
import com.itlesports.nightmaremode.block.blocks.BlockJourneyLeaves;
import com.itlesports.nightmaremode.block.blocks.BlockJourneyLog;
import com.itlesports.nightmaremode.block.blocks.BlockJourneySapling;
import com.itlesports.nightmaremode.block.blocks.BlockJourneyTerrain;
import com.itlesports.nightmaremode.item.itemblock.NMItemBlock;
import com.itlesports.nightmaremode.mixin.biomegen.BiomeGenBaseAccessor;
import com.itlesports.nightmaremode.mixin.interfaces.BiomeDecoratorAccess;
import net.minecraft.src.*;

public enum JourneyBiome {
    RIVER_MEADOW(34, 2504, "River Meadow", "MeadowSoil", "Willow", 4700, JourneyFlower.WATERLEAF,
            0.08F, 0.22F, 0.70F, 0.95F, 0x82A850, 2, 4, new int[]{3, 3, 2, 1}),
    CHALK_HILLS(35, 2508, "Chalk Hills", "Chalk", "WhiteOak", 4701, JourneyFlower.WHITEBELL,
            0.32F, 0.95F, 0.60F, 0.30F, 0xC9C5A7, 1, 4, new int[]{1, 2, 2, 1}),
    BOG(36, 2512, "Bog", "Peat", "Alder", 4702, JourneyFlower.BOG_FLOWER,
            -0.18F, 0.15F, 0.75F, 1.0F, 0x565645, 3, 4, new int[]{1, 2, 2, 1, 0}),
    MISTY_JUNGLE(37, 2516, "Misty Jungle", "JungleSoil", "TallCedar", 4703, JourneyFlower.GLOW_FLOWER,
            0.24F, 0.66F, 1.15F, 0.95F, 0x588475, 7, 8, new int[]{2, 3, 3, 2, 1}),
    SNOWY_VALLEY(38, 2520, "Snowy Valley", "FrostSoil", "SnowPine", 4704, JourneyFlower.SNOW_FLOWER,
            0.03F, 0.48F, 0.05F, 0.75F, 0xBBD0D7, 3, 6, new int[]{3, 2, 2, 1, 1, 0}),
    DRY_FLATS(39, 2524, "Dry Flats", "PackedSand", "DryPalm", 4705, JourneyFlower.DRY_LEAF,
            0.07F, 0.12F, 1.6F, 0.0F, 0xC69D68, 1, 5, new int[]{0, 3, 2, 1}),
    VOLCANIC_CALDERA(40, 2626, "Volcanic Caldera", "CalderaBasalt", "Ashthorn", 4706, JourneyFlower.MAGMA_BLOSSOM,
            0.23F, 0.55F, 2.0F, 0.0F, 0x743B2B, 1, 4, new int[]{1, 2, 1}),
    GLACIAL_FROSTPEAK(41, 2630, "Glacial Frostpeak", "Froststone", "RimeFir", 4707, JourneyFlower.RIME_BELL,
            0.85F, 1.35F, 0.0F, 0.8F, 0x90C2D5, 2, 7, new int[]{3, 2, 2, 1, 1, 0});

    private final int biomeId;
    private final int terrainId;
    private final String biomeName;
    private final String terrainName;
    private final String treeName;
    private final int barkId;
    private final float minHeight, maxHeight, temperature, rainfall;
    private final int mapColor;
    public final JourneyFlower wildFlower;
    final int treesPerChunk;
    final int trunkHeight;
    final int[] crown;
    Block terrain;
    BlockJourneyLog log;
    Block leaves, sapling;
    private BiomeGenBase biome;

    JourneyBiome(int biomeId, int terrainId, String biomeName, String terrainName, String treeName, int barkId,
                 JourneyFlower wildFlower, float minHeight, float maxHeight, float temperature, float rainfall,
                 int mapColor, int treesPerChunk, int trunkHeight, int[] crown) {
        this.biomeId = biomeId;
        this.terrainId = terrainId;
        this.biomeName = biomeName;
        this.terrainName = terrainName;
        this.treeName = treeName;
        this.barkId = barkId;
        this.wildFlower = wildFlower;
        this.minHeight = minHeight;
        this.maxHeight = maxHeight;
        this.temperature = temperature;
        this.rainfall = rainfall;
        this.mapColor = mapColor;
        this.treesPerChunk = treesPerChunk;
        this.trunkHeight = trunkHeight;
        this.crown = crown;
    }

    public static void registerBlocks() {
        for (JourneyBiome type : values()) {
            type.register();
        }
    }

    private void register() {
        boolean rock = this == CHALK_HILLS || this.isExtreme();
        if (this.isExtreme() && BiomeGenBase.biomeList[this.biomeId] != null)
            throw new IllegalStateException("occupied expedition biome id " + this.biomeId);
        this.terrain = new BlockJourneyTerrain(this.terrainId, rock ? Material.rock : Material.ground);
        this.terrain.setHardness(rock ? 1.3F : 0.6F);
        this.terrain.setStepSound(rock ? Block.soundStoneFootstep : Block.soundGravelFootstep);
        if (rock) this.terrain.setPicksEffectiveOn();
        else this.terrain.setShovelsEffectiveOn();
        this.terrain.setCreativeTab(CreativeTabs.tabBlock);
        setName(this.terrain, "ifhy" + this.terrainName);

        this.log = new BlockJourneyLog(this.terrainId + 1, "ifhy" + this.treeName + "Log", this.baseWood(),
                com.itlesports.nightmaremode.item.NMItems.treeBark(this.barkId, "ifhy" + this.treeName + "Bark", this.baseWood()));
        this.sapling = new BlockJourneySapling(this.terrainId + 3, "ifhy" + this.treeName + "Sapling", this);
        this.leaves = new BlockJourneyLeaves(this.terrainId + 2, "ifhy" + this.treeName + "Leaves");
        this.log.setCreativeTab(CreativeTabs.tabBlock);
        this.sapling.setCreativeTab(CreativeTabs.tabDecorations);
        this.leaves.setCreativeTab(CreativeTabs.tabDecorations);
        for (Block block : new Block[]{this.terrain, this.log, this.leaves, this.sapling}) {
            Item.itemsList[block.blockID] = new NMItemBlock(block.blockID - 256);
        }
        this.biome = new TerrainBiome(this);
    }

    public static void setName(Block block, String name) {
        block.setUnlocalizedName(name).setTextureName("nightmare:" + name);
    }

    public static JourneyBiome at(BiomeGenBase biome) {
        return biome instanceof TerrainBiome gardenBiome ? gardenBiome.type : null;
    }

    int replaceBiome(int originalId) {
        return this.biome == null ? originalId : this.biomeId;
    }

    boolean isExtreme() {
        return this == VOLCANIC_CALDERA || this == GLACIAL_FROSTPEAK;
    }

    public boolean canSpawnAtStart() {
        return !this.isExtreme();
    }

    public boolean hasEdibleGrass() {
        return this != DRY_FLATS && !this.isExtreme();
    }

    public boolean supportsSpawnSurface(int blockId) {
        return blockId == Block.grass.blockID || blockId == this.terrain.blockID
                || this == DRY_FLATS && blockId == Block.sand.blockID;
    }

    public BiomeGenBase biome() {
        return this.biome;
    }

    public boolean supportsTree(int blockId) {
        return blockId == this.terrain.blockID || blockId == Block.grass.blockID || blockId == Block.dirt.blockID
                || this == DRY_FLATS && blockId == Block.sand.blockID;
    }

    public Block saplingBlock() {
        return this.sapling;
    }

    public BlockJourneyLog logBlock() {
        return this.log;
    }

    public int baseWood() {
        return switch (this) {
            case SNOWY_VALLEY, GLACIAL_FROSTPEAK -> 1;
            case MISTY_JUNGLE, DRY_FLATS -> 3;
            default -> 0;
        };
    }

    private static final class TerrainBiome extends BiomeGenBase {
        private final JourneyBiome type;

        TerrainBiome(JourneyBiome type) {
            super(type.biomeId);
            this.type = type;
            this.setBiomeName(type.biomeName);
            this.setColor(type.mapColor);
            this.topBlock = (short)type.terrain.blockID;
            this.fillerBlock = (short)(type == CHALK_HILLS || type == DRY_FLATS || type.isExtreme() ? type.terrain.blockID : Block.dirt.blockID);

            BiomeGenBaseAccessor climate = (BiomeGenBaseAccessor)(BiomeGenBase)this;
            climate.invokeSetMinMaxHeight(type.minHeight, type.maxHeight);
            climate.invokeSetTemperatureRainfall(type.temperature, type.rainfall);
            if (type == SNOWY_VALLEY || type == GLACIAL_FROSTPEAK) this.setEnableSnow();
            if (type == VOLCANIC_CALDERA) {
                climate.invokeSetDisableRain();
                this.spawnableMonsterList.add(new SpawnListEntry(
                        com.itlesports.nightmaremode.entity.outer.EntityCinderSkeleton.class, 30, 1, 2));
            } else if (type == GLACIAL_FROSTPEAK) {
                this.spawnableMonsterList.add(new SpawnListEntry(
                        com.itlesports.nightmaremode.entity.outer.EntityFrostWalkerZombie.class, 30, 1, 2));
            }
            if (type == DRY_FLATS) climate.invokeSetDisableRain();
            if (type == BOG) this.waterColorMultiplier = 0x777450;
            if (type == RIVER_MEADOW) this.waterColorMultiplier = 0x8BC9B5;

            BiomeDecoratorAccess decorator = (BiomeDecoratorAccess)this.theBiomeDecorator;
            decorator.setTreesPerChunk(-999);
            if (!type.hasEdibleGrass()) {
                this.spawnableCreatureList.clear();
            }
            if (!type.canSpawnAtStart()) {
                HardcoreSpawnUtils.blacklistedBiomes.add(this);
            }
            if (type.isExtreme()) {
                decorator.setGrassPerChunk(0);
                this.theBiomeDecorator.generateLakes = false;
                return;
            }
            decorator.setGrassPerChunk(type == RIVER_MEADOW || type == MISTY_JUNGLE ? 10 : 3);
            if (type == DRY_FLATS) {
                decorator.setDeadBushPerChunk(3);
                this.theBiomeDecorator.generateLakes = false;
            }
        }
    }
}
