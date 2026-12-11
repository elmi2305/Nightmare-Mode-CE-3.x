package com.itlesports.nightmaremode.nmgui;

import net.minecraft.src.ItemStack;
import net.minecraft.src.Slot;
import net.minecraft.src.TileEntityBrewingStand;

public final class SlotBrewingStandChemical extends Slot {
    public SlotBrewingStandChemical(TileEntityBrewingStand stand, int index, int x, int y) {
        super(stand, index, x, y);
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        return this.inventory.isItemValidForSlot(this.getSlotIndex(), stack);
    }
}
