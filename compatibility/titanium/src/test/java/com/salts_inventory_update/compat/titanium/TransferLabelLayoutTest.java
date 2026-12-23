package com.salts_inventory_update.compat.titanium;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransferLabelLayoutTest {
    @Test void editorKeepsEveryGhostCellAndBothUpgradesWithoutThePlayerSlots() {
        for (int index = 0; index < 20; index++)
            retained(43 + 18 * (index % 5), 20 + 18 * (index / 5), 18);
        retained(13, 28, 20);
        retained(13, 64, 18);
        retained(143, 28, 20);
        retained(143, 64, 20);
        var layout = TransferLabelLayout.EDITOR;
        for (int y : new int[]{101, 119, 137, 159})
            assertTrue(layout.placements(new DesktopWindowBounds(7, y, 162, 18)).isEmpty());
    }

    private static void retained(int x, int y, int size) {
        var placements = TransferLabelLayout.EDITOR.placements(new DesktopWindowBounds(x, y, size, size));
        assertEquals(1, placements.size());
        assertEquals(new DesktopWindowBounds(x - 5, y - 16, size, size), placements.get(0).bounds());
    }
}
