package com.itlesports.nightmaremode.block.blocks;

import btw.block.BTWBlocks;
import com.itlesports.nightmaremode.agriculture.ChunkAttribute;
import com.itlesports.nightmaremode.agriculture.ChunkAttributeManager;
import com.itlesports.nightmaremode.agriculture.ChunkAttributes;
import com.itlesports.nightmaremode.agriculture.ChunkPollutionManager;
import com.itlesports.nightmaremode.agriculture.JourneyFlower;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.item.items.ItemScythe;
import com.itlesports.nightmaremode.util.NMFields;
import com.itlesports.nightmaremode.worldgen.JourneyBiome;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

import java.util.Random;

public final class BlockJourneyFlower extends BlockFlower {
    public static final int MATURE = 2;
    public static final int WILD = 3;
    private final JourneyFlower flower;
    @Environment(EnvType.CLIENT) private Icon[] stages;

    public BlockJourneyFlower(int id, JourneyFlower flower) {
        super(id, Material.plants);
        this.flower = flower;
        this.setTickRandomly(true);
        this.setHardness(0.2F);
        this.setStepSound(Block.soundGrassFootstep);
        this.setCreativeTab(CreativeTabs.tabDecorations);
        this.setUnlocalizedName("ifhy" + flower.name + "Crop");
        this.setTextureName("nightmare:ifhy" + flower.name + "Crop");
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return super.canPlaceBlockAt(world, x, y, z) && (this.canPlant(world, x, y, z) || this.canGenerate(world, x, y, z));
    }

    @Override @Environment(EnvType.CLIENT)
    public void getSubBlocks(int id, CreativeTabs tab, java.util.List variants) {
        variants.add(new ItemStack(id, 1, WILD));
    }

    public boolean canPlant(World world, int x, int y, int z) {
        if (y < 1 || !world.isAirBlock(x, y, z)) return false;
        int soil = world.getBlockId(x, y - 1, z);
        if (soil == BTWBlocks.planter.blockID) return world.getBlockMetadata(x, y - 1, z) != 0;
        return this.flower.dimension == world.provider.dimensionId && isFarmland(soil);
    }

    private static boolean isFarmland(int id) {
        return id == Block.tilledField.blockID || id == BTWBlocks.farmland.blockID || id == BTWBlocks.fertilizedFarmland.blockID
                || id == NMBlocks.netherFarmland.blockID;
    }

    public boolean canGenerate(World world, int x, int y, int z) {
        if (y < 1 || this.flower.dimension != world.provider.dimensionId) return false;
        if (this.flower == JourneyFlower.DEEP_KELP) {
            return world.getBlockId(x, y, z) == Block.waterStill.blockID && world.getBlockMetadata(x, y, z) == 0
                    && this.canGrowWild(world, x, y, z);
        }
        boolean clear = world.isAirBlock(x, y, z)
                || (this.flower == JourneyFlower.SNOW_FLOWER || this.flower == JourneyFlower.FROST_FLOWER || this.flower == JourneyFlower.RIME_BELL)
                && world.getBlockId(x, y, z) == Block.snow.blockID && world.getBlockMetadata(x, y, z) == 0;
        return clear && this.canGrowWild(world, x, y, z);
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        if (y < 1) return false;
        int soil = world.getBlockId(x, y - 1, z);
        if (soil == BTWBlocks.planter.blockID) return world.getBlockMetadata(x, y - 1, z) != 0;
        if (this.flower.dimension != world.provider.dimensionId) return false;
        if (isFarmland(soil)) return true;
        return world.getBlockMetadata(x, y, z) == WILD && this.canGrowWild(world, x, y, z);
    }

    private boolean canGrowWild(World world, int x, int y, int z) {
        int soil = world.getBlockId(x, y - 1, z);
        if (world.provider.dimensionId == 0) {
            JourneyBiome biome = JourneyBiome.at(world.getBiomeGenForCoords(x, z));
            if (biome != null && biome.wildFlower == this.flower && biome.supportsTree(soil)) return true;
        }
        return switch (this.flower) {
            case ASHROOT, EMBER_FLOWER, ASH_FERN -> soil == Block.netherrack.blockID;
            case DARK_MUSHROOM -> soil == NMBlocks.underGrass.blockID || soil == NMBlocks.underFlowerDirts.blockID
                    || soil == Block.grass.blockID || soil == Block.dirt.blockID;
            case SUN_GRASS -> soil == Block.sand.blockID || soil == Block.sandStone.blockID;
            case CLIFF_MOSS -> soil == Block.stone.blockID;
            case MAGMA_BLOSSOM, RIME_BELL -> false; // Only matching expedition biome substrates, handled above.
            case DEEP_KELP -> (soil == Block.stone.blockID || soil == Block.gravel.blockID || soil == Block.sand.blockID)
                    && world.getBlockMaterial(x, y + 1, z) == Material.water;
            case FROST_FLOWER -> soil == Block.snow.blockID || soil == Block.blockSnow.blockID || soil == Block.ice.blockID
                    || soil == Block.grass.blockID || soil == Block.dirt.blockID;
            default -> soil == Block.grass.blockID || soil == Block.dirt.blockID;
        };
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        super.updateTick(world, x, y, z, random);
        if (world.isRemote || world.getBlockId(x, y, z) != this.blockID || !canGrow(world, x, z)) return;
        int stage = world.getBlockMetadata(x, y, z);
        if (stage < MATURE) {
            if (random.nextFloat() < this.growthChance(world, x, z, 0.34F)) {
                world.setBlockMetadataWithNotify(x, y, z, stage + 1, 2);
            }
            return;
        }
        if (this.flower.dimension == world.provider.dimensionId
                && random.nextFloat() < this.growthChance(world, x, z, 0.14F)) {
            this.spread(world, x, y, z, random);
        }
    }

    private static boolean canGrow(World world, int x, int z) {
        return !ChunkPollutionManager.isAtLeast(world, x, z, ChunkPollutionManager.GRASS_STOPS_SPREADING);
    }

    private float growthChance(World world, int x, int z, float base) {
        ChunkAttributes attributes = ChunkAttributeManager.get(world, x, z);
        float preference = attributes.get(this.flower.likes);
        if (this.flower.dislikes != null) preference -= attributes.get(this.flower.dislikes) * 0.65F;
        return base * Math.max(0.30F, 0.65F + preference);
    }

    private void spread(World world, int x, int y, int z, Random random) {
        JourneyFlower mate = null;
        int nearby = 0;
        for (int dx = -5; dx <= 5; ++dx) {
            for (int dz = -5; dz <= 5; ++dz) {
                if (dx * dx + dz * dz > 25 || dx == 0 && dz == 0) continue;
                if (!world.blockExists(x + dx, y, z + dz)) continue;
                Block block = Block.blocksList[world.getBlockId(x + dx, y, z + dz)];
                if (!(block instanceof BlockJourneyFlower other)
                        || world.getBlockMetadata(x + dx, y, z + dz) < MATURE) continue;
                ++nearby;
                if (isPinkbellPair(this.flower, other.flower)) mate = other.flower;
                else if (mate == null && this.flower == other.flower) mate = this.flower;
            }
        }
        if (mate == null || nearby >= 10) return;
        for (int attempt = 0; attempt < 5; ++attempt) {
            int targetX = x + random.nextInt(7) - 3;
            int targetZ = z + random.nextInt(7) - 3;
            if (!world.blockExists(targetX, y, targetZ) || !world.isAirBlock(targetX, y, targetZ)
                    || !isFarmland(world.getBlockId(targetX, y - 1, targetZ))
                    || !canGrow(world, targetX, targetZ)) continue;
            JourneyFlower offspring = this.flower;
            if (mate != this.flower) {
                float moisture = ChunkAttributeManager.get(world, targetX, targetZ).get(ChunkAttribute.MOISTURE);
                if (random.nextFloat() >= 0.32F + 0.38F * moisture) return;
                offspring = JourneyFlower.PINKBELL;
            }
            world.setBlock(targetX, y, targetZ, offspring.block.blockID, 0, 3);
            return;
        }
    }

    private static boolean isPinkbellPair(JourneyFlower first, JourneyFlower second) {
        return first == JourneyFlower.WHITEBELL && second == JourneyFlower.BOG_FLOWER
                || first == JourneyFlower.BOG_FLOWER && second == JourneyFlower.WHITEBELL;
    }

    @Override
    public int idDropped(int metadata, Random random, int fortune) {
        return metadata >= MATURE ? this.flower.flower.itemID : this.flower.seeds.itemID;
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int metadata) {
        ItemStack tool = player.getCurrentEquippedItem();
        if (metadata >= MATURE && tool != null && tool.getItem() instanceof ItemScythe) {
            this.dropBlockAsItem_do(world, x, y, z, new ItemStack(this.flower.seeds, 2));
            return;
        }
        super.harvestBlock(world, player, x, y, z, metadata);
    }

    @Override public String getModId() { return NMFields.modID; }

    @Override @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        this.stages = new Icon[3];
        for (int i = 0; i < this.stages.length; i++) {
            this.stages[i] = register.registerIcon("nightmare:ifhy" + this.flower.name + "Crop_stage_" + i);
        }
        this.blockIcon = this.stages[MATURE];
    }

    @Override @Environment(EnvType.CLIENT)
    public Icon getIcon(int side, int metadata) {
        return this.stages[Math.min(MATURE, metadata)];
    }
}
