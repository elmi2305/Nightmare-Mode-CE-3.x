package com.itlesports.nightmaremode.util.interfaces;

public interface CompoundBrewingAccess {
    boolean nm$acceptCompoundBatch(String compound);
    String nm$getCompound();
    int nm$getCompoundUnits();
    int nm$getBlazeCharge();
    int nm$getCompoundProgress();
    void nm$updateCompoundDisplay(int field, int value);
    void nm$requestEmptyCompound();
    boolean nm$isFinishedOutput(int slot);
}
