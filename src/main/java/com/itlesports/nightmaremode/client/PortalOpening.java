package com.itlesports.nightmaremode.client;

public final class PortalOpening {
    public static final int DURATION = 50;
    public final int x, y, z, width, height;
    public final boolean alongX;
    int age;

    public PortalOpening(int x, int y, int z, boolean alongX, int width, int height) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.alongX = alongX;
        this.width = width;
        this.height = height;
    }

    public boolean contains(int bx, int by, int bz) {
        int column = alongX ? bx - x : bz - z;
        return (alongX ? bz == z : bx == x) && column >= 0 && column < width && by >= y && by < y + height;
    }

    public interface Strip {
        void draw(int left, int bottom, int right, int top);
    }

    // sample a shrinking rounded aperture in native texture pixels. merge matching
    // rows so the flat parts of a large portal cost only one quad per block face.
    public void draw(float ticks, boolean rim, Strip strip) {
        if (ticks <= 0 || (rim && ticks >= DURATION)) return;
        double t = Math.min(ticks / DURATION, 1);
        double remaining = 1 - t * t * (3 - 2 * t);
        double w = 8 * width * remaining, h = 8 * height * remaining;
        double radius = Math.min(w, h) * Math.min(1, 4 * t);
        int center = 8 * width, halfHeight = 8 * height;
        int start = 0, previous = center, outer = center;
        for (int row = 0; row <= 2 * halfHeight; ++row) {
            double dy = Math.abs(row + 0.5 - halfHeight);
            int gap = gap(w, h, radius, dy);
            int border = rim ? Math.min(center, gap(w + 1, h + 1, radius + 1, dy)) : center;
            if (gap != previous || border != outer || row == 2 * halfHeight) {
                if (start < row && previous < outer) {
                    strip.draw(center - outer, start, center - previous, row);
                    strip.draw(center + previous, start, center + outer, row);
                }
                start = row;
                previous = gap;
                outer = border;
            }
        }
    }

    private static int gap(double w, double h, double radius, double dy) {
        if (dy >= h) return 0;
        double d = Math.max(0, dy - h + radius);
        return (int) Math.round(w - radius + Math.sqrt(Math.max(0, radius * radius - d * d)));
    }
}
