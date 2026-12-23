package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ActuallyWindowTest {
    @Test void everyPanelSeparatesTheFirstInventoryCell() {
        assertEquals(25, Set.copyOf(ActuallyMenus.PATHS).size());
        for (var path : ActuallyMenus.PATHS) {
            int top = switch (path) {
                case "drill" -> 58;
                case "feeder" -> 74;
                case "filter", "sack" -> 94;
                case "ranged_collector" -> 90;
                case "void_sack" -> 47;
                default -> 97;
            };
            var layout = ActuallyWindow.layout(path, 39);
            assertFalse(layout.regions().isEmpty(), path);
            assertTrue(layout.placements(new DesktopWindowBounds(80, top, 16, 16)).isEmpty(), path);
        }
    }

    @Test void onlyDoubleCrusherHasSplitControlAndEachSackHasOneAutoInsertControl() {
        var split = new DesktopWindowBounds(-10, 0, 16, 16);
        assertTrue(ActuallyWindow.layout("grinder", 39).placements(split).isEmpty());
        assertTrue(ActuallyWindow.layout("grinder", 42).placements(split).get(0).exterior());
        for (String sack : Set.of("sack", "void_sack"))
            assertEquals(1, ActuallyWindow.layout(sack, 0).regions().stream()
                    .filter(r -> r.exterior() && r.id().equals("insert") && r.interactive()).count());
    }

    @Test void rejectsUnknownOrAmbiguousSackButtons() {
        for (byte i = 0; i <= 4; i++) assertEquals(i, ActuallyMenus.button(new byte[]{i}));
        assertEquals(-1, ActuallyMenus.button(new byte[0]));
        assertEquals(-1, ActuallyMenus.button(new byte[]{0, 1}));
        assertEquals(-1, ActuallyMenus.button(new byte[]{5}));
        assertEquals(-1, ActuallyMenus.button(new byte[]{-1}));
    }
}
