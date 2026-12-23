package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class DireWindowsTest {
    private static void mapped(DesktopNativeLayout layout, DesktopWindowBounds source, boolean exterior) {
        var placements = layout.placements(source);
        assertEquals(1, placements.size());
        var target = placements.get(0);
        assertEquals(exterior, target.exterior());
        assertEquals(source.width(), target.bounds().width());
        assertEquals(source.height(), target.bounds().height());
        for (int dx : new int[]{0, source.width()-1}) for (int dy : new int[]{0, source.height()-1}) {
            int x = target.bounds().x()+dx, y = target.bounds().y()+dy;
            var point = exterior ? layout.exteriorSourceAt(x, y) : layout.sourceAt(x, y);
            assertEquals(new DesktopNativeLayout.Point(target.regionId(), source.x()+dx, source.y()+dy), point.orElseThrow());
        }
    }

    @Test void machineTrayDoesNotDuplicateThePlayerGrid() {
        for (String name : DireMenus.BLOCKS) {
            var layout = DireWindows.machine(name, false);
            int inventoryY = name.equals("inventory_holder") ? 101 : 83;
            assertTrue(layout.placements(new DesktopWindowBounds(7, inventoryY, 162, 54)).isEmpty(), name);
            mapped(layout, new DesktopWindowBounds(7, 53, 162, 18), false);
        }
        mapped(DireWindows.machine("blockbreakert2", false), new DesktopWindowBounds(-25, -21, 18, 72), false);
        mapped(DireWindows.machine("inventory_holder", false), new DesktopWindowBounds(43, -29, 90, 18), false);
        mapped(DireWindows.machine("inventory_holder", false), new DesktopWindowBounds(26, 81, 141, 18), false);
    }

    @Test void sensorBlockStatePanelIsExteriorOnlyWhileVisible() {
        var list = new DesktopWindowBounds(-125, -21, 90, 87);
        mapped(DireWindows.machine("sensort2", true), list, true);
        assertTrue(DireWindows.machine("sensort2", false).placements(list).isEmpty());
        assertTrue(DireWindows.machine("clickert2", true).placements(list).isEmpty());
    }

    @Test void portableItemsKeepTheirGaugesAndExcludeTheInventoryCaption() {
        for (var name : List.of("potion_canister", "pocket_generator"))
            mapped(DireWindows.portable(name, List.of()), new DesktopWindowBounds(8, 5, 18, 73), false);
        assertTrue(DireWindows.portable("fuel_canister", List.of())
                .placements(new DesktopWindowBounds(8, 72, 60, 9)).isEmpty());
    }

    @Test void toolShelfWrapsWithoutReplacingEquipmentOrShowingEmptyInventorySlots() {
        var tools = IntStream.range(0, 10).mapToObj(i -> new DesktopNativeView.Slot(i,
                new DesktopWindowBounds(7 + (i % 9) * 18, 83 + (i / 9) * 18, 18, 18), true, true)).toList();
        var layout = DireWindows.portable("tool_settings", tools);
        for (var slot : tools) mapped(layout, slot.bounds(), false);
        mapped(layout, new DesktopWindowBounds(43, 65, 126, 18), false);
        assertTrue(layout.placements(new DesktopWindowBounds(25, 101, 18, 18)).isEmpty());
    }
}
