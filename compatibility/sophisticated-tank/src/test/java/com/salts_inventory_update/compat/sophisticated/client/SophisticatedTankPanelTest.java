package com.salts_inventory_update.compat.sophisticated.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SophisticatedTankPanelTest {
    @Test void fluidGaugeFollowsTheContentAndExcludesTheToolbarAndCells() {
        assertTrue(TankPanel.overGauge(61, 35, 61, 35));
        assertTrue(TankPanel.overGauge(61, 35, 78.99, 124.99));
        assertFalse(TankPanel.overGauge(61, 35, 60.99, 52));
        assertFalse(TankPanel.overGauge(61, 35, 61, 34.99));
        assertFalse(TankPanel.overGauge(61, 35, 79, 52));
        assertFalse(TankPanel.overGauge(61, 35, 61, 125));
        assertFalse(TankPanel.overGauge(120, 75, 61, 52));
        assertTrue(TankPanel.overGauge(120, 75, 120, 92));
    }

    @Test void inputAndOutputCellsKeepBothNativeArrowGapsAndFitTheFrame() {
        int[][] positions = {{25, 41}, {46, 41}, {25, 73}, {46, 73}};
        for (int i = 0; i < positions.length; i++) {
            int x = TankPanel.itemX(i);
            int y = TankPanel.itemY(i);
            assertEquals(positions[i][0], x);
            assertEquals(positions[i][1], y);
            assertTrue(x - 1 >= TankPanel.GAUGE_WIDTH);
            assertTrue(x + 17 <= TankPanel.WIDTH);
            assertTrue(y + 17 <= TankPanel.GAUGE_HEIGHT);
        }
    }

    @Test void movingHorsePortraitClearsCellsAndLabelsAndUsesTheNativeEquipmentOrigin() {
        assertTrue(TankPanel.HORSE_X > TankPanel.itemX(3) + 17);
        assertTrue(TankPanel.HORSE_Y > 13 + 9);
        assertEquals(TankPanel.WIDTH, TankPanel.HORSE_X + 88);
        assertEquals(TankPanel.GAUGE_HEIGHT, TankPanel.HORSE_Y + 66);
        // Donkey saddle and llama equipment occupy the same origin. Only one can be active.
        for (int index : new int[] {4, 5}) {
            assertEquals(TankPanel.HORSE_LABEL_X - 90 - TankPanel.GAUGE_X, TankPanel.itemX(index));
            assertEquals(TankPanel.HORSE_LABEL_Y + 70 - TankPanel.NATIVE_TOP, TankPanel.itemY(index));
        }
    }

    @Test void bodyHeightRetainsTheTallestUpgradeRailWithoutAddingAnEmptyToolbar() {
        assertEquals(90, TankPanel.height(1, 2));
        assertEquals(90, TankPanel.height(4, 2));
        assertEquals(98, TankPanel.height(5, 2));
        assertEquals(138, TankPanel.height(7, 2));
    }

    @Test void onlyTheOwnedReleaseCanTransferAndOnlyOnce() {
        var panel = new TankPanel();
        assertFalse(panel.press(0, 0, 25, 58, 0));
        assertFalse(panel.release(0, 0, 9, 50, 0, 1));
        for (int button : new int[]{0, 1, 3}) {
            assertTrue(panel.press(0, 0, 9, 50, button));
            assertTrue(panel.active());
            assertTrue(panel.release(0, 0, 9, 50, button, 1));
            assertFalse(panel.active());
            assertFalse(panel.release(0, 0, 9, 50, button, 1));
        }
    }

    @Test void releaseOutsideCancellationWrongButtonAndStackedBucketsNeverTransfer() {
        var panel = new TankPanel();
        panel.press(0, 0, 9, 50, 1);
        assertFalse(panel.release(0, 0, 18, 50, 1, 1));
        panel.press(0, 0, 9, 50, 1);
        panel.cancel();
        assertFalse(panel.release(0, 0, 9, 50, 1, 1));
        panel.press(0, 0, 9, 50, 1);
        assertFalse(panel.release(0, 0, 9, 50, 3, 1));
        panel.press(0, 0, 9, 50, 1);
        assertFalse(panel.release(0, 0, 9, 50, 1, 2));
    }
}
