package com.itlesports.nightmaremode.entity.variants;

// sample the entire footprint, not just a distant landing tile on the other side of a gap
record ShadePath(double x, double z) {
    interface Ground { boolean clear(int x, int z); }
    static final int COOLDOWN = 100;

    static ShadePath find(double x, double z, double targetX, double targetZ, double halfWidth, Ground ground) {
        double dx = targetX - x, dz = targetZ - z;
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (!Double.isFinite(distance) || distance <= 5.0) return null;
        dx /= distance;
        dz /= distance;
        double reach = Math.min(4.75, distance - 1.0);
        // inspect every grid cell touched by the swept square, including very thin corner intersections
        int minX = (int) Math.floor(Math.min(x, x + dx * reach) - halfWidth);
        int maxX = (int) Math.floor(Math.max(x, x + dx * reach) + halfWidth);
        int minZ = (int) Math.floor(Math.min(z, z + dz * reach) - halfWidth);
        int maxZ = (int) Math.floor(Math.max(z, z + dz * reach) + halfWidth);
        for (int i = minX; i <= maxX; i++) {
            for (int j = minZ; j <= maxZ; j++) {
                double start = 0, end = reach;
                if (dx != 0) {
                    double a = (i - halfWidth - x) / dx, b = (i + 1 + halfWidth - x) / dx;
                    start = Math.max(start, Math.min(a, b));
                    end = Math.min(end, Math.max(a, b));
                }
                if (dz != 0) {
                    double a = (j - halfWidth - z) / dz, b = (j + 1 + halfWidth - z) / dz;
                    start = Math.max(start, Math.min(a, b));
                    end = Math.min(end, Math.max(a, b));
                }
                if (start <= end && !ground.clear(i, j)) {
                    if (start <= 4.01) return null;
                    reach = start - 0.01;
                }
            }
        }
        return new ShadePath(x + dx * reach, z + dz * reach);
    }
}
