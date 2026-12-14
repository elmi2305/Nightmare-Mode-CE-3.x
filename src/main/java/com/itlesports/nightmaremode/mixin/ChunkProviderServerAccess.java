package com.itlesports.nightmaremode.mixin;

import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(ChunkProviderServer.class)
public interface ChunkProviderServerAccess {
    @Accessor("currentChunkLoader") IChunkLoader nm$currentChunkLoader();
    @Accessor("loadedChunkHashMap") LongHashMap nm$loadedChunkHashMap();
    @Accessor("loadedChunks") List<Chunk> nm$loadedChunks();
}
