package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class StationLayoutTest {
    private static DesktopNativeView.Widget widget(String name, int x, int y, int width, int height, boolean visible) {
        return new DesktopNativeView.Widget(name + x, "station." + name, null,
            new DesktopWindowBounds(x, y, width, height), visible, true);
    }

    private static DesktopNativeLayout layout(DesktopNativeView.Widget... widgets) {
        var image = new DesktopWindowBounds(0, 0, 176, 166);
        var view = new DesktopNativeView("station.StationScreen", image, image, List.of(), List.of(widgets));
        return StationLayout.layout(view, 174);
    }

    @Test void unconnectedSlabRetainsGridArrowResultAndConfiguredControlsOnly() {
        var clear = widget("IconButton", 152, 31, 12, 12, true);
        var repeat = widget("IconButton", 13, 5, 12, 12, true);
        var plan = layout(clear, repeat, widget("SideTabButton", -44, -22, 22, 28, false));
        assertTrue(plan.regions().stream().noneMatch(r -> r.exterior()));
        assertTrue(plan.placements(new DesktopWindowBounds(29, 16, 54, 54)).get(0).interactive());
        assertTrue(plan.placements(new DesktopWindowBounds(88, 34, 25, 15)).get(0).interactive());
        assertTrue(plan.placements(new DesktopWindowBounds(119, 30, 26, 26)).get(0).interactive());
        assertTrue(plan.placements(new DesktopWindowBounds(7, 83, 18, 18)).isEmpty());
        var hit = plan.placements(clear.bounds()).get(0).bounds();
        assertEquals(139, hit.x());
        assertEquals(26, hit.y());
        assertEquals(158, plan.sourceAt(hit.x() + 6, hit.y() + 6).orElseThrow().x());
        assertEquals(0, plan.placements(repeat.bounds()).get(0).bounds().x());
    }

    @Test void craftingTweaksKeepsThePublisherColumnBesideTheGridAndClearOfTheBarrel() {
        var tab = widget("SideTabButton", -23, -22, 22, 28, true);
        var controls = new DesktopNativeView.Widget[4];
        controls[0] = tab;
        for (int i = 0; i < 3; i++) {
            controls[i + 1] = new DesktopNativeView.Widget("tweak/" + i,
                    "net.blay09.mods.craftingtweaks.api.impl.InternalClientMethodsImpl$1", null,
                    new DesktopWindowBounds(11, 17 + i * 18, 16, 16), true, true);
        }
        var plan = layout(controls);
        assertTrue(plan.placements(tab.bounds()).get(0).exterior());
        for (int i = 0; i < 3; i++) {
            var hits = plan.placements(controls[i + 1].bounds());
            assertEquals(1, hits.size());
            var hit = hits.get(0);
            assertTrue(hit.interactive() && !hit.exterior());
            assertEquals(new DesktopWindowBounds(0, 2 + i * 18, 16, 16), hit.bounds());
        }
        assertEquals(19, plan.placements(new DesktopWindowBounds(30, 17, 16, 16)).get(0).bounds().x());
    }

    @Test void westAndEastTabsShareSeamAndKeepUnoccupiedHeaderClickThrough() {
        var east = widget("SideTabButton", -23, -22, 22, 28, true);
        var west = widget("SideTabButton", -44, -22, 22, 28, true);
        var plan = layout(east, west, widget("EditBox", -120, 182, 90, 12, false));
        assertEquals(1, plan.placements(west.bounds()).size());
        assertTrue(plan.placements(east.bounds()).get(0).exterior());
        assertEquals(-23, plan.exteriorSourceAt(-23, -7).orElseThrow().x());
        assertTrue(plan.exteriorSourceAt(-73, -7).isEmpty());
        assertTrue(plan.exteriorSourceAt(-73, 182).isPresent());
        assertTrue(plan.exteriorSourceAt(-73, 183).isEmpty());
        for (int i = 0; i < 54; i++) {
            var cell = new DesktopWindowBounds(-118 + i % 6 * 18, 16 + i / 6 * 18, 18, 18);
            var hits = plan.placements(cell);
            assertEquals(1, hits.size());
            assertTrue(hits.get(0).interactive() && hits.get(0).exterior());
        }
    }

    @Test void rightPanelAttachesToOuterWindowWithSearchAndPaging() {
        var search = widget("EditBox", 181, 182, 64, 12, true);
        var next = widget("IconButton", 289, 182, 12, 12, true);
        var tab = widget("SideTabButton", 177, -22, 22, 28, true);
        var plan = layout(tab, search, next);
        assertEquals(121, plan.width());
        assertEquals(56, plan.height());
        assertEquals(175, plan.placements(tab.bounds()).get(0).bounds().x());
        assertEquals(179, plan.placements(search.bounds()).get(0).bounds().x());
        assertEquals(287, plan.placements(next.bounds()).get(0).bounds().x());
        assertEquals(180, plan.exteriorSourceAt(178, 198).orElseThrow().x());
        assertTrue(plan.exteriorSourceAt(178, 199).isEmpty());
    }
}
