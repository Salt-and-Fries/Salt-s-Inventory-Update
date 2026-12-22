package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import java.util.ArrayList;
import java.util.List;
import static com.salts_inventory_update.compat.nativewindows.AetherIIWindows.Station.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class AetherIIGuidebookTest {
    @Test void nativeLauncherMovesWithInventoryAndLeavesOuterCornersAvailable() {
        var tab = AetherIIGuidebook.bounds(178, 86, 100, 22, null, List.of()).get(0);
        assertEquals(39, tab.x());
        assertEquals(88, tab.y());
        assertTrue(tab.visual() && tab.interactive() && tab.constrainsWindow());
        assertEquals(DesktopHitRole.CONTROL, tab.role());
        for (int origin : new int[]{0, 173, 250}) {
            assertTrue(tab.contains(origin, 72, origin + 39, 160));
            assertTrue(tab.contains(origin, 72, origin + 138, 181));
            assertFalse(tab.contains(origin, 72, origin + 139, 181));
            assertFalse(tab.contains(origin, 72, origin + 138, 182));
        }
    }

    @Test void originalForgeControlsAndMaterialsAreCompleteWithoutPlayerCells() {
        var slots = new ArrayList<DesktopNativeView.Slot>();
        for (var pos : new int[][]{{29,65},{69,153},{91,153},{54,39},{106,39},{54,56},
                                    {106,56},{54,73},{106,73},{54,90},{106,90}}) {
            slots.add(new DesktopNativeView.Slot(slots.size(), new DesktopWindowBounds(pos[0]-1, pos[1]-1, 18, 18), false, true));
        }
        slots.add(new DesktopNativeView.Slot(11, new DesktopWindowBounds(7, 172, 18, 18), true, true));
        var layout = FORGE.layout(new DesktopNativeView("ArkeniumForgeScreen",
                new DesktopWindowBounds(0, 0, 176, 255), new DesktopWindowBounds(7, 38, 116, 132), slots, List.of()));
        for (var slot : slots) assertEquals(slot.player() ? 0 : 1, layout.placements(slot.bounds()).size());
        assertEquals(1, layout.placements(new DesktopWindowBounds(33, 20, 110, 16)).size());
        assertEquals(1, layout.placements(new DesktopWindowBounds(130, 63, 20, 20)).size());
        var point = layout.sourceAt(133, 53).orElseThrow();
        assertEquals(140, point.x());
        assertEquals(73, point.y());
    }

    @Test void recipeButtonsScrollRailsAndLiveSpritesHaveRoom() {
        assertTrue(DesktopNativeRegion.contains(CRAFTING.body, 5, 34));
        assertTrue(DesktopNativeRegion.contains(FURNACE.body, 136, 55));
        assertTrue(DesktopNativeRegion.contains(SMOKER.body, 20, 34));
        assertTrue(DesktopNativeRegion.contains(HOURGLASS.body, 9, 61));
        assertTrue(DesktopNativeRegion.contains(ALTAR.body, 166, 83));
        assertTrue(DesktopNativeRegion.contains(BENCH.body, 130, 70));
        // The 26px result well extends five pixels beyond its interactive item slot.
        assertTrue(DesktopNativeRegion.contains(BENCH.body, 138, 28));
        assertTrue(DesktopNativeRegion.contains(BENCH.body, 163, 53));
        assertTrue(DesktopNativeRegion.contains(PURIFIER.body, 161, 37));
    }

    @Test void onlyTheBookNeedsItsNativeTabLifecycle() {
        assertTrue(NativeOnlyMenus.IDS.contains("aether_ii:guidebook"));
        assertFalse(NativeOnlyMenus.IDS.contains("aether_ii:altar"));
        assertFalse(NativeOnlyMenus.IDS.contains("aether_ii:artisans_bench"));
    }
}
