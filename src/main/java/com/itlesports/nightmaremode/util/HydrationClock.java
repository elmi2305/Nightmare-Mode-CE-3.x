package com.itlesports.nightmaremode.util;

// keep both reductions exact; a fractional drink carries over between drain pulses
final class HydrationClock {
    static final int UNIT = 10_000;
    static final int GRACE = 120;

    private HydrationClock() {}

    static int accumulate(int progress, int centipoints, int reduction, boolean easy) {
        if (easy) centipoints = centipoints * 9 / 10;
        return progress + centipoints * (100 - reduction);
    }

    static double poisonChance(boolean easy, boolean byHand, double firstFiveDays) {
        double chance = easy ? (byHand ? 0.10D : 0.08D) : (byHand ? 0.24D : 0.20D);
        return chance * Math.max(0.0D, Math.min(1.0D, firstFiveDays));
    }
}
