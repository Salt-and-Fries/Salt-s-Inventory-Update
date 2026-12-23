package com.salts_inventory_update.compat.nativewindows;

import static org.junit.jupiter.api.Assertions.*;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;

final class AgritechWindowTest {
    @Test void separateFacesRetainEachMachineAndOmitBothNativeCaptions() {
        for (var machine : AgritechMenus.values()) {
            var layout = new AgritechWindow(machine).layout();
            var face = layout.regions().get(0).source();
            int inventoryCaption = switch (machine) {
                case BASIC, ADVANCED, COMPOSTER -> 78;
                case BURNER -> 71;
                case CAPACITOR -> 60;
                case SILO, SPREADER -> 148;
            };
            assertTrue(layout.placements(new DesktopWindowBounds(0, 0, 176, 14)).isEmpty());
            assertTrue(layout.placements(new DesktopWindowBounds(0, inventoryCaption, 176, 94)).isEmpty());
            assertEquals(1, layout.placements(face).size());
        }
    }

    @Test void specialTargetsIncludeProgressHotspotsAndFullHeightEnergyBar() {
        inside(AgritechMenus.BASIC, 40, 18, 7, 54);
        inside(AgritechMenus.ADVANCED, 31, 18, 6, 54);
        inside(AgritechMenus.COMPOSTER, 85, 18, 6, 54);
        inside(AgritechMenus.BURNER, 76, 28, 24, 24);
        inside(AgritechMenus.BURNER, 163, 14, 6, 54);
        inside(AgritechMenus.CAPACITOR, 8, 19, 160, 34);
        for (var machine : new AgritechMenus[]{AgritechMenus.SILO, AgritechMenus.SPREADER}) {
            inside(machine, 7, 18, 162, 126);
            inside(machine, 175, 18, 18, 18);
            inside(machine, 181, 45, 6, 98);
        }
    }

    private static void inside(AgritechMenus machine, int x, int y, int width, int height) {
        var layout = new AgritechWindow(machine).layout();
        var hits = layout.placements(new DesktopWindowBounds(x, y, width, height));
        assertEquals(1, hits.size(), machine.name());
        assertEquals(width, hits.get(0).bounds().width());
        assertEquals(height, hits.get(0).bounds().height());
        assertTrue(hits.get(0).interactive());
    }
}
