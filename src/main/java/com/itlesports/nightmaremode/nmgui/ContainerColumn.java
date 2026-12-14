package com.itlesports.nightmaremode.nmgui;

import com.itlesports.nightmaremode.block.tileEntities.AlchemicalColumnTileEntity;
import net.minecraft.src.*;

public final class ContainerColumn extends Container {
    public static final int ID = 57;
    private final AlchemicalColumnTileEntity column;
    private final int[] previous = {-1, -1, -1, -1};

    public ContainerColumn(InventoryPlayer player, AlchemicalColumnTileEntity column) {
        this.column = column;
        for (int i = 0; i < 10; i++) {
            final int index = i;
            int x = i < 6 ? 20 + i * 24 : i == 9 ? 139 : 18 + (i - 6) * 39;
            addSlotToContainer(new Slot(column, i, x, i < 6 ? 74 : 32) {
                @Override public int getSlotStackLimit() { return column.limitForSlot(index); }
                @Override public boolean isItemValid(ItemStack stack) { return column.isItemValidForSlot(index, stack); }
            });
        }
        for (int i = 0; i < 27; i++) addSlotToContainer(new Slot(player, i+9, 8+i%9*18, 123+i/9*18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(player, i, 8+i*18, 181));
    }

    @Override public boolean canInteractWith(EntityPlayer player) { return column.isUseableByPlayer(player); }

    @Override public boolean enchantItem(EntityPlayer player, int action) {
        if (action != 0 || !canInteractWith(player) || column.nm$getCompoundProgress() != 0) return false;
        column.nm$requestEmptyCompound();
        return true;
    }

    @Override public void onCraftGuiOpened(ICrafting listener) {
        super.onCraftGuiOpened(listener);
        for (int i = 0; i < previous.length; i++) listener.sendProgressBarUpdate(this, i, column.displayValue(i));
    }

    @Override public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (int i = 0; i < previous.length; i++) {
            int value = column.displayValue(i);
            if (previous[i] == value) continue;
            for (Object listener : crafters) ((ICrafting) listener).sendProgressBarUpdate(this, i, value);
            previous[i] = value;
        }
    }

    @Override public void updateProgressBar(int id, int value) { column.nm$updateCompoundDisplay(id, value); }

    @Override public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        if (index < 0 || index >= inventorySlots.size()) return null;
        Slot source = (Slot)inventorySlots.get(index);
        if (!source.getHasStack()) return null;
        ItemStack stack = source.getStack();
        ItemStack original = stack.copy();
        if (index < 10) {
            if (!mergeItemStack(stack, 10, 46, true)) return null;
        } else {
            for (int i : column.getSlotsForFace(1)) {
                Slot dest = (Slot)inventorySlots.get(i);
                if (!dest.isItemValid(stack)) continue;
                ItemStack held = dest.getStack();
                if (held != null && (!held.isItemEqual(stack) || !ItemStack.areItemStackTagsEqual(held, stack))) continue;
                int room = Math.min(stack.getMaxStackSize(), dest.getSlotStackLimit()) - (held == null ? 0 : held.stackSize);
                if (room <= 0) continue;
                int moved = Math.min(room, stack.stackSize);
                if (held == null) dest.putStack(stack.splitStack(moved));
                else {
                    stack.stackSize -= moved;
                    held.stackSize += moved;
                    dest.onSlotChanged();
                }
                if (stack.stackSize == 0) break;
            }
        }
        if (original.stackSize == stack.stackSize) return null;
        if (stack.stackSize == 0) source.putStack(null);
        else source.onSlotChanged();
        source.onPickupFromSlot(player, stack);
        return original;
    }
}
