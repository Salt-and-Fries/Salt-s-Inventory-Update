package com.salts_inventory_update.client;

/** Width measured from the title origin to the first control hit box. */
final class WindowTitle {
    static final int GAP = 6;
    private static final int COMPACT_GAP = 3;
    private static final int SALT_BUTTON_INSET = 1;

    private WindowTitle() {}

    static int budget(int space, int advance, boolean compactSalt) {
        int normal = Math.max(0, space - GAP);
        // The stock ellipsis art starts one pixel inside its hit box. Reclaim
        // whitespace only for a full title, keeping the hit box untouched.
        if (compactSalt && advance > normal && advance <= space + SALT_BUTTON_INSET - COMPACT_GAP) {
            return advance;
        }
        return normal;
    }
}
