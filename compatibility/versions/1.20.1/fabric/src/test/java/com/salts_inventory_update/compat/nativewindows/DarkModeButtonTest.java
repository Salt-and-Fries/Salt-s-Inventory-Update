package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowRegion;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DarkModeButtonTest {
    private static int placement(int desired, int y, int width, DesktopWindowRegion trash) {
        return DarkModeButton.placement(desired, y, width, trash, null, List.of()).get(0).x();
    }

    @Test void usesAtmOffsetsAndKeepsButtonInsideInventoryWidth() {
        assertEquals(50, placement(50, 111, 176, null));
        assertEquals(0, placement(Integer.MIN_VALUE, 111, 176, null));
        assertEquals(116, placement(Integer.MAX_VALUE, 111, 176, null));
        assertEquals(50, placement(50, 111, 176,
            DesktopWindowRegion.visualAndInteractive(60, 81, 30, 30)));
    }

    @Test void movedTrashTabAlwaysLeavesAnAccessibleButton() {
        for (int desired : new int[]{0, 4, 50, 76, 116, Integer.MAX_VALUE}) {
            for (int tabX = -30; tabX <= 176; tabX++) {
                var tab = DesktopWindowRegion.visualAndInteractive(tabX, 104, 30, 26);
                int x = placement(desired, 111, 176, tab);
                assertTrue(x >= 0 && x + 60 <= 176);
                assertTrue(x + 60 <= tabX || x >= tabX + 30);
            }
        }
    }

    @Test void guidebookAndThemeAvoidEachOtherAndTheMovedTrashSlot() {
        for (int x = -30; x <= 178; x++) {
            for (int y = 82; y <= 135; y++) {
                var trash = DesktopWindowRegion.visualAndInteractive(x, y, 30, 26);
                var book = AetherIIGuidebook.bounds(178, 86, 100, 22, trash, List.of());
                var theme = DarkModeButton.placement(50, 93, 178, trash, book.get(0), List.of());
                assertSame(book, AetherIIGuidebook.bounds(178, 86, 100, 22, trash, book));
                assertSame(theme, DarkModeButton.placement(50, 93, 178, trash, book.get(0), theme));
                for (var button : List.of(book.get(0), theme.get(0))) {
                    assertTrue(button.x() >= 0 && button.x() + button.width() <= 178 && button.y() >= 88);
                    assertTrue(separate(button, trash));
                }
                assertTrue(separate(book.get(0), theme.get(0)));
            }
        }
    }

    private static boolean separate(DesktopWindowRegion a, DesktopWindowRegion b) {
        return a.x() + a.width() <= b.x() || b.x() + b.width() <= a.x()
            || a.y() + a.height() <= b.y() || b.y() + b.height() <= a.y();
    }
}
