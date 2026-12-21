package com.salts_inventory_update.compat.toms_storage.client;

import com.salts_inventory_update.compat.toms_storage.TomsStorageCompat;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TerminalSearchPopupTest {
    private static int hit(double x, double y) {
        return TomsStorageDesktopWindows.searchPopupIndex(x, y, 100, 50, 150);
    }

    @Test void onlyRowsSupportedByTheNativeSettingsAreClickable() {
        assertEquals(0, hit(106, 56));
        assertEquals(1, hit(120, 74));
        assertEquals(2, hit(120, 92));
        assertEquals(TomsStorageCompat.LEGACY ? -1 : 3, hit(120, 110));
        assertEquals(-1, hit(120, 128));
    }

    @Test void frameDoesNotToggleSearchSettings() {
        assertEquals(-1, hit(120, 55.9));
        assertEquals(-1, hit(105.9, 60));
        assertEquals(-1, hit(244, 60));
    }
}
