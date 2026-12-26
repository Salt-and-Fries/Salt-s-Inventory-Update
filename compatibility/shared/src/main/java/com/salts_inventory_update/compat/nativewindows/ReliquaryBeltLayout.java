package com.salts_inventory_update.compat.nativewindows;

/** Offsets from the belt center. The publisher subtracts each offset before painting and assigning the slot. */
public final class ReliquaryBeltLayout {
    // Ten charms plus the free socket are the last radius-44 ring with distinct 18px cells.
    public static final int RING = 10;
    static final int COLUMN = 20;
    static final int PAIR = 10;
    private static final int[] X = new int[RING];
    private static final int[] Y = new int[RING];

    static {
        for (int i = 0; i < RING; i++) {
            double angle = Math.PI / 2 + (i + 1) * (2 * Math.PI / (RING + 1));
            X[i] = (int) Math.round(44 * Math.cos(angle));
            Y[i] = (int) Math.round(44 * Math.sin(angle));
        }
    }

    private ReliquaryBeltLayout() {}

    public static int x(int slot) {
        if (slot < RING) return X[slot];
        int distance = 44 + COLUMN * (1 + (slot - RING) / PAIR);
        return (slot & 1) == 0 ? -distance : distance;
    }

    public static int y(int slot) {
        return slot < RING ? Y[slot] : 40 - (slot - RING) % PAIR / 2 * COLUMN;
    }
}
