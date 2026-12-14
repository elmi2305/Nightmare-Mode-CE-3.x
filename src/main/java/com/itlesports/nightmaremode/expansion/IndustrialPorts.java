package com.itlesports.nightmaremode.expansion;

import net.minecraft.src.ISidedInventory;
import net.minecraft.src.ItemStack;

/** Marker for stations whose face rules also apply to the older BTW and Journey hopper paths. */
public interface IndustrialPorts extends ISidedInventory {
    default int limitForSlot(int slot) { return getInventoryStackLimit(); }

    static int insert(IndustrialPorts target, int side, ItemStack incoming, int limit) {
        if (incoming == null || incoming.stackSize <= 0 || limit <= 0) return 0;
        for (int slot : target.getSlotsForFace(side)) {
            if (!target.canInsertItem(slot, incoming, side) || !target.isItemValidForSlot(slot, incoming)) continue;
            ItemStack old = target.getStackInSlot(slot);
            if (old != null && (!incoming.isItemEqual(old) || !ItemStack.areItemStackTagsEqual(old, incoming))) continue;
            int occupied = old == null ? 0 : old.stackSize;
            int room = Math.min(target.limitForSlot(slot), incoming.getMaxStackSize()) - occupied;
            int count = Math.min(room, Math.min(limit, incoming.stackSize));
            if (count <= 0) continue;
            ItemStack replacement = incoming.copy();
            replacement.stackSize = occupied + count;
            target.setInventorySlotContents(slot, replacement);
            target.onInventoryChanged();
            return count;
        }
        return 0;
    }
}
