package com.salts_inventory_update.compat.titanium;

import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class IndustrialLayoutTest {
    @Test void blackHoleControllerCentersAllSixteenSlotsAcrossTranslations() {
        for (int title : new int[]{14, 102, 280}) {
            var layout = IndustrialLayout.blackHoleController(title);
            var grid = layout.placements(new DesktopWindowBounds(51, 18, 74, 74)).get(0).bounds();
            assertEquals(layout.width() / 2, grid.x() + 37);
            for (int id = 0; id < 16; id++) {
                var slot = new DesktopWindowBounds(52 + id % 4 * 18, 19 + id / 4 * 18, 18, 18);
                assertEquals(1, layout.placements(slot).size());
            }
            assertTrue(layout.placements(new DesktopWindowBounds(7, 101, 18, 18)).isEmpty());
        }
    }

    @Test void transportUsesItsOwnInventoryOriginAndOnlyProjectsInstalledUpgradeWells() {
        for (boolean augments : new boolean[]{true, false}) {
            var layout = IndustrialLayout.transport(augments, 80, false);
            assertTrue(layout.placements(new DesktopWindowBounds(7, 83, 18, 18)).isEmpty());
            assertTrue(layout.placements(new DesktopWindowBounds(7, 141, 18, 18)).isEmpty());
            assertTrue(layout.placements(new DesktopWindowBounds(64, 6, 48, 9)).isEmpty());
            assertEquals(1, layout.placements(new DesktopWindowBounds(4, 15, 168, 66)).size());
            assertEquals(augments ? 1 : 0, layout.placements(new DesktopWindowBounds(179, 10, 18, 18)).size());
        }
    }

    @Test void translatedUpgradeCentersThePanelAndRetainsItsRail() {
        for (int titleWidth : new int[]{112, 158, 215, 400}) {
            var layout = IndustrialLayout.transport(true, titleWidth, false);
            int left = (layout.width() - 168) / 2;
            var panel = layout.placements(new DesktopWindowBounds(4, 15, 168, 66));
            assertEquals(1, panel.size());
            assertEquals(left, panel.get(0).bounds().x());
            assertFalse(panel.get(0).exterior());
            assertTrue(layout.width() >= Math.min(252, titleWidth + 30));
            assertTrue(layout.width() <= 252);
            assertEquals(layout.width() + DesktopInsets.SALT.horizontal() + 4,
                    placement(layout, new DesktopWindowBounds(179, 10, 18, 18)).x());
            assertTrue(layout.placements(new DesktopWindowBounds(7, 83, 18, 18)).isEmpty());
        }
    }

    @Test void forgeTransporterHelpStaysClearOfWhitelistButtonAndTitle() {
        for (int titleWidth : new int[]{96, 181}) {
            var layout = IndustrialLayout.transport(false, titleWidth, true);
            int left = (layout.width() - 168) / 2;
            assertEquals("transport-help", layout.sourceAt(left + 157, 14).orElseThrow().regionId());
            assertEquals("transport", layout.sourceAt(left + 138, 14).orElseThrow().regionId());
            assertEquals(1, layout.placements(new DesktopWindowBounds(158, 4, 14, 14)).size());
        }
    }

    @Test void infinityKeepsTheLastToolActionAndAllBackpackCellsWithoutPlayerInventory() {
        var tool = IndustrialLayout.infinity(false);
        var bag = IndustrialLayout.infinity(true);
        for (var layout : new DesktopNativeLayout[]{tool, bag}) {
            assertTrue(layout.placements(new DesktopWindowBounds(7, 101, 18, 18)).isEmpty());
            assertTrue(layout.placements(new DesktopWindowBounds(7, 159, 18, 18)).isEmpty());
        }
        assertEquals(1, tool.placements(new DesktopWindowBounds(54, 84, 14, 14)).size());
        assertTrue(tool.exteriorSourceAt(-8, 36).isEmpty());
        for (int slot = 0; slot < 32; slot++) {
            var cell = new DesktopWindowBounds(16 + 18 * (slot % 8), 21 + 18 * (slot / 8), 18, 18);
            assertEquals(1, bag.placements(cell).size());
        }
        assertEquals(-28, placement(bag, new DesktopWindowBounds(-27, 10, 28, 160)).x());
        int right = bag.width() + DesktopInsets.SALT.horizontal();
        assertEquals(right + 6, placement(bag, new DesktopWindowBounds(181, 16, 14, 14)).x());
        assertEquals("power-fluid", bag.exteriorSourceAt(-9, DesktopInsets.SALT.top() + 137).orElseThrow().regionId());
        assertTrue(bag.exteriorSourceAt(right + 9, DesktopInsets.SALT.top() + 84).isEmpty());
        assertTrue(bag.exteriorSourceAt(right + 28, DesktopInsets.SALT.top()).isEmpty());
    }

    @Test void bucketRailUsesFreeSpaceAndKeepsItsSourceCells() {
        for (boolean augments : new boolean[]{true, false}) {
            var layout = IndustrialLayout.machine(augments, true, true, false, false);
            int right = layout.width() + DesktopInsets.SALT.horizontal();
            int bucketX = right + (augments ? 28 : 0);
            var input = new DesktopWindowBounds(179, 100, 18, 18);
            var output = new DesktopWindowBounds(179, 153, 18, 18);
            for (var well : new DesktopWindowBounds[]{input, output}) {
                var projected = placement(layout, well);
                assertEquals(bucketX + 4, projected.x());
                for (double offset : new double[]{0, 17.5}) {
                    var source = layout.exteriorSourceAt(projected.x() + offset, projected.y() + offset).orElseThrow();
                    assertEquals(well.x() + offset, source.x());
                    assertEquals(well.y() + offset, source.y());
                }
            }
            for (int i = 0; i < 4; i++) {
                var well = new DesktopWindowBounds(179, 10 + 18 * i, 18, 18);
                if (augments) assertEquals(right + 4, placement(layout, well).x());
                else assertTrue(layout.placements(well).isEmpty());
            }
        }
    }

    private static DesktopWindowBounds placement(DesktopNativeLayout plan, DesktopWindowBounds cell) {
        var placements = plan.placements(cell);
        assertEquals(1, placements.size());
        var placement = placements.get(0);
        assertTrue(placement.exterior() && placement.interactive());
        return placement.bounds();
    }

    @Test void facingReplacesPlayerAreaOnlyWhileSelected() {
        var closed = IndustrialLayout.machine(false, false, false, false, false);
        var open = IndustrialLayout.machine(false, false, true, true, false);
        assertEquals(1, closed.regions().size());
        assertTrue(closed.placements(new DesktopWindowBounds(7, 101, 18, 18)).isEmpty());
        assertTrue(closed.placements(new DesktopWindowBounds(7, 159, 18, 18)).isEmpty());
        assertTrue(closed.placements(new DesktopWindowBounds(18, 6, 122, 9)).isEmpty());
        assertTrue(closed.exteriorSourceAt(-1, 24).isEmpty());
        assertEquals("donation", open.exteriorSourceAt(-1, 24).orElseThrow().regionId());
        assertEquals(1, open.placements(new DesktopWindowBounds(7, 101, 162, 54)).size());
        assertTrue(open.placements(new DesktopWindowBounds(7, 159, 162, 18)).isEmpty());
        assertEquals(closed.width(), open.width());
        assertEquals(85 + 2 + 54, open.height());
        assertEquals(1, open.placements(new DesktopWindowBounds(29, 14, 70, 70)).size());
        assertEquals(closed.sourceAt(11, 76), open.sourceAt(11, 76));
    }

    @Test void enchantmentHelpMapsExactlyOnceAndLeavesTheRedstoneButtonExposed() {
        var layout = IndustrialLayout.machine(true, true, true, false, true);
        var help = layout.placements(new DesktopWindowBounds(158, 4, 14, 14));
        assertEquals(1, help.size());
        assertEquals("enchantment-help", layout.sourceAt(157, 58).orElseThrow().regionId());
        assertTrue(layout.sourceAt(161, 1).isEmpty());
        assertEquals("machine", layout.sourceAt(157, 76).orElseThrow().regionId());
    }
}
