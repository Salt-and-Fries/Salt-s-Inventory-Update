package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class WorkshopLayoutTest {
    private static DesktopNativeLayout layout(String screen, int caption) {
        var bounds = new DesktopWindowBounds(0, 0, 281, 172);
        var view = new DesktopNativeView(FurnitureAppliance.ROOT + "client.gui.screen." + screen + "Screen",
            bounds, bounds, List.of(), List.of());
        return WorkshopWindow.layout(view, caption);
    }

    private static void active(DesktopNativeLayout layout, int x, int y) {
        var placements = layout.placements(new DesktopWindowBounds(x - 1, y - 1, 18, 18));
        assertEquals(1, placements.size());
        var b = placements.get(0).bounds();
        var point = layout.sourceAt(b.x() + 1, b.y() + 1).orElseThrow();
        assertEquals(x, point.x());
        assertEquals(y, point.y());
    }

    @Test void workbenchKeepsRecipeControlsAndResultWithoutInventory() {
        var layout = layout("Workbench", 0);
        for (int i = 0; i < 12; i++) active(layout, 8 + i % 2 * 18, 18 + i / 2 * 18);
        active(layout, 188, 21);
        for (int y : new int[]{52, 70}) {
            var widget = new DesktopWindowBounds(184, y - 8, 26, 16);
            assertEquals(1, layout.placements(widget).size());
        }
        assertTrue(layout.placements(new DesktopWindowBounds(27, 145, 18, 18)).isEmpty());
    }

    @Test void legacyLetterKeepsCharacterCounterAboveTheInventory() {
        var screen = FurnitureAppliance.ROOT + "client.gui.screen.PostBoxScreen";
        var bounds = new DesktopWindowBounds(0, 0, 281, 172);
        var note = new DesktopNativeView.Widget("letter", screen + "$1", net.minecraft.network.chat.Component.empty(),
            new DesktopWindowBounds(118, 13, 113, 54), true, true);
        var layout = WorkshopWindow.layout(new DesktopNativeView(screen, bounds, bounds, List.of(), List.of(note)), 0);
        assertEquals(1, layout.placements(new DesktopWindowBounds(180, 70, 54, 9)).size());
        assertTrue(layout.placements(new DesktopWindowBounds(113, 89, 18, 18)).isEmpty());
    }

    @Test void addressesSendAndReplyStayOutsideAndOnlyControlsAcceptInput() {
        var layout = layout("PostBox", 95);
        for (int i = 0; i < 6; i++) active(layout, 235 + i % 2 * 18, 14 + i / 2 * 18);
        assertEquals(30, layout.exteriorSourceAt(-77, 41).orElseThrow().x());
        assertEquals(293, layout.exteriorSourceAt(187, 44).orElseThrow().x());
        var reply = layout.regions().stream().filter(region -> region.id().equals("reply")).findFirst().orElseThrow();
        assertTrue(reply.y() > layout.height() + 26);
        assertTrue(layout.exteriorSourceAt(88, reply.y() + 8).isEmpty());
        assertTrue(layout.exteriorSourceAt(179, 57).isEmpty());
        assertTrue(layout.placements(new DesktopWindowBounds(113, 89, 18, 18)).isEmpty());
        assertEquals(1, layout.regions().stream().filter(region -> region.id().equals("reply")).count());
        assertFalse(layout("PostBox", 0).regions().stream().anyMatch(region -> region.id().equals("reply")));
    }
}
