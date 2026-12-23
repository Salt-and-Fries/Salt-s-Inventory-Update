package com.salts_inventory_update.layout;

import static org.junit.jupiter.api.Assertions.*;

import com.salts_inventory_update.api.client.desktop.DesktopHudLayout;
import com.salts_inventory_update.api.client.desktop.DesktopHudSlot;
import com.salts_inventory_update.api.client.desktop.DesktopTransform;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;

class InventoryPlacementTest {
    private static final DesktopWindowBounds PLAYER = new DesktopWindowBounds(231, 182, 178, 86);
    private static final DesktopWindowBounds GRID = new DesktopWindowBounds(210, 8, 218, 323);

    @Test void onlyNewOverlapFromAGrowingChildPageTriggersAnotherFit() {
        var module = new DesktopWindowBounds(211, 60, 214, 122);
        var tallerFilter = new DesktopWindowBounds(211, 60, 198, 170);
        assertTrue(InventoryPlacement.grewOver(module, tallerFilter, PLAYER));
        assertTrue(InventoryPlacement.grewOver(new DesktopWindowBounds(8, 120, 210, 120),
                new DesktopWindowBounds(8, 120, 250, 120), PLAYER));
        assertFalse(InventoryPlacement.grewOver(tallerFilter, module, PLAYER));
        assertFalse(InventoryPlacement.grewOver(module, new DesktopWindowBounds(211, 80, 214, 122), PLAYER));
        assertFalse(InventoryPlacement.grewOver(tallerFilter, GRID, PLAYER));
        assertFalse(InventoryPlacement.grewOver(module, tallerFilter,
                new DesktopWindowBounds(430, 182, 178, 86)));
    }

    @Test void playerAloneOrWithShortWindowKeepsDefaultCenter() {
        assertSame(PLAYER, InventoryPlacement.fit(PLAYER, 640, 450, 8, 8, List.of(), List.of()));
        var shortWindow = new DesktopWindowBounds(231, 8, 178, 174);
        assertSame(PLAYER, InventoryPlacement.fit(PLAYER, 640, 450, 8, 8, List.of(shortWindow), List.of()));
    }

    @Test void tallCraftingGridIncludesItsLeftRailAndAvoidsThePlayersTitleBar() {
        var placed = InventoryPlacement.fit(PLAYER, 640, 450, 8, 8, List.of(GRID),
                DesktopHudLayout.standard(640, 450, 4).slots());
        assertEquals(new DesktopWindowBounds(436, 182, 178, 86), placed);
        assertSame(placed, InventoryPlacement.fit(placed, 640, 450, 8, 8, List.of(GRID), List.of()));
    }

    @Test void respectsTransformedHudAndFullAttachmentWidth() {
        var offhand = new DesktopHudSlot(DesktopHudSlot.Kind.OFFHAND, 0, new DesktopTransform(467, 186, 2), true, true);
        var wider = new DesktopWindowBounds(219, 182, 203, 86);
        assertEquals(new DesktopWindowBounds(436, 182, 203, 86), InventoryPlacement.fit(
                wider, 655, 420, 8, 8, List.of(GRID), List.of(offhand.withVisibility(false))));
        assertEquals(new DesktopWindowBounds(436, 234, 203, 86), InventoryPlacement.fit(
                wider, 655, 420, 8, 8, List.of(GRID), List.of(offhand)));
    }

    @Test void findsARealGapBetweenNeighborsOrPreservesTheOriginalWhenBlocked() {
        var neighbor = new DesktopWindowBounds(435, 172, 197, 138);
        assertEquals(new DesktopWindowBounds(24, 182, 178, 86), InventoryPlacement.fit(
                PLAYER, 640, 420, 8, 8, List.of(GRID, neighbor), List.of()));
        var blocked = new DesktopWindowBounds(8, 8, 624, 434);
        assertSame(PLAYER, InventoryPlacement.fit(PLAYER, 640, 450, 8, 8, List.of(blocked), List.of()));
        assertSame(PLAYER, InventoryPlacement.fit(PLAYER, 150, 180, 8, 8, List.of(GRID), List.of()));
    }
}
