package com.itlesports.nightmaremode.agriculture;

import btw.block.BTWBlocks;
import btw.block.blocks.AestheticOpaqueEarthBlock;
import btw.block.blocks.GearBoxBlock;
import btw.block.blocks.MillstoneBlock;
import btw.block.blocks.SawBlock;
import btw.block.tileentity.MillstoneTileEntity;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.block.blocks.BlockBloodSaw;
import com.itlesports.nightmaremode.block.tileEntities.CisternDrainTileEntity;
import com.itlesports.nightmaremode.block.tileEntities.MinerDrillTileEntity;
import com.itlesports.nightmaremode.block.tileEntities.ObsidianMillstoneTileEntity;
import com.itlesports.nightmaremode.block.tileEntities.TerrainExtractorTileEntity;
import com.itlesports.nightmaremode.network.PollutionVisualNet;
import com.itlesports.nightmaremode.util.EasyBalance;
import com.itlesports.nightmaremode.util.interfaces.ChunkAttributesAccess;
import net.minecraft.src.Block;
import net.minecraft.src.Chunk;
import net.minecraft.src.ChunkCoordIntPair;
import net.minecraft.src.MathHelper;
import net.minecraft.src.World;
import net.minecraft.src.TileEntity;

/** Persistent, non-random industrial pollution for actively ticking chunks. */
public final class ChunkPollutionManager {
    public static final float GRASS_STOPS_SPREADING = 1000.0F;
    public static final float GRASS_DECAYS = 1800.0F;
    public static final float BLIGHT_STARTS = 2600.0F;
    public static final float BIOLOGICAL_DAMAGE = 4000.0F;
    public static final float GEARBOX_FAILURE = 7000.0F;
    public static final float PASSIVE_DRAIN_PER_TICK = 0.0125F;
    /** Pollution above this level slowly diffuses into loaded cardinal-neighbor chunks. */
    public static final float PASSIVE_SPREAD_THRESHOLD = 500.0F;
    private static final float CLIENT_SYNC_INTERVAL = 100.0F;
    /** Attribute loss per second for each pollution point above the spread threshold. */
    private static final float ATTRIBUTE_DAMAGE_PER_EXCESS_POLLUTION = 0.0002F;
    private static final float VEGETATION_DECAY_BASE_CHANCE = 0.10F;
    private static final float VEGETATION_DECAY_CHANCE_PER_POLLUTION = 0.00018F;
    private static final float MAX_VEGETATION_DECAY_CHANCE = 0.75F;
    private static final float NEIGHBOR_SHARE = 0.15F;
    private static final float PASSIVE_SPREAD_FRACTION = 0.01F;

    private ChunkPollutionManager() {}

    public static float get(World world, int x, int z) {
        return ChunkAttributeManager.get(world, x, z).getPollution();
    }

    public static boolean isAtLeast(World world, int x, int z, float threshold) {
        return get(world, x, z) >= threshold;
    }

    /** Chance for one vegetation random tick to advance decay in a polluted chunk. */
    public static float getVegetationDecayChance(float pollution) {
        if (pollution < PASSIVE_SPREAD_THRESHOLD) return 0.0F;
        return Math.min(MAX_VEGETATION_DECAY_CHANCE,
                VEGETATION_DECAY_BASE_CHANCE
                        + (pollution - PASSIVE_SPREAD_THRESHOLD) * VEGETATION_DECAY_CHANCE_PER_POLLUTION);
    }

    /** Adds pollution only when the source can reach the surface in the overworld. */
    public static void pollute(World world, int x, int y, int z, float amount) {
        if (world == null || world.isRemote || amount <= 0.0F || !canReachSurface(world, x, y, z)) return;
        amount = EasyBalance.pollution(amount) * (1.0F - Math.max(0.0F, Math.min(0.50F,
                com.itlesports.nightmaremode.skill.SkillHandler.getWorldData(world).globalPollutionReduction)));
        addToChunk(world, x >> 4, z >> 4, amount);
        float spill = amount * NEIGHBOR_SHARE;
        if (spill <= 0.0F) return;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                if ((dx == 0 && dz == 0) || (dx != 0 && dz != 0)) continue;
                int chunkX = (x >> 4) + dx;
                int chunkZ = (z >> 4) + dz;
                if (world.isChunkActive(chunkX, chunkZ)) addToChunk(world, chunkX, chunkZ, spill);
            }
        }
    }

    public static void tickLoadedChunks(World world) {
        for (ChunkCoordIntPair coords : world.getActiveChunksCoordsList()) {
            if (!world.isChunkActive(coords.chunkXPos, coords.chunkZPos)) continue;
            Chunk chunk = world.getChunkFromChunkCoords(coords.chunkXPos, coords.chunkZPos);
            ChunkAttributes attributes = ((ChunkAttributesAccess)chunk).nightmareMode$getChunkAttributes();
            if (!attributes.belongsTo(chunk.xPosition, chunk.zPosition, world.provider.dimensionId)) continue;
            if (attributes.getPollution() <= 0.0F) continue;
            erodeSoilAttributes(attributes);
            attributes.addPollution(-PASSIVE_DRAIN_PER_TICK * 20.0F);
            spreadPassively(world, chunk, attributes);
            boolean visualBandChanged = updateVisualBand(attributes);
            float pollution = attributes.getPollution();
            if (visualBandChanged || Float.isNaN(attributes.getLastClientSyncedPollution())
                    || Math.abs(pollution - attributes.getLastClientSyncedPollution()) >= CLIENT_SYNC_INTERVAL) {
                PollutionVisualNet.broadcastPollution(world, chunk.xPosition, chunk.zPosition, attributes.getPollution());
                attributes.setLastClientSyncedPollution(pollution);
            }
            chunk.setChunkModified();
            if (attributes.getPollution() >= BLIGHT_STARTS && world.rand.nextInt(20) == 0) {
                seedBlight(world, chunk.xPosition * 16 + 8, 64, chunk.zPosition * 16 + 8);
            }
        }
    }

    public static void tickBlight(World world, int x, int y, int z) {
        if (world.isRemote) return;
        int meta = world.getBlockMetadata(x, y, z);
        if (meta < 0 || meta > 5) return;
        float pollution = get(world, x, z);
        if (pollution < BLIGHT_STARTS) {
            if (meta == 0) world.setBlockWithNotify(x, y, z, Block.dirt.blockID);
            else if (meta == 1 || meta == 3) world.setBlockAndMetadataWithNotify(x, y, z, BTWBlocks.aestheticEarth.blockID, 0);
            else world.setBlockAndMetadataWithNotify(x, y, z, BTWBlocks.aestheticEarth.blockID, 1);
            return;
        }

        int stage = pollution >= GEARBOX_FAILURE ? 1 : 0;
        if (meta < stage) world.setBlockMetadataWithNotify(x, y, z, stage);
        if (world.rand.nextInt(3) != 0) return;
        int targetX = x + world.rand.nextInt(3) - 1;
        int targetY = y + world.rand.nextInt(3) - 1;
        int targetZ = z + world.rand.nextInt(3) - 1;
        int targetId = world.getBlockId(targetX, targetY, targetZ);
        if ((targetId == Block.dirt.blockID || targetId == Block.grass.blockID)
                && Block.lightOpacity[world.getBlockId(targetX, targetY + 1, targetZ)] <= 2) {
            world.setBlockAndMetadataWithNotify(targetX, targetY, targetZ, BTWBlocks.aestheticEarth.blockID, stage);
            // Blight carries a little contamination across a chunk boundary.
            if ((targetX >> 4) != (x >> 4) || (targetZ >> 4) != (z >> 4)) {
                pollute(world, targetX, targetY, targetZ, 35.0F);
            }
        }
    }

    public static void seedBlight(World world, int x, int y, int z) {
        if (world.isRemote || world.provider.dimensionId != 0 || get(world, x, z) < BLIGHT_STARTS) return;
        for (int attempt = 0; attempt < 6; ++attempt) {
            int targetX = x + world.rand.nextInt(17) - 8;
            int targetZ = z + world.rand.nextInt(17) - 8;
            int targetY = world.getHeightValue(targetX, targetZ) - 1;
            int id = world.getBlockId(targetX, targetY, targetZ);
            if (id == Block.dirt.blockID || id == Block.grass.blockID) {
                world.setBlockAndMetadataWithNotify(targetX, targetY, targetZ, BTWBlocks.aestheticEarth.blockID, 0);
                return;
            }
        }
    }

    public static void affectGearbox(World world, int x, int y, int z, GearBoxBlock gearbox) {
        if (gearbox instanceof com.itlesports.nightmaremode.block.blocks.ReinforcedGearBoxBlock) return;
        float pollution = get(world, x, z);
        if (pollution >= BIOLOGICAL_DAMAGE && world.rand.nextInt(3) == 0) {
            world.spawnParticle("largesmoke", x + 0.5D, y + 0.8D, z + 0.5D, 0.0D, 0.03D, 0.0D);
        }
        if (pollution >= GEARBOX_FAILURE && world.rand.nextInt(80) == 0) gearbox.breakGearBox(world, x, y, z);
    }

    /** Pollution leaves persistent, broad soil damage rather than only temporary crop effects. */
    private static void erodeSoilAttributes(ChunkAttributes attributes) {
        float damage = (attributes.getPollution() - PASSIVE_SPREAD_THRESHOLD)
                * ATTRIBUTE_DAMAGE_PER_EXCESS_POLLUTION;
        if (damage <= 0.0F) return;
        for (ChunkAttribute attribute : ChunkAttribute.values()) {
            attributes.consume(attribute, damage);
        }
    }

    /** Human-readable source rate for the mechanical wrench. */
    public static String getSourceDescription(World world, int x, int y, int z) {
        Block block = Block.blocksList[world.getBlockId(x, y, z)];
        TileEntity tile = world.getBlockTileEntity(x, y, z);
        if (block instanceof MillstoneBlock && tile instanceof MillstoneTileEntity millstone) {
            if (!millstone.isGrinding()) return "Pollution: idle";
            float amount = millstone.stackMilling != null && millstone.stackMilling.itemID == Block.netherrack.blockID ? 12.0F : 2.0F;
            if (block instanceof com.itlesports.nightmaremode.block.blocks.AlloyMillstoneBlock alloy) amount *= alloy.pollutionFactor();
            else if (millstone instanceof ObsidianMillstoneTileEntity) amount *= 0.3F;
            return String.format("Pollution: %.1f / second while milling", amount);
        }
        if (block instanceof com.itlesports.nightmaremode.block.blocks.AlloyBloodSawBlock) return "Pollution: 0 / block | 0 / creature killed";
        if (block instanceof BlockBloodSaw) return "Pollution: 0 / block | 10 / creature killed";
        if (block instanceof com.itlesports.nightmaremode.block.blocks.AlloySawBlock saw) {
            return String.format("Pollution: %.0f / block | %.0f / creature killed", saw.tier.blockPollution, saw.tier.killPollution);
        }
        if (block instanceof SawBlock) return "Pollution: 6 / block | 45 / creature killed";
        if (tile instanceof MinerDrillTileEntity drill) {
            float amount = switch (drill.getMachineTier()) { case 1 -> 90.0F; case 2 -> 55.0F; case 3 -> 25.0F; default -> 0.0F; };
            return String.format("Pollution: %.0f / coal consumed", amount);
        }
        if (tile instanceof TerrainExtractorTileEntity extractor) {
            return String.format(java.util.Locale.ROOT, "%s in chunk: %.3f",
                    extractor.getFieldName(), extractor.getMonitoredValue());
        }
        if (tile instanceof CisternDrainTileEntity) return "Pollution: 2-50 / fluid drain";
        if (block == Block.fire) return "Pollution: 0.4 / flammable block burned (0.6 on hibachi)";
        if (block == BTWBlocks.stokedFire) return "Pollution: 1 / flammable block burned";
        return null;
    }

    private static boolean canReachSurface(World world, int x, int y, int z) {
        return world.provider.dimensionId != 0 || y >= 40 || world.canBlockSeeTheSky(x, y, z);
    }

    /**
     * Moves pollution, rather than creating it, so heavily polluted chunks cannot remain isolated
     * while their surroundings stay clean. Chunks at or below the threshold retain their baseline.
     */
    private static void spreadPassively(World world, Chunk source, ChunkAttributes attributes) {
        float excess = attributes.getPollution() - PASSIVE_SPREAD_THRESHOLD;
        if (excess <= 0.0F) return;

        float transferred = excess * PASSIVE_SPREAD_FRACTION;
        int activeNeighbors = 0;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                if ((dx == 0 && dz == 0) || (dx != 0 && dz != 0)) continue;
                if (world.isChunkActive(source.xPosition + dx, source.zPosition + dz)) ++activeNeighbors;
            }
        }
        if (activeNeighbors == 0) return;

        float share = transferred / activeNeighbors;
        attributes.addPollution(-transferred);
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                if ((dx == 0 && dz == 0) || (dx != 0 && dz != 0)) continue;
                int neighborX = source.xPosition + dx;
                int neighborZ = source.zPosition + dz;
                if (world.isChunkActive(neighborX, neighborZ)) addToChunk(world, neighborX, neighborZ, share);
            }
        }
    }

    private static boolean updateVisualBand(ChunkAttributes attributes) {
        byte band = PollutionVisualNet.getBand(attributes.getPollution());
        byte previousBand = attributes.getPollutionVisualBand();
        if (band == previousBand) return false;
        attributes.setPollutionVisualBand(band);
        return previousBand >= 0;
    }

    private static void addToChunk(World world, int chunkX, int chunkZ, float amount) {
        Chunk chunk = world.getChunkFromChunkCoords(chunkX, chunkZ);
        ChunkAttributeManager.get(chunk).addPollution(amount);
        chunk.setChunkModified();
    }
}
