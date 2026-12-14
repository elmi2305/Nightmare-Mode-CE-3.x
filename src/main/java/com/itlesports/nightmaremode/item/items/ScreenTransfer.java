package com.itlesports.nightmaremode.item.items;

/** Hopper cargo occupies 0..17. The removable filter is never payload. */
public final class ScreenTransfer {
    private ScreenTransfer() {}

    public static int amount(int offered, int occupied, int maxItem, int maxSlot, int batch) {
        if (offered <= 0 || occupied < 0 || maxItem < 1 || maxSlot < 1 || batch < 1) return 0;
        int capacity = Math.min(maxItem, maxSlot);
        return occupied >= capacity ? 0 : Math.min(Math.min(batch, offered), capacity - occupied);
    }
}
