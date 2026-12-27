package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class LaserWindowsTest {
    @Test void tagPathsAllowNestedFoldersButCannotCreateUnrenderableIdentifiers() {
        for (String tag : new String[]{"minecraft:wool", "common.tools:ore_types/copper", "ores/gold", ":logs"})
            assertTrue(LaserWindows.validTag(tag), tag);
        for (String tag : new String[]{"", "forge:", "forge:ores:copper", "forge/ores:copper", "::wool"})
            assertFalse(LaserWindows.validTag(tag), tag);
    }

    private static void mapped(DesktopNativeLayout layout, boolean exterior, int x, int y, int width, int height) {
        var positions = layout.placements(new DesktopWindowBounds(x, y, width, height));
        assertEquals(1, positions.size());
        var target = positions.get(0);
        assertEquals(exterior, target.exterior());
        for (int dx : new int[]{0, width - 1}) for (int dy : new int[]{0, height - 1}) {
            int px = target.bounds().x() + dx, py = target.bounds().y() + dy;
            var hit = exterior ? layout.exteriorSourceAt(px, py) : layout.sourceAt(px, py);
            assertEquals(new DesktopNativeLayout.Point(target.regionId(), x + dx, y + dy), hit.orElseThrow());
        }
    }

    @Test void allSixFacesIncludeAdjacentBlocksAndTheCorrectHitTargets() {
        var layout = LaserWindows.layout("laser_node", false, false);
        for (int x = 6; x <= 146; x += 28) {
            mapped(layout, false, x + 4, -10, 16, 16);
            mapped(layout, false, x, 4, 24, 12);
        }
        mapped(layout, false, 61, 31, 54, 54);
        mapped(layout, false, 151, 77, 18, 18);
        assertTrue(layout.placements(new DesktopWindowBounds(7, 98, 162, 18)).isEmpty());
    }

    @Test void nodeCardReturnStaysAboveHolderAndDoesNotClipChannelButton() {
        for (String name : new String[]{"card_item", "card_fluid", "card_chemical", "card_energy", "card_redstone"}) {
            var layout = LaserWindows.layout(name, true, true);
            mapped(layout, true, -25, 1, 25, 20);
            mapped(layout, true, -93, 31, 90, 54);
            mapped(layout, false, 5, 65, 16, 16);
            assertTrue(LaserWindows.layout(name, false, false)
                    .placements(new DesktopWindowBounds(-25, 1, 25, 20)).isEmpty());
        }
    }

    @Test void holderAndSamplesRemainDistinctFromInventoryAndGhostSlots() {
        var holder = new DesktopWindowBounds(-93, 31, 90, 54);
        for (String name : new String[]{"laser_node", "card_item", "card_fluid", "card_chemical"}) {
            assertTrue(LaserWindows.layout(name, false, false).placements(holder).isEmpty());
            mapped(LaserWindows.layout(name, true, false), true, -93, 31, 90, 54);
        }
        for (String name : new String[]{"filter_tag", "filter_nbt"}) {
            var layout = LaserWindows.layout(name, false, false);
            mapped(layout, true, 176, 5, 18, 18);
            mapped(layout, false, 7, 25, 160, 132);
            assertTrue(layout.placements(new DesktopWindowBounds(7, 171, 162, 18)).isEmpty());
        }
        mapped(LaserWindows.layout("card_item", false, false), false, 43, 24, 90, 54);
        mapped(LaserWindows.layout("card_holder", false, false), false, 43, 16, 90, 54);
    }
}
