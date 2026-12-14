package com.itlesports.nightmaremode.world;

import btw.community.nightmaremode.NightmareMode;
import com.itlesports.nightmaremode.mixin.AnvilChunkLoaderAccess;
import com.itlesports.nightmaremode.mixin.ChunkProviderServerAccess;
import net.minecraft.src.*;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

public final class TestChunkMap {
    private static final AtomicReference<TestChunkMap> ACTIVE = new AtomicReference<>();
    private final IntegratedServer server;
    private final int dimension;
    private volatile View requested;
    private View scanned;
    private volatile Set<ChunkCoordIntPair> visible = Collections.emptySet();
    private volatile Set<ChunkCoordIntPair> pending;
    private volatile String message = "";
    private volatile boolean failed;
    private int completed;

    private record View(int x, int z, int radiusX, int radiusZ) {}

    public TestChunkMap(IntegratedServer server, int dimension) {
        this.server = server;
        this.dimension = dimension;
        if (allowed(server)) ACTIVE.set(this);
    }

    public static boolean allowed(IntegratedServer server) {
        return NightmareMode.showBetaOverlay && server != null && !server.getPublic();
    }

    public void close() {
        ACTIVE.compareAndSet(this, null);
    }

    public void view(int x, int z, int radiusX, int radiusZ) {
        requested = new View(x, z, radiusX, radiusZ);
    }

    public Set<ChunkCoordIntPair> visible() { return visible; }
    public String message() { return message; }
    public boolean failed() { return failed; }
    public boolean busy() { return pending != null; }

    public void regenerate(Set<ChunkCoordIntPair> selected) {
        if (!allowed(server) || busy() || selected.isEmpty()) return;
        completed = 0;
        failed = false;
        message = "Preparing terrain...";
        pending = new LinkedHashSet<>(selected);
    }

    // integrated server ticks continue while the map pauses world simulation
    public static void tick(IntegratedServer server) {
        TestChunkMap map = ACTIVE.get();
        if (map == null || map.server != server || !allowed(server)) return;
        if (!map.busy() && Objects.equals(map.requested, map.scanned)) return;
        for (WorldServer world : server.worldServers) {
            if (world == null || world.provider.dimensionId != map.dimension) continue;
            try {
                if (world.playerEntities.size() != 1 || world.levelSaving)
                    throw new IllegalStateException("World unavailable");
                map.update(world);
            } catch (Exception e) {
                e.printStackTrace();
                map.scanned = map.requested;
                map.failed = true;
                map.message = "Chunk map failed. Check the log.";
                map.pending = null;
            }
            return;
        }
    }

    private void update(WorldServer world) throws Exception {
        View view = requested;
        Set<ChunkCoordIntPair> queue = pending;
        ChunkProviderServer provider = world.theChunkProviderServer;
        AnvilChunkLoaderAccess loader = (AnvilChunkLoaderAccess)
                ((ChunkProviderServerAccess)provider).nm$currentChunkLoader();
        if (queue != null) {
            // bound scratch-world memory even for a long drag across many regions
            ChunkCoordIntPair first = queue.iterator().next();
            int x = first.chunkXPos & ~3;
            int z = first.chunkZPos & ~3;
            Set<ChunkCoordIntPair> batch = scan(provider, loader, new View(x + 2, z + 2, 2, 2));
            batch.retainAll(queue);
            batch.removeIf(p -> (p.chunkXPos & ~3) != x || (p.chunkZPos & ~3) != z);
            if (!batch.contains(first)) throw new IOException("Selected chunk no longer exists");
            ChunkRegeneration.replace(world, loader, batch);
            queue.removeAll(batch);
            completed += batch.size();
            message = "Regenerated " + completed + (queue.isEmpty() ? " chunks" : " / " + (completed + queue.size()));
            if (queue.isEmpty()) pending = null;
        } else {
            visible = scan(provider, loader, view);
            scanned = view;
            if (failed) {
                message = "";
                failed = false;
            }
        }
    }

    // read only the anvil location table. opening a region through minecraft can create it.
    private static Set<ChunkCoordIntPair> scan(ChunkProviderServer provider, AnvilChunkLoaderAccess loader,
                                              View view) throws IOException {
        Set<ChunkCoordIntPair> result = new HashSet<>();
        File folder = new File(loader.nm$chunkSaveLocation(), "region");
        int left = view.x - view.radiusX, right = view.x + view.radiusX;
        int top = view.z - view.radiusZ, bottom = view.z + view.radiusZ;
        synchronized (loader.nm$syncLockObject()) {
            for (ChunkCoordIntPair p : loader.nm$pendingAnvilChunksCoordinates()) {
                if (p.chunkXPos >= left && p.chunkXPos <= right && p.chunkZPos >= top && p.chunkZPos <= bottom)
                    result.add(p);
            }
        }
        for (int rx = left >> 5; rx <= right >> 5; rx++) {
            for (int rz = top >> 5; rz <= bottom >> 5; rz++) {
                byte[] header = new byte[4096];
                File file = new File(folder, "r." + rx + "." + rz + ".mca");
                if (file.isFile() && file.length() >= 8192) {
                    try (RandomAccessFile region = new RandomAccessFile(file, "r")) {
                        region.readFully(header);
                    }
                }
                for (int x = Math.max(left, rx * 32); x <= Math.min(right, rx * 32 + 31); x++) {
                    for (int z = Math.max(top, rz * 32); z <= Math.min(bottom, rz * 32 + 31); z++) {
                        int offset = ((x & 31) + (z & 31) * 32) * 4;
                        if (header[offset + 3] != 0 || provider.chunkExists(x, z))
                            result.add(new ChunkCoordIntPair(x, z));
                    }
                }
            }
        }
        return result;
    }
}
