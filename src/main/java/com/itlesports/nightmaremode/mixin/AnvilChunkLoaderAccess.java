package com.itlesports.nightmaremode.mixin;

import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.io.File;
import java.util.Set;

@Mixin(AnvilChunkLoader.class)
public interface AnvilChunkLoaderAccess {
    @Accessor("chunkSaveLocation") File nm$chunkSaveLocation();
    @Accessor("syncLockObject") Object nm$syncLockObject();
    @Accessor("pendingAnvilChunksCoordinates") Set<ChunkCoordIntPair> nm$pendingAnvilChunksCoordinates();

    @Invoker("writeChunkToNBT") void nm$writeChunk(Chunk chunk, World world, NBTTagCompound tag);
    @Invoker("readChunkFromNBT") Chunk nm$readChunk(World world, NBTTagCompound tag);
}
