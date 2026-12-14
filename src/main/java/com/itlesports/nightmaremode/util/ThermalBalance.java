package com.itlesports.nightmaremode.util;

/** One simulation step is one second. Keep the climate rules independent of world or client state. */
final class ThermalBalance {
    enum Climate { MILD, DESERT, SNOW, WASTES, SCORCHING, GLACIAL }
    static final int WARNING = 70;
    static final int DANGER = 90;

    private ThermalBalance() {}

    static int clamp(int value) {
        return Math.max(-100, Math.min(100, value));
    }

    // Spread fractional degrees over five ticks of the one-second sampler. Recovery is never slowed.
    static int resist(int previous, int next, int percent, int second) {
        if (percent <= 0 || next == 0) return next;
        int direction = Integer.signum(next);
        int start = Math.max(0, previous * direction);
        int outward = Math.abs(next) - start;
        if (outward <= 0) return next;
        int advance = (outward * (100 - Math.min(40, percent)) + 20 * Math.floorMod(second, 5)) / 100;
        return (start + advance) * direction;
    }

    static int frame(int value) {
        return (clamp(value) + 110) / 20;
    }

    static int next(int previous, long time, Climate climate, boolean day, boolean roof, boolean cave,
                    boolean rain, boolean water, int light, boolean hearth, int lining,
                    boolean heatProtection, boolean coldProtection) {
        boolean grace = time < 120000L;
        // insulation retains warmth but never turns ordinary summer travel into a heat hazard.
        int target = switch (climate) {
            case MILD -> day ? 0 : -94;
            case DESERT -> day ? (roof ? 0 : 100) : -55;
            case SNOW -> day ? -112 : -136;
            case WASTES -> roof ? -85 : -145;
            case SCORCHING -> 160;
            case GLACIAL -> -200;
        };
        if (cave && climate != Climate.SCORCHING && climate != Climate.GLACIAL) target = Math.min(target, -96);
        if (rain) target -= 62;
        if (water) target -= 95;
        if (target < 0) {
            int lamp = Math.max(0, Math.min(80, (light - 5) * 12));
            target = Math.min(0, target + lining + (hearth ? 160 : lamp));
        } else if (target > 0) {
            target += lining / 4;
        }
        // a torch doesn't roast you, but sheltering next to a fire can warm you very quickly.
        if (hearth && !water) target = Math.max(target, 28);
        if (climate == Climate.SCORCHING) target = Math.max(100, target);
        if (climate == Climate.GLACIAL && !hearth) target = Math.min(-100, target);
        if (heatProtection) {
            target = Math.min(0, target);
            previous = Math.min(0, previous);
        }
        if (coldProtection) {
            target = Math.max(0, target);
            previous = Math.max(0, previous);
        }
        int rate = water || hearth ? 12 : climate == Climate.GLACIAL || climate == Climate.SCORCHING ? 6 : 3;
        if (grace) rate = 1;
        int next = clamp(previous + Math.max(-rate, Math.min(rate, target - previous)));
        return grace ? Math.max(-60, Math.min(60, next)) : next;
    }
}
