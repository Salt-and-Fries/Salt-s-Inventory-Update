package com.salts_inventory_update.compat.logistics;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class LogisticsWindowsTest {
    private static void visible(DesktopNativeLayout layout, int x, int y, int w, int h) {
        var cells = layout.placements(new DesktopWindowBounds(x, y, w, h));
        assertEquals(1, cells.size());
        var bounds = cells.get(0).bounds();
        assertEquals(new DesktopNativeLayout.Point("editor", x, y),
                layout.sourceAt(bounds.x(), bounds.y()).orElseThrow());
        assertEquals(new DesktopNativeLayout.Point("editor", x + w - 1, y + h - 1),
                layout.sourceAt(bounds.x() + w - 1, bounds.y() + h - 1).orElseThrow());
    }

    @Test void samplesHeaderAndBackButtonStayIndependentOfInventory() {
        for (int y : new int[]{122, 152}) {
            var grid = LogisticsWindows.layout("filter", y, null);
            visible(grid, 8, 5, 160, 13);
            if (y == 152) visible(grid, 7, 33, 162, 90);
            else visible(grid, 7, 47, 18, 18);
            assertTrue(grid.placements(new DesktopWindowBounds(8, y - 10, 158, 84)).isEmpty());
        }
    }

    @Test void channelActionsAndBothUpgradeRowsFitAboveDivider() {
        for (String name : List.of("node", "clipboard")) {
            var editor = LogisticsWindows.layout(name, 0, null);
            var picker = LogisticsWindows.SETTINGS;
            visible(editor, picker.x(), picker.y(), picker.width(), picker.height());
            assertEquals(201, picker.x() + picker.width() - 9);
            assertEquals(36, picker.y() + 11);
            assertTrue(picker.y() + picker.height() < 182);
            visible(editor, 8, 4, 240, 31);
            visible(editor, 166, 66, 57, 90);
            visible(editor, 156, 182, 92, 12);
            assertTrue(editor.placements(new DesktopWindowBounds(6, 200, 244, 96)).isEmpty());
        }
    }

    @Test void toolsAndFullWidthDetailPagesKeepTheirOwnCoordinates() {
        var setter = LogisticsWindows.layout("pattern_setter", 0, null);
        visible(setter, 8, LogisticsWindows.PATTERN_FEEDBACK_Y, 160, 9);
        assertTrue(LogisticsWindows.PATTERN_FEEDBACK_Y + 9 <= 27);
        visible(setter, 61, 27, 18, 42);
        visible(setter, 84, 38, 79, 30);
        assertTrue(setter.placements(new DesktopWindowBounds(8, 72, 160, 84)).isEmpty());
        visible(LogisticsWindows.layout("recipe_card", 0, null), 7, 19, 172, 18);
        var page = new DesktopWindowBounds(0, 0, 380, 252);
        for (String name : List.of("filter", "recipe_card")) {
            var layout = LogisticsWindows.layout(name, 152, page);
            assertEquals(new DesktopNativeLayout.Point("details", 379, 251), layout.sourceAt(379, 251).orElseThrow());
            assertTrue(layout.sourceAt(380, 251).isEmpty());
            assertTrue(layout.sourceAt(379, 252).isEmpty());
        }
    }
}
