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
    private static int step(int rate, int percent, int second, boolean ambient) {
        int scaled = rate * percent;
        int period = ambient ? 300 : 100;
        int t = Math.floorMod(second, period);
        return (t + 1) * scaled / period - t * scaled / period;
    }

    static int frame(int value) {
        int magnitude = Math.abs(clamp(value));
        int band = magnitude >= DANGER ? 5 : magnitude >= WARNING ? 4
                : magnitude >= 32 ? 3 : magnitude >= 12 ? 2 : magnitude >= 2 ? 1 : 0;
        return 5 + Integer.signum(value) * band;
    }

    // water warms through the afternoon and cools until just before dawn.
    static int waterTarget(long time, Climate climate, boolean roof, boolean cave, boolean rain) {
        double cycle = Math.cos((time % 24000L - 9000) * Math.PI / 12000);
        int swing = (int)Math.round(16 * cycle);
        int target = switch (climate) {
            case MILD -> -68 + swing;
            case DESERT -> -26 + swing;
            case SNOW -> -124 + swing / 2;
            case WASTES -> -158 + swing / 2;
            case GLACIAL -> -200;
            case SCORCHING -> 100;
        };
        if (climate == Climate.SCORCHING || climate == Climate.GLACIAL) return target;
        if (cave) return Math.min(-88, target);
        if (roof) target -= Math.max(0, swing) / 2;
        return rain ? target - 10 : target;
    }

    static boolean caveColdProtected(Climate climate, boolean cave, boolean linedSet) {
        return cave && linedSet && climate != Climate.SCORCHING && climate != Climate.GLACIAL;
    }

    static int next(int previous, long time, Climate climate, boolean day, boolean roof, boolean cave,
                    boolean rain, boolean water, int light, Heat heat, int lining,
                    boolean heatProtection, boolean coldProtection, int exposurePercent, int second) {
        boolean grace = time < GRACE_END;
        boolean hearth = heat == Heat.NEARBY;
        boolean contact = heat == Heat.BURNING || heat == Heat.LAVA;
        int target = water ? waterTarget(time, climate, roof, cave, rain) : switch (climate) {
            case MILD -> day ? 0 : -80;
            case DESERT -> day ? (roof ? 0 : 100) : -80;
            case SNOW -> day ? -112 : -136;
            case WASTES -> roof ? -85 : -145;
            case SCORCHING -> 160;
            case GLACIAL -> -200;
        };
        if (!water && cave && climate != Climate.SCORCHING && climate != Climate.GLACIAL) target = Math.min(target, -85);
        if (!water && rain) target -= 62;
        if (target < 0) {
            int lamp = Math.max(0, Math.min(80, (light - 5) * 12));
            target = Math.min(0, target + (water ? lining / 2 : lining) + (hearth ? 160 : lamp));
        } else if (target > 0) {
            target = Math.max(0, target - lining / 2);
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
        int rate = climate == Climate.GLACIAL || climate == Climate.SCORCHING ? 3 : 2;
        if (water && climate == Climate.DESERT) rate = 1;
        if (water && climate == Climate.WASTES) rate = 3;
        if (grace) rate = 1;
        if (contact) rate = heat == Heat.LAVA ? 36 : 18;
        // only accelerate hearth warming up to a comfortable temperature, even in hot biomes
        if (hearth && !water && previous < 28 && target > previous) {
            rate = Math.min(12, 28 - previous);
        } else {
            boolean outward = previous >= 0 && target > previous || previous <= 0 && target < previous;
            boolean ambient = heat == Heat.NONE && !water && climate != Climate.GLACIAL
                    && climate != Climate.SCORCHING && climate != Climate.WASTES;
            int percent = outward && (!grace || contact) ? exposurePercent : 100;
            // wet insulation slows cold exposure without delaying recovery from either extreme.
            if (water && previous <= 0 && target < previous) {
                percent = Math.round(percent * (100 - Math.min(50, lining / 2)) / 100.0F);
            }
            rate = step(rate, percent, second, ambient);
        }
        int next = clamp(previous + Math.max(-rate, Math.min(rate, target - previous)));
        return grace ? Math.max(-60, Math.min(60, next)) : next;
    }
}
