package com.salts_inventory_update.compat.sophisticated.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SophisticatedBackpackRailTest {
    @Test void switchFollowsItsHostedSlotAfterInsertionResizeAndSparseRebuild() {
        for (int top : new int[] {10, 122, 221}) {
            for (int i : new int[] {4, 0, 3}) {
                int row = SophisticatedUpgradeRail.nativeRow(top, top + 8 + i * 16);
                assertEquals(i, row);
                int x = SophisticatedUpgradeRail.switchX(36, 6);
                int y = SophisticatedUpgradeRail.switchY(69, row, 12);
                assertEquals(11, x);
                assertEquals(69 + i * 20 + 9, y + 6);
                assertEquals(154, SophisticatedUpgradeRail.switchX(179, 6));
                assertEquals(135 + i * 20 + 9, SophisticatedUpgradeRail.switchY(135, row, 12) + 6);
            }
        }
    }
}
