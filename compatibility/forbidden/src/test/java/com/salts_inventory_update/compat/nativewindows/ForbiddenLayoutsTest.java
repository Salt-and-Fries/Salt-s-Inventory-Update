package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class ForbiddenLayoutsTest {
    @Test void browserAttachesWhenItFitsAndScrollsWithTheFurnaceOtherwise() {
        for (int width : new int[]{320, 326, 327, 640}) for (int height : new int[]{180, 185, 186, 450}) {
            var plan = ForbiddenLayouts.clibano(width, height, DesktopInsets.SALT);
            boolean fits = width >= 327 && height >= 186;
            assertEquals(!fits, plan.scrollable());
            assertEquals(fits ? 176 : 311, plan.width());
            assertEquals(fits ? 113 : 186, plan.height());
            assertMapped(plan, new DesktopWindowBounds(-135, 0, 133, 186), fits);
            assertMapped(plan, new DesktopWindowBounds(-123, 35, 22, 22), fits);
            assertMapped(plan, new DesktopWindowBounds(0, 14, 176, 113), false);
            assertTrue(plan.placements(new DesktopWindowBounds(8, 139, 16, 16)).isEmpty());
        }
    }

    @Test void wandRibbonsFollowTheOuterEdgeWithoutWideningTheBody() {
        for (int width : new int[]{225, 226, 640}) {
            var plan = ForbiddenLayouts.wand(width, 54, DesktopInsets.SALT);
            assertEquals(width < 226 ? 210 : 176, plan.width());
            assertMapped(plan, new DesktopWindowBounds(176, 22, 34, 24), width >= 226);
            assertMapped(plan, new DesktopWindowBounds(176, 50, 34, 24), width >= 226);
            assertMapped(plan, new DesktopWindowBounds(146, 106, 20, 20), false);
            assertTrue(plan.exteriorSourceAt(192, 55).isEmpty());
        }
        var longTitle = ForbiddenLayouts.wand(640, 200, DesktopInsets.SALT);
        assertEquals(236, longTitle.width());
        assertEquals(252, longTitle.placements(new DesktopWindowBounds(176, 22, 34, 24)).get(0).bounds().x());
    }

    private static void assertMapped(DesktopNativeLayout plan, DesktopWindowBounds area, boolean exterior) {
        var mappings = plan.placements(area);
        assertEquals(1, mappings.size());
        var mapped = mappings.get(0);
        assertEquals(exterior, mapped.exterior());
        assertTrue(mapped.interactive());
        for (int dx : new int[]{0, area.width() - 1}) for (int dy : new int[]{0, area.height() - 1}) {
            int x = mapped.bounds().x() + dx;
            int y = mapped.bounds().y() + dy;
            var hit = (exterior ? plan.exteriorSourceAt(x, y) : plan.sourceAt(x, y)).orElseThrow();
            assertEquals((double) area.x() + dx, hit.x());
            assertEquals((double) area.y() + dy, hit.y());
        }
    }
}
