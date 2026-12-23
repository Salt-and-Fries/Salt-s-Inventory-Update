package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SilentGearWindowTest {
    @Test void publisherChannelNamesDistinguishThe12111AlloyPacket() {
        assertEquals("alloy_maker_update", SilentGearMenus.WorkChannel.ALLOY_UPDATE.path);
        assertEquals("toggle_work_mode", SilentGearMenus.WorkChannel.WORK_MODE.path);
        assertEquals("network", SilentGearMenus.WorkChannel.FORGE.path);
    }

    @Test void workModePacketsUseOnlyTheOriginalTwoForms() {
        for (byte mode = 0; mode < 2; mode++) {
            assertEquals(mode, SilentGearMenus.workMode(new byte[]{mode}, false));
            assertEquals(mode, SilentGearMenus.workMode(new byte[]{14, mode}, true));
        }
        assertEquals(-1, SilentGearMenus.workMode(new byte[]{}, false));
        assertEquals(-1, SilentGearMenus.workMode(new byte[]{1}, true));
        assertEquals(-1, SilentGearMenus.workMode(new byte[]{13, 1}, true));
        assertEquals(-1, SilentGearMenus.workMode(new byte[]{14, 2}, true));
        assertEquals(-1, SilentGearMenus.workMode(new byte[]{14, 1}, false));
        assertEquals(-1, SilentGearMenus.workMode(new byte[]{-1}, false));
    }

    @Test void editorKeepsItsLastBookRowAndOmitsPlayerSlots() {
        var image = new DesktopWindowBounds(0, 0, 176, 222);
        var view = new DesktopNativeView("book", image, image, List.of(
                new DesktopNativeView.Slot(0, new DesktopWindowBounds(7, 17, 18, 18), false, true),
                new DesktopNativeView.Slot(53, new DesktopWindowBounds(151, 107, 18, 18), false, true),
                new DesktopNativeView.Slot(54, new DesktopWindowBounds(7, 139, 18, 18), true, true)
        ), List.of());
        var grid = SilentGearWindow.grid(view).regions().get(0);
        assertEquals(new DesktopWindowBounds(7, 17, 162, 108), grid.source());
        assertFalse(grid.contains(10, 139));
        var machine = SilentGearWindow.machine(view).regions().get(0);
        assertTrue(machine.contains(119, 81));
        assertTrue(machine.contains(165, 18));
        assertFalse(machine.contains(8, 83));
    }
}
