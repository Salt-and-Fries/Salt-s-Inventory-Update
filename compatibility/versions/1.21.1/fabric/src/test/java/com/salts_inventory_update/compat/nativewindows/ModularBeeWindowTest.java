package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModularBeeWindowTest {
    @Test void machineArtKeepsGaugesAndAllFourUpgradeSlots() {
        for (String name : new String[]{"bee_extractor", "modular_beehive_core", "modular_centrifuge_core"}) {
            var layout = ModularBeeWindow.layout(name);
            assertEquals(1, layout.placements(new DesktopWindowBounds(13, 16, 11, 54)).size());
            assertEquals(new DesktopWindowBounds(170, 54, 18, 18),
                    layout.placements(new DesktopWindowBounds(177, 61, 18, 18)).get(0).bounds());
            assertTrue(layout.placements(new DesktopWindowBounds(7, 83, 18, 18)).isEmpty());
        }
    }

    @Test void hatchesKeepNativeConfigAndStorageContent() {
        var exporter = ModularBeeWindow.layout(ModularBeeMenus.EXPORT);
        assertEquals(1, exporter.placements(new DesktopWindowBounds(130, 22, 14, 14)).size());
        assertEquals(1, exporter.placements(new DesktopWindowBounds(130, 50, 14, 14)).size());
        var importer = ModularBeeWindow.layout(ModularBeeMenus.IMPORT);
        assertEquals(1, importer.placements(new DesktopWindowBounds(25, 15, 126, 64)).size());
        assertTrue(importer.placements(new DesktopWindowBounds(7, 93, 18, 18)).isEmpty());
    }

    @Test void controlsCannotCrossMenuTypesOrAcceptInvalidValues() {
        assertTrue(ModularBeeMenus.valid(new byte[]{0, 1}, true, 48));
        assertFalse(ModularBeeMenus.valid(new byte[]{0, 1}, false, 48));
        assertFalse(ModularBeeMenus.valid(new byte[]{1, -1}, true, 48));
        assertFalse(ModularBeeMenus.valid(new byte[]{0, 1, 0}, true, 48));
        assertFalse(ModularBeeMenus.valid(new byte[]{2, 48}, true, 48));
        assertFalse(ModularBeeMenus.valid(new byte[]{2, -1}, true, 48));
        assertTrue(ModularBeeMenus.valid(new byte[]{2, 40}, true, 48));
        assertTrue(ModularBeeMenus.valid(new byte[]{3, 2, 1}, false, 48));
        assertFalse(ModularBeeMenus.valid(new byte[]{3, 2}, false, 48));
        assertFalse(ModularBeeMenus.valid(new byte[]{4, 0}, true, 48));
    }
}
