package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class SecurityCraftWindowsTest {
    private static DesktopNativeLayout layout(SecurityCraftDevice device, int width, int playerY) {
        var image = new DesktopWindowBounds(0, 0, width, playerY + 82);
        var cell = new DesktopWindowBounds(7, playerY - 1, 18, 18);
        return new SecurityCraftWindows(device).layout(new DesktopNativeView("device", image, image,
                List.of(new DesktopNativeView.Slot(10, cell, true, true)), List.of()));
    }

    private static void cell(DesktopNativeLayout layout, int x, int y) {
        var placements = layout.placements(new DesktopWindowBounds(x, y, 18, 18));
        assertEquals(1, placements.size());
        var bounds = placements.get(0).bounds();
        var hit = layout.sourceAt(bounds.x() + 9, bounds.y() + 9).orElseThrow();
        assertEquals(x + 9, hit.x());
        assertEquals(y + 9, hit.y());
    }

    @Test void onlyThreeFactoriesReacquireTheHeldContainerWithoutOpeningData() {
        assertEquals(18, SecurityCraftDevice.values().length);
        assertEquals(List.of(SecurityCraftDevice.BRIEFCASE, SecurityCraftDevice.DISGUISE, SecurityCraftDevice.HOLDER),
                java.util.Arrays.stream(SecurityCraftDevice.values()).filter(SecurityCraftDevice::handContainer).toList());
    }

    @Test void modifierKeepsEveryOptionBesideTheSocketGrid() {
        var image = new DesktopWindowBounds(0, 0, 176, 166);
        var widgets = List.of(new DesktopNativeView.Widget("first", "option", null,
                        new DesktopWindowBounds(178, 10, 120, 20), true, true),
                new DesktopNativeView.Widget("disabled", "slider", null,
                        new DesktopWindowBounds(178, 85, 120, 20), true, false));
        var view = new DesktopNativeView("modifier", image, image, List.of(), widgets);
        for (var device : List.of(SecurityCraftDevice.MODULES, SecurityCraftDevice.ENTITY)) {
            var layout = new SecurityCraftWindows(device).layout(view);
            for (var button : widgets) assertEquals(1, layout.placements(button.bounds()).size());
            cell(layout, 79, 19);
            assertTrue(layout.placements(new DesktopWindowBounds(7, 83, 18, 18)).isEmpty());
        }
    }

    @Test void cookingKeepsTheRecipeButtonFlameAndFullOutputWell() {
        for (var device : List.of(SecurityCraftDevice.FURNACE, SecurityCraftDevice.SMOKER, SecurityCraftDevice.BLAST)) {
            var layout = layout(device, 176, 84);
            cell(layout, 55, 16);
            cell(layout, 55, 52);
            for (var area : List.of(new DesktopWindowBounds(20, 34, 20, 18),
                    new DesktopWindowBounds(56, 36, 14, 14), new DesktopWindowBounds(79, 35, 24, 16),
                    new DesktopWindowBounds(111, 30, 26, 26))) {
                var mapped = layout.placements(area);
                assertEquals(1, mapped.size());
                assertEquals(area.width(), mapped.get(0).bounds().width());
                assertEquals(area.height(), mapped.get(0).bounds().height());
            }
            assertTrue(layout.placements(new DesktopWindowBounds(7, 83, 18, 18)).isEmpty());
        }
    }

    @Test void fullSelectorAndPageControlsSurviveTheOriginalInventoryBoundary() {
        for (var device : List.of(SecurityCraftDevice.PROJECTOR, SecurityCraftDevice.DISGUISE)) {
            var layout = layout(device, 176, device == SecurityCraftDevice.PROJECTOR ? 153 : 84);
            for (var control : List.of(new DesktopWindowBounds(-99, 12, 100, 20),
                    new DesktopWindowBounds(-121, 132, 20, 20), new DesktopWindowBounds(-64, 132, 20, 20))) {
                var placements = layout.placements(control);
                assertEquals(1, placements.size());
                var bounds = placements.get(0).bounds();
                assertEquals(control.width(), bounds.width());
                assertEquals(control.height(), bounds.height());
                var hit = layout.sourceAt(bounds.x() + 1, bounds.y() + 1).orElseThrow();
                assertEquals(control.x() + 1, hit.x());
                assertEquals(control.y() + 1, hit.y());
            }
            assertTrue(layout.placements(new DesktopWindowBounds(-190, 7, 3, 150)).isEmpty());
            assertTrue(layout.placements(new DesktopWindowBounds(-186, 154, 186, 3)).isEmpty());
            cell(layout, 79, device == SecurityCraftDevice.PROJECTOR ? 22 : 19);
            assertTrue(layout.placements(new DesktopWindowBounds(7, 152, 18, 18)).isEmpty());
        }
    }

    @Test void scannerStorageAndTradeRowsRemainSeparatedFromInventory() {
        var scanner = layout(SecurityCraftDevice.SCANNER, 246, 115);
        for (int i = 0; i < 10; ++i) cell(scanner, 5 + i * 18, 19);
        for (int i = 0; i < 27; ++i) cell(scanner, 187 + i % 3 * 18, 28 + i / 3 * 18);
        cell(scanner, 158, 88);
        assertTrue(scanner.placements(new DesktopWindowBounds(15, 103, 54, 4)).isEmpty());
        assertTrue(scanner.placements(new DesktopWindowBounds(14, 114, 18, 18)).isEmpty());
        var trade = layout(SecurityCraftDevice.TRADE, 176, 167);
        cell(trade, 146, 132);
        assertTrue(trade.placements(new DesktopWindowBounds(7, 166, 18, 18)).isEmpty());
    }

    @Test void titleCutKeepsTheTopRightLensAndAllStorageCells() {
        var trophy = layout(SecurityCraftDevice.TROPHY, 176, 167);
        cell(trophy, 153, 5);
        assertTrue(trophy.placements(new DesktopWindowBounds(26, 6, 110, 9)).isEmpty());
        var pocket = layout(SecurityCraftDevice.POCKET, 256, 158);
        for (int i = 0; i < 56; ++i) cell(pocket, 123 + i % 7 * 18, 7 + i / 7 * 18);
        assertTrue(pocket.placements(new DesktopWindowBounds(8, 146, 60, 6)).isEmpty());
        var offset = new DesktopWindowBounds(6, 116, 110, 20);
        assertEquals(offset.height(), pocket.placements(offset).get(0).bounds().height());
        assertTrue(pocket.placements(new DesktopWindowBounds(7, 157, 162, 72)).isEmpty());
        assertEquals(1, pocket.placements(new DesktopWindowBounds(184, 157, 56, 9)).size());
        for (int y : List.of(170, 192, 214)) {
            var icon = new DesktopWindowBounds(175, y, 16, 16);
            var mapped = pocket.placements(icon).get(0).bounds();
            assertEquals(16, mapped.width());
            assertEquals(16, mapped.height());
            var source = pocket.sourceAt(mapped.x() + 8, mapped.y() + 8).orElseThrow();
            assertEquals(183, source.x());
            assertEquals(y + 8, source.y());
            assertEquals(1, pocket.placements(new DesktopWindowBounds(192, y + 4, 40, 9)).size());
        }
    }
}
