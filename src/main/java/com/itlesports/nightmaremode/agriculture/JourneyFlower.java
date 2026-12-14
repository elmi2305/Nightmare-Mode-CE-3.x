package com.itlesports.nightmaremode.agriculture;

import com.itlesports.nightmaremode.block.blocks.BlockJourneyFlower;
import net.minecraft.src.Item;

public enum JourneyFlower {
    WATERLEAF("Waterleaf", 0, ChunkAttribute.MOISTURE, ChunkAttribute.ACIDITY, 4),
    WHITEBELL("Whitebell", 0, ChunkAttribute.POROSITY, ChunkAttribute.MOISTURE, 0),
    BOG_FLOWER("BogFlower", 0, ChunkAttribute.ACIDITY, ChunkAttribute.POROSITY, 0),
    PINKBELL("Pinkbell", 0, ChunkAttribute.MOISTURE, null, 0),
    ASHROOT("Ashroot", -1, ChunkAttribute.POROSITY, ChunkAttribute.MOISTURE, 12),
    EMBER_FLOWER("EmberFlower", -1, ChunkAttribute.POTASSIUM, ChunkAttribute.MOISTURE, 0),
    ASH_FERN("AshFern", -1, ChunkAttribute.NITROGEN, null, 0),
    DARK_MUSHROOM("DarkMushroom", 0, ChunkAttribute.ACIDITY, ChunkAttribute.POTASSIUM, 0),
    SUN_GRASS("SunGrass", 0, ChunkAttribute.POTASSIUM, ChunkAttribute.MOISTURE, 0),
    CLIFF_MOSS("CliffMoss", 0, ChunkAttribute.POROSITY, ChunkAttribute.NITROGEN, 0),
    DEEP_KELP("DeepKelp", 0, ChunkAttribute.MOISTURE, ChunkAttribute.POROSITY, 0),
    FROST_FLOWER("FrostFlower", 0, ChunkAttribute.MOISTURE, ChunkAttribute.ACIDITY, 0),
    GLOW_FLOWER("GlowFlower", 0, ChunkAttribute.MOISTURE, ChunkAttribute.POROSITY, 0),
    SNOW_FLOWER("SnowFlower", 0, ChunkAttribute.NITROGEN, ChunkAttribute.ACIDITY, 0),
    DRY_LEAF("DryLeaf", 0, ChunkAttribute.POTASSIUM, ChunkAttribute.MOISTURE, 0),
    MAGMA_BLOSSOM("MagmaBlossom", 0, ChunkAttribute.POTASSIUM, ChunkAttribute.MOISTURE, 0),
    RIME_BELL("RimeBell", 0, ChunkAttribute.MOISTURE, ChunkAttribute.ACIDITY, 0);

    public final String name;
    public final int dimension;
    public final ChunkAttribute likes;
    public final ChunkAttribute dislikes;
    public final int hydration;
    public Item flower;
    public Item seeds;
    public BlockJourneyFlower block;

    JourneyFlower(String name, int dimension, ChunkAttribute likes, ChunkAttribute dislikes, int hydration) {
        this.name = name;
        this.dimension = dimension;
        this.likes = likes;
        this.dislikes = dislikes;
        this.hydration = hydration;
    }

    public int cropBlockId() {
        if (this == MAGMA_BLOSSOM) return 2701;
        if (this == RIME_BELL) return 2702;
        return this.ordinal() <= FROST_FLOWER.ordinal()
                ? 2475 + this.ordinal()
                : 2501 + this.ordinal() - GLOW_FLOWER.ordinal();
    }

    public int flowerItemConstructorId() {
        if (this == MAGMA_BLOSSOM) return 3679;
        if (this == RIME_BELL) return 3681;
        return this.ordinal() <= FROST_FLOWER.ordinal()
                ? 3551 + this.ordinal() * 2
                : 3800 + (this.ordinal() - GLOW_FLOWER.ordinal()) * 2;
    }
}
