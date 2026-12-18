package com.itlesports.nightmaremode.util;

/** One simulation step is one second. Keep the climate rules independent of world or client state. */
final class ThermalBalance {
    enum Climate { MILD, DESERT, SNOW, WASTES, SCORCHING, GLACIAL }
    enum Heat { NONE, NEARBY, BURNING, LAVA }
    static final long GRACE_END = 120000L;
    static final int WARNING = 70;
    static final int DANGER = 90;

    private ThermalBalance() {}

    static int clamp(int value) {
        return Math.max(-100, Math.min(100, value));
    }

    static int exposurePercent(int stage, boolean easy, int resistance) {
        int speed = switch (stage) {
            case 0 -> 80;
            case 1 -> 100;
            case 2 -> 110;
            default -> 120;
        };
        if (easy) speed = speed * 9 / 10;
        return Math.round(speed * (100 - Math.min(40, resistance)) / 100.0F);
    }

    // distribute fractional changes over time without rounding slow drift down to zero
    private static int step(int rate, int percent, int second) {
        int scaled = rate * percent;
        int t = Math.floorMod(second, 100);
        return (t + 1) * scaled / 100 - t * scaled / 100;
    }

    static int frame(int value) {
        int magnitude = Math.abs(clamp(value));
        int band = magnitude >= DANGER ? 5 : magnitude >= WARNING ? 4
                : magnitude >= 32 ? 3 : magnitude >= 12 ? 2 : magnitude >= 2 ? 1 : 0;
        return 5 + Integer.signum(value) * band;
    }

    static int next(int previous, long time, Climate climate, boolean day, boolean roof, boolean cave,
                    boolean rain, boolean water, int light, Heat heat, int lining,
                    boolean heatProtection, boolean coldProtection, int exposurePercent, int second) {
        boolean grace = time < GRACE_END;
        boolean hearth = heat == Heat.NEARBY;
        boolean contact = heat == Heat.BURNING || heat == Heat.LAVA;
        // insulation retains warmth but never turns ordinary summer travel into a heat hazard.
        int target = switch (climate) {
            case MILD -> day ? 0 : -80;
            case DESERT -> day ? (roof ? 0 : 100) : -55;
            case SNOW -> day ? -112 : -136;
            case WASTES -> roof ? -85 : -145;
            case SCORCHING -> 160;
            case GLACIAL -> -200;
        };
        if (cave && climate != Climate.SCORCHING && climate != Climate.GLACIAL) target = Math.min(target, -85);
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
        if (contact) target = 100;
        if (heatProtection) {
            target = Math.min(0, target);
            previous = Math.min(0, previous);
        }
        if (coldProtection) {
            target = Math.max(0, target);
            previous = Math.max(0, previous);
        }
        int rate = water ? 4 : climate == Climate.GLACIAL || climate == Climate.SCORCHING ? 3 : 2;
        if (grace) rate = 1;
        if (contact) rate = heat == Heat.LAVA ? 36 : 18;
        // only accelerate hearth warming up to a comfortable temperature, even in hot biomes
        if (hearth && !water && previous < 28 && target > previous) {
            rate = Math.min(12, 28 - previous);
        } else if ((!grace || contact) && (previous >= 0 && target > previous || previous <= 0 && target < previous)) {
            rate = step(rate, exposurePercent, second);
        }
        int next = clamp(previous + Math.max(-rate, Math.min(rate, target - previous)));
        return grace ? Math.max(-60, Math.min(60, next)) : next;
    }
}
