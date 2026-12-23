package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class McJtyWindowsTest {
    private static DesktopNativeView view(int width, int height, int left, int top) {
        var bounds = new DesktopWindowBounds(0, 0, width, height);
        return new DesktopNativeView("publisher", bounds, bounds, left == 0 ? List.of() : List.of(
                new DesktopNativeView.Slot(7, new DesktopWindowBounds(left, top, 18, 18), true, true)), List.of());
    }

    @Test void manualStaysAccessibleWhenItsOriginalPositionOverlapsTheRemovedInventory() {
        var layout = McJtyWindows.layout("machine_infuser", view(180, 152, 9, 69));
        assertEquals(67, layout.height());
        assertTrue(layout.sourceAt(7, 67).isEmpty());
        var manual = layout.exteriorSourceAt(200, 47).orElseThrow();
        assertEquals(188, manual.x());
        assertEquals(66, manual.y());
    }

    @Test void storageKeepsCraftingAndSearchControlsButNoBackpackCells() {
        var layout = McJtyWindows.layout("storage_scanner", view(256, 244, 85, 161));
        var quantity = layout.exteriorSourceAt(-16, 223).orElseThrow();
        assertEquals(-18, quantity.x());
        assertEquals(199, quantity.y());
        var search = layout.sourceAt(279, 80).orElseThrow();
        assertEquals("controls", search.regionId());
        assertEquals(27, search.x());
        assertEquals(202, search.y());
        for (var region : layout.regions()) assertFalse(region.contains(85, 161));
    }

    @Test void composerAndScreenNeverCutThroughTheLastModuleRows() {
        var composer = McJtyWindows.layout("composer", view(336, 238, 164, 141));
        var projector = McJtyWindows.layout("projector", view(336, 238, 164, 141));
        var screen = McJtyWindows.layout("screen", view(256, 224, 84, 141));
        for (var layout : List.of(composer, projector, screen)) {
            assertEquals(220, layout.height());
            assertEquals("controls", layout.sourceAt(12, 140).orElseThrow().regionId());
            assertTrue(layout.regions().stream().noneMatch(r -> r.contains(164, 141)));
        }
        assertEquals(1, composer.placements(new DesktopWindowBounds(97, 132, 18, 18)).size());
        assertEquals(1, screen.placements(new DesktopWindowBounds(6, 133, 18, 18)).size());
    }

    @Test void outputFrameAndLowerBevelDoNotStayOnTheCraftingGrid() {
        var crafter = McJtyWindows.layout("crafter", view(256, 238, 84, 141));
        assertEquals(136, crafter.height());
        var frame = crafter.placements(new DesktopWindowBounds(27, 138, 42, 42));
        assertEquals(1, frame.size());
        assertEquals("controls", crafter.sourceAt(279, 26).orElseThrow().regionId());
        assertEquals(138, crafter.sourceAt(279, 26).orElseThrow().y());
        assertTrue(crafter.regions().stream().noneMatch(r -> r.contains(18, 222)));
        var scanner = McJtyWindows.layout("scanner", view(256, 238, 84, 141));
        assertTrue(scanner.regions().stream().noneMatch(r -> r.contains(18, 222)));
    }

    @Test void xnetSideSizeKeepsChannelOneAndTheEntireLocalScrollbar() {
        var controller = McJtyWindows.layout("controller", view(256, 236, 90, 156));
        var router = McJtyWindows.layout("router", view(256, 236, 0, 0));
        for (var layout : List.of(controller, router)) {
            assertEquals(332, layout.width());
            assertEquals(-39, layout.sourceAt(39, 22).orElseThrow().x());
            assertEquals(229, layout.sourceAt(162, 227).orElseThrow().y());
        }
        assertTrue(controller.regions().stream().noneMatch(r -> r.contains(90, 156)));
        assertEquals(245, router.sourceAt(323, 227).orElseThrow().x());
    }

    @Test void hiddenCardNeverCapturesTheEdgeOfThePatternPanel() {
        var template = new McJtyWindows("modular_storage", 128);
        var card = new DesktopWindowBounds(-19, 65, 18, 18);
        assertNull(template.nativeSlotBounds(1, card));
        var well = new DesktopWindowBounds(4, 240, 18, 18);
        assertSame(well, template.nativeSlotBounds(1, well));
        var recipe = new DesktopWindowBounds(-62, 126, 18, 18);
        assertSame(recipe, template.nativeSlotBounds(539, recipe));
    }

    @Test void remoteScreenHasNoMachineCellsAndPreservesTheDisplayHitOrigin() {
        for (int pixels : List.of(128, 150)) {
            var layout = McJtyWindows.tablet(view(200, 190, 84, 141), pixels);
            assertEquals(pixels + 4, layout.width());
            assertEquals(pixels + 4, layout.height());
            var first = layout.sourceAt(2, 2).orElseThrow();
            assertEquals(25, first.x());
            assertEquals(20, first.y());
            for (String menu : List.of("screen_remote", "screen_remote_creative")) {
                var window = new McJtyWindows(menu, pixels);
                assertNull(window.nativeSlotBounds(7, new DesktopWindowBounds(12, 135, 18, 18)));
                assertNull(window.nativeSlotBounds(11, new DesktopWindowBounds(84, 141, 18, 18)));
            }
        }
    }

    @Test void linkedTabletsRetainTheirOwnSlotAndOnlyOpenMatchingEditors() {
        assertTrue(McJtyMenus.opens("storage_scanner_remote", "rftoolsstorage:tablet_scanner"));
        assertTrue(McJtyMenus.opens("screen_remote_creative", "rftoolsutility:tablet_screen"));
        assertTrue(McJtyMenus.opens("redstone_information", "rftoolsutility:tablet_redstone"));
        assertTrue(McJtyMenus.opens("tablet", "rftoolsutility:tablet_screen"));
        assertFalse(McJtyMenus.opens("screen_remote", "rftoolsstorage:tablet_scanner"));
        assertFalse(McJtyMenus.opens("filter_module", "other:filter_module"));
    }

    @Test void noInventoryRetainsFullControlSurface() {
        var layout = McJtyWindows.layout("dialing_device", view(256, 224, 0, 0));
        assertEquals(252, layout.width());
        assertEquals(220, layout.height());
        assertEquals(220, layout.sourceAt(12, 218).orElseThrow().y());
    }
}
