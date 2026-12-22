package com.salts_inventory_update.compat.sophisticated.client;

/** Native addUpgradeSwitches creates one control per switchable row. Its set is unordered. */
final class SophisticatedUpgradeRail {
    static final int SLOT = 18;
    static final int GAP = 2;

    private SophisticatedUpgradeRail() { }

    static int nativeRow(int top, int widgetY) { return (widgetY - top - 8) / 16; }
    static int rowY(int top, int row) { return top + row * (SLOT + GAP); }
    static int switchX(int windowX, int width) { return windowX - SLOT - width - 1; }
    static int switchY(int top, int row, int height) { return rowY(top, row) + (SLOT - height) / 2; }
}
