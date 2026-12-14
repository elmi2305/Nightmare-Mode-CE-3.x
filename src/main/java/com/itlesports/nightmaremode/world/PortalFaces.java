package com.itlesports.nightmaremode.world;

/** Exactly the two exposed faces of a 2x3 field, not a radius search. */
final class PortalFaces {
    private PortalFaces() {}

    interface Receiver { boolean visit(int px, int py, int pz, int x, int z); }

    static boolean visit(int x, int y, int z, int axis, Receiver receiver) {
        if (axis != 0 && axis != 1) return false;
        for (int up = 0; up < 3; up++) for (int across = 0; across < 2; across++) {
            int px = x + (axis == 0 ? across : 0);
            int pz = z + (axis == 1 ? across : 0);
            for (int face = -1; face <= 1; face += 2) {
                if (receiver.visit(px, y + up, pz, px + face * axis, pz + face * (1 - axis))) return true;
            }
        }
        return false;
    }
}
