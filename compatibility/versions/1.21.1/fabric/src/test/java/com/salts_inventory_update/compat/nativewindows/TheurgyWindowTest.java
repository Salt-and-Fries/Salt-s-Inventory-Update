package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TheurgyWindowTest {
    @Test void editorsKeepControlsWhileSplittingOffThePlayerGrid() {
        for (boolean modern : new boolean[] {false, true}) {
            var list = new TheurgyWindow(TheurgyMenus.LIST, modern).layout();
            assertEquals(modern ? 214 : 206, list.regions().get(0).source().width());
            assertEquals(1, list.placements(new DesktopWindowBounds(22, 21, 162, 36)).size());
            assertEquals(1, list.placements(new DesktopWindowBounds(181, 75, 18, 18)).size());
            assertTrue(list.placements(new DesktopWindowBounds(34, 120, 18, 18)).isEmpty());
            var attribute = new TheurgyWindow(TheurgyMenus.ATTRIBUTE, modern).layout();
            assertEquals(modern ? 241 : 233, attribute.regions().get(0).source().width());
            assertEquals(1, attribute.placements(new DesktopWindowBounds(16, 21, 208, 18)).size());
            assertEquals(1, attribute.placements(new DesktopWindowBounds(208, 61, 18, 18)).size());
            assertTrue(attribute.placements(new DesktopWindowBounds(40, 106, 18, 18)).isEmpty());
            assertTrue(attribute.placements(new DesktopWindowBounds(16, 0, 208, 12)).isEmpty());
        }
    }

    @Test void onlyCodeDefinedGuiBuildsWithASampleMessageExposeTheBrowserHandler() {
        for (var editor : TheurgyMenus.values()) {
            assertFalse(new TheurgyWindow(editor, false).supportsGhostIngredients());
            assertFalse(new TheurgyWindow(editor, true, false).supportsGhostIngredients());
            assertTrue(new TheurgyWindow(editor, true, true).supportsGhostIngredients());
        }
        assertEquals("theurgy:list_filter", TheurgyMenus.LIST.id(TheurgyMenus.LEGACY));
        assertEquals("codedefinedgui:attribute_filter", TheurgyMenus.ATTRIBUTE.id(TheurgyMenus.MODERN));
    }
}
