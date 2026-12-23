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

    @Test void hiddenCardNeverCapturesTheEdgeOfThePatternPanel() {
        var template = new McJtyWindows("modular_storage");
        var card = new DesktopWindowBounds(-19, 65, 18, 18);
        assertNull(template.nativeSlotBounds(1, card));
        var well = new DesktopWindowBounds(4, 240, 18, 18);
        assertSame(well, template.nativeSlotBounds(1, well));
        var recipe = new DesktopWindowBounds(-62, 126, 18, 18);
        assertSame(recipe, template.nativeSlotBounds(539, recipe));
    }

    @Test void noInventoryRetainsFullControlSurface() {
        var layout = McJtyWindows.layout("dialing_device", view(256, 224, 0, 0));
        assertEquals(252, layout.width());
        assertEquals(220, layout.height());
        assertEquals(220, layout.sourceAt(12, 218).orElseThrow().y());
    }
}
