package com.itlesports.nightmaremode.skill.gui;

public final class SkillBurst {
    public static final int DURATION_MS = 800;

    private SkillBurst() {}

    public interface Pixels {
        void rect(int left, int top, int right, int bottom, int argb);
    }

    public static void draw(int x, int y, long elapsed, Pixels pixels) {
        if (elapsed < 0 || elapsed >= DURATION_MS) return;
        double t = (double) elapsed / DURATION_MS;
        // a quick flash on the node border, then four corners spring out from it
        if (t < 0.45) {
            double pop = t / 0.45;
            int radius = 13 + (int) (8 * pop * (2 - pop));
            int length = (int) (13 - 10 * pop);
            int color = (int) (255 * (1 - pop)) << 24 | 0xFFF6B2;
            for (int dx = -1; dx <= 1; dx += 2) {
                for (int dy = -1; dy <= 1; dy += 2) {
                    int left = x + (dx < 0 ? -radius : radius - length);
                    int top = y + (dy < 0 ? -radius : radius - length);
                    int edgeX = x + (dx < 0 ? -radius : radius - 2);
                    int edgeY = y + (dy < 0 ? -radius : radius - 2);
                    pixels.rect(left, edgeY, left + length, edgeY + 2, color);
                    pixels.rect(edgeX, top, edgeX + 2, top + length, color);
                }
            }
        }
        for (int i = 0; i < 20; ++i) {
            double age = (t - (i % 3) * 0.055) / (0.72 + (i % 5) * 0.04);
            if (age < 0 || age >= 1) continue;
            double angle = i * Math.PI / 10 + 0.09 * Math.sin(i * 7);
            double r = 12 + (13 + (i * 7 % 13)) * age * (2 - age);
            int px = x + (int) Math.round(Math.cos(angle) * r);
            int py = y + (int) Math.round(Math.sin(angle) * r - 9 * age + 14 * age * age);
            int alpha = (int) (255 * (1 - age * age));
            int color = alpha << 24 | (i % 2 == 0 ? 0xFFE475 : 0x86FF9E);
            if (i % 4 == 0 && age < 0.72) {
                pixels.rect(px - 2, py, px + 3, py + 1, color);
                pixels.rect(px, py - 2, px + 1, py + 3, color);
                pixels.rect(px, py, px + 1, py + 1, alpha << 24 | 0xFFFFEB);
            } else {
                int size = age < 0.55 ? 2 : 1;
                pixels.rect(px, py, px + size, py + size, color);
            }
        }
    }
}
