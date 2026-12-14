package com.itlesports.nightmaremode.world;

import com.itlesports.nightmaremode.mixin.AnvilChunkLoaderAccess;
import com.itlesports.nightmaremode.mixin.ChunkProviderServerAccess;
import com.itlesports.nightmaremode.mixin.WorldServerAccess;
import net.minecraft.src.*;

import java.util.*;

final class ChunkRegeneration {
    private ChunkRegeneration() {}

    static void replace(WorldServer world, AnvilChunkLoaderAccess loader, Set<ChunkCoordIntPair> batch)
            throws Exception {
        world.checkSessionLock();
        // population spills across chunk boundaries. generate the surrounding terrain in memory
        // with the dimension's normal provider, then import only the requested chunks.
        WorldServer scratch = new WorldServer(world.getMinecraftServer(), new SaveHandlerMP() {
            @Override public WorldInfo loadWorldInfo() {
                return new DerivedWorldInfo(world.getWorldInfo());
            }
        }, world.getWorldInfo().getWorldName(), world.provider.dimensionId,
                new WorldSettings(world.getWorldInfo()), new Profiler(), world.getMinecraftServer().getLogAgent());
        scratch.difficultySetting = world.difficultySetting;
        for (ChunkCoordIntPair p : batch) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    scratch.theChunkProviderServer.loadChunk(p.chunkXPos + dx, p.chunkZPos + dz);
                }
            }
        }

        List<Chunk> replacements = new ArrayList<>();
        for (ChunkCoordIntPair p : batch) {
            Chunk generated = scratch.getChunkFromChunkCoords(p.chunkXPos, p.chunkZPos);
            if (!generated.isTerrainPopulated) throw new IllegalStateException("Incomplete terrain at " + p);
            NBTTagCompound tag = new NBTTagCompound();
            loader.nm$writeChunk(generated, scratch, tag);
            // anvil includes a two-block margin in saved ticks. transfer exact coordinates below.
            tag.removeTag("TileTicks");
            replacements.add(loader.nm$readChunk(world, tag));
        }

        WorldServerAccess ticks = (WorldServerAccess)world;
        ticks.nm$pendingTickListEntriesTreeSet().removeIf(t -> {
            if (!inside(batch, t)) return false;
            ticks.nm$pendingTickListEntriesHashSet().remove(t);
            return true;
        });
        for (NextTickListEntry t : ((WorldServerAccess)scratch).nm$pendingTickListEntriesTreeSet()) {
            if (inside(batch, t)) world.scheduleBlockUpdateFromLoad(t.xCoord, t.yCoord, t.zCoord,
                    t.blockID, (int)(t.scheduledTime - scratch.getTotalWorldTime()), t.priority);
        }
        for (ChunkLoaderData.LoaderPosition pos : new ArrayList<>(ChunkLoaderManager.getLoaders(world))) {
            if (pos.dimension == world.provider.dimensionId && batch.contains(new ChunkCoordIntPair(pos.chunkX, pos.chunkZ)))
                ChunkLoaderManager.removeLoader(world, pos.x, pos.y, pos.z);
        }
        for (Chunk chunk : replacements) install(world, chunk);
    }

    private static boolean inside(Set<ChunkCoordIntPair> batch, NextTickListEntry tick) {
        return batch.contains(new ChunkCoordIntPair(tick.xCoord >> 4, tick.zCoord >> 4));
    }

    private static void install(WorldServer world, Chunk chunk) throws Exception {
        ChunkProviderServerAccess provider = (ChunkProviderServerAccess)world.theChunkProviderServer;
        int x = chunk.xPosition, z = chunk.zPosition;
        long key = ChunkCoordIntPair.chunkXZ2Int(x, z);
        Chunk old = (Chunk)provider.nm$loadedChunkHashMap().getValueByKey(key);
        chunk.setChunkModified();
        if (old != null) {
            List<EntityPlayer> players = new ArrayList<>();
            for (List section : old.entityLists) {
                for (Object entity : section) {
                    if (entity instanceof EntityPlayer player) players.add(player);
                }
            }
            for (EntityPlayer player : players) old.removeEntity(player);
            old.onChunkUnload();
            world.loadedTileEntityList.removeAll(old.chunkTileEntityMap.values());
            provider.nm$loadedChunks().remove(old);
            provider.nm$loadedChunkHashMap().add(key, chunk);
            provider.nm$loadedChunks().add(chunk);
            chunk.onChunkLoad();
            for (EntityPlayer player : players) chunk.addEntity(player);
        }
        provider.nm$currentChunkLoader().saveChunk(world, chunk);
        if (old == null) return;
        for (Object obj : world.playerEntities) {
            EntityPlayerMP player = (EntityPlayerMP)obj;
            if (!world.getChunkTracker().isChunkWatchedByPlayerAndSentToClient(player, x, z)) continue;
            player.playerNetServerHandler.sendPacketToPlayer(new Packet51MapChunk(old, true, 0));
            // normal bulk delivery also handles empty end chunks, tile entities and tracking
            player.chunksToBeSentToClient.add(chunk.getChunkCoordIntPair());
        }
    }
}
