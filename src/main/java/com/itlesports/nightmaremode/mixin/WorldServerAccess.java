package com.itlesports.nightmaremode.mixin;

import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;
import java.util.TreeSet;

@Mixin(WorldServer.class)
public interface WorldServerAccess {
    @Accessor("pendingTickListEntriesHashSet") Set<NextTickListEntry> nm$pendingTickListEntriesHashSet();
    @Accessor("pendingTickListEntriesTreeSet") TreeSet<NextTickListEntry> nm$pendingTickListEntriesTreeSet();
}
