package com.itlesports.nightmaremode.util;

// keep both reductions exact; a fractional drink carries over between drain pulses
final class HydrationClock {
    static final int UNIT = 10_000;
    static final int GRACE = 120;

    private HydrationClock() {}

    static int accumulate(int progress, int centipoints, int reduction) {
        return progress + centipoints * (100 - reduction);
    }
}
