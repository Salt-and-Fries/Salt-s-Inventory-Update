package com.salts_inventory_update.compat.ae2.menu;

/** Shared inventory indices, mass controls and legal transitions on both sides of a card session. */
public final class CardSelectionRules {
    public static final int INVENTORY = 40;
    public static final int HOTBAR = 41;

    private CardSelectionRules() {}

    /** Match UpgradeHost when a capacity card is removed. The screen keeps a
     * separate selector array and would otherwise show deleted filter IDs. */
    public static void discardRemovedFilters(int[] values, int active) {
        for (int i = 0; i < values.length; i++)
            if (values[i] > active) values[i] = 0;
    }

    /** Import toggles each position. Export cycles through the active numbered filters. */
    public static boolean apply(int[] values, int position, int button, boolean export, int capacity) {
        if ((values.length != 36 && values.length != 40) || capacity < 18 || capacity > 45
                || capacity % 9 != 0 || button < 0 || button > 1) return false;
        if (position != INVENTORY && position != HOTBAR && (position < 0 || position >= values.length)) return false;
        int start = position == HOTBAR ? 0 : position == INVENTORY ? 9 : position;
        int end = position == HOTBAR ? 9 : position == INVENTORY ? 36 : position + 1;
        int last = export ? capacity : 1;
        for (int i = start; i < end; i++) {
            values[i] = button == 1 || values[i] >= last ? 0 : values[i] + 1;
        }
        return true;
    }
}
