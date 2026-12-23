package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class ComputerCraftWindowsTest {
    private DesktopNativeView view(List<DesktopNativeView.Slot> slots) {
        return new DesktopNativeView("cc", new DesktopWindowBounds(0, 0, 176, 166),
                new DesktopWindowBounds(7, 17, 162, 50), slots, List.of());
    }

    @Test void printerRetainsThirteenSlotsInkRimAndActivePath() {
        var slots = new ArrayList<DesktopNativeView.Slot>();
        slots.add(cell(0, 13, 35, false));
        for (int y : new int[]{22, 49}) for (int x = 0; x < 6; x++)
            slots.add(cell(slots.size(), 61 + 18*x, y, false));
        slots.add(cell(13, 8, 84, true));
        var layout = ComputerCraftWindows.printer(view(slots));
        assertEquals(160, layout.width());
        assertEquals(45, layout.height());
        assertEquals(1, layout.placements(new DesktopWindowBounds(8, 30, 26, 26)).size());
        assertEquals(1, layout.placements(new DesktopWindowBounds(34, 21, 25, 45)).size());
        for (var slot : slots) {
            var copies = layout.placements(slot.bounds());
            assertEquals(slot.player() ? 0 : 1, copies.size());
            if (!slot.player()) {
                var dest = copies.get(0).bounds();
                var nativePoint = layout.sourceAt(dest.x() + 9, dest.y() + 9).orElseThrow();
                assertEquals(slot.bounds().x() + 9, nativePoint.x());
                assertEquals(slot.bounds().y() + 9, nativePoint.y());
            }
        }
    }

    @Test void driveKeepsOversizedDiskSocketAndLeavesInventoryOutside() {
        var disk = cell(0, 80, 35, false);
        var player = cell(1, 8, 84, true);
        var layout = ComputerCraftWindows.drive(view(List.of(disk, player)));
        assertEquals(new DesktopWindowBounds(4, 4, 18, 18), layout.placements(disk.bounds()).get(0).bounds());
        assertEquals(26, layout.width());
        assertEquals(26, layout.height());
        assertTrue(layout.placements(player.bounds()).isEmpty());
        var titled = NativeBatchLayouts.center(layout, 84);
        assertEquals(84, titled.width());
        assertEquals(33, titled.placements(disk.bounds()).get(0).bounds().x());
        assertEquals(88, titled.sourceAt(42, 13).orElseThrow().x());
    }

    @Test void inventoryManagerKeepsTheOwnerBelowTheCard() {
        var player = cell(0, 7, 84, true);
        var card = cell(36, 79, 29, false);
        var layout = ComputerCraftWindows.manager(new DesktopNativeView("advancedperipherals",
                new DesktopWindowBounds(0, 0, 174, 165), new DesktopWindowBounds(78, 28, 18, 18),
                List.of(player, card), List.of()));
        assertEquals(new DesktopWindowBounds(74, 10, 18, 18), layout.placements(card.bounds()).get(0).bounds());
        assertTrue(layout.placements(player.bounds()).isEmpty());
        assertEquals(53, layout.sourceAt(83, 35).orElseThrow().y());
        assertTrue(layout.sourceAt(83, 54).isEmpty());
        assertFalse(NativeOnlyMenus.IDS.contains("advancedperipherals:memory_card_container"));
        assertTrue(NativeOnlyMenus.IDS.contains("advancedperipherals:keyboard_container"));
        assertTrue(NativeOnlyMenus.IDS.contains("advancedperipherals:smart_glasses_container"));
    }

    @Test void terminalsAndReadersKeepThePlayerMenu() {
        for (String name : List.of("computer", "pocket_computer_no_term", "pocket_computer_lectern", "turtle", "printout"))
            assertTrue(NativeOnlyMenus.IDS.contains("computercraft:" + name));
        assertFalse(NativeOnlyMenus.IDS.contains("computercraft:printer"));
        assertFalse(NativeOnlyMenus.IDS.contains("computercraft:disk_drive"));
    }

    private static DesktopNativeView.Slot cell(int id, int x, int y, boolean player) {
        return new DesktopNativeView.Slot(id, new DesktopWindowBounds(x-1, y-1, 18, 18), player, true);
    }
}
