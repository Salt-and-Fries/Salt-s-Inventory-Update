package com.salts_inventory_update.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.salts_inventory_update.api.client.desktop.DesktopChromeMetrics;
import org.junit.jupiter.api.Test;

class WindowTitleTest {
    @Test void compactButtonsRecoverOnlyWholeTitles() {
        var chrome = DesktopChromeMetrics.SALT;
        int space = 178 - chrome.titleLeftPadding() - chrome.controlsWidth(2);
        assertEquals(142, space);
        assertEquals(136, WindowTitle.budget(space, 54, true));
        assertEquals(136, WindowTitle.budget(space, 136, true));
        assertEquals(137, WindowTitle.budget(space, 137, true));
        assertEquals(140, WindowTitle.budget(space, 140, true));
        assertEquals(136, WindowTitle.budget(space, 141, true));
        assertEquals(136, WindowTitle.budget(space, 140, false));
        assertEquals(0, WindowTitle.budget(-8, 14, true));
    }
}
