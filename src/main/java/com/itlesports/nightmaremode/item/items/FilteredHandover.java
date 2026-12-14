package com.itlesports.nightmaremode.item.items;

import btw.block.tileentity.HopperTileEntity;
import com.itlesports.nightmaremode.block.tileEntities.ChuteHopperTileEntity;
import net.minecraft.src.ItemStack;

/** A standard hopper refuses every filtered hopper and otherwise sees chute slot 18 as cargo. */
public final class FilteredHandover {
    private FilteredHandover() {}

    public static boolean handles(HopperTileEntity target) {
        return target instanceof ChuteHopperTileEntity || WorkshopFilter.installed(target) != null;
    }

    public static int insert(HopperTileEntity target, ItemStack offered) {
        if (offered == null || offered.stackSize <= 0 || !WorkshopFilter.accepts(target, offered)) return 0;
        int moved = 0;
        for (int pass = 0; pass < 2; ++pass) {
            for (int slot = 0; slot < 18 && moved < 8 && moved < offered.stackSize; ++slot) {
                ItemStack old = target.getStackInSlot(slot);
                if ((old == null) != (pass == 1)) continue;
                if (old != null && (!old.isItemEqual(offered) || !ItemStack.areItemStackTagsEqual(old, offered))) continue;
                int occupied = old == null ? 0 : old.stackSize;
                int count = ScreenTransfer.amount(offered.stackSize - moved, occupied, offered.getMaxStackSize(),
                        target.getInventoryStackLimit(), 8 - moved);
                if (count == 0) continue;
                ItemStack next = offered.copy();
                next.stackSize = occupied + count;
                target.setInventorySlotContents(slot, next);
                moved += count;
            }
        }
        if (moved > 0) target.onInventoryChanged();
        return moved;
    }
}
