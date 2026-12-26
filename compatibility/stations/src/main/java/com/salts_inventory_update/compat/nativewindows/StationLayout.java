package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.ArrayList;
import java.util.Comparator;

/** Native 1.0.4 skin. Keep the result halo and arrow, leave both vanilla labels and the player grid behind. */
final class StationLayout {
    private static final DesktopWindowBounds GRID = new DesktopWindowBounds(27, 15, 121, 56);
    private static final int PANEL_WIDTH = 131;
    private static final int TAB_TOP = -22;

    private StationLayout() {}

    static DesktopNativeLayout layout(DesktopNativeView view, int windowWidth) {
        var tabs = new ArrayList<DesktopWindowBounds>();
        for (var w : view.widgets())
            if (w.visible() && w.type().endsWith(".SideTabButton")) tabs.add(w.bounds());
        boolean left = !tabs.isEmpty() && tabs.get(0).x() < 0;
        int panelX = left ? -130 : 175;
        boolean footer = false;
        var controls = new ArrayList<DesktopWindowBounds>();
        int x = GRID.x(), y = GRID.y();
        for (var w : view.widgets()) {
            if (!w.visible()) continue;
            var b = w.bounds();
            if (!tabs.isEmpty() && b.x() >= panelX && b.x() < panelX + PANEL_WIDTH && b.y() >= 180) {
                footer = true;
            } else if (w.type().endsWith(".IconButton") || w.type().startsWith(CraftingGridActions.ROOT)) {
                // Button rows, spacing and offsets are independently configurable. Preserve
                // those positions without pulling the player slots under an offset button.
                controls.add(b);
                x = Math.min(x, b.x());
                y = Math.min(y, b.y());
            }
        }
        var plan = DesktopNativeLayout.builder().keep("station", GRID, GRID.x() - x, GRID.y() - y);
        for (int i = 0; i < controls.size(); i++) {
            var b = controls.get(i);
            plan.move("control/" + i, b, b.x() - x, b.y() - y);
        }
        if (tabs.isEmpty()) return plan.build();

        // Tabs share a one-pixel seam and overlap the top of the native panel.
        // Capture the union just once. Leave unused directions click-through.
        int dockX = left ? 1 - PANEL_WIDTH : windowWidth - 1;
        plan.exterior("neighbors", new DesktopWindowBounds(panelX, TAB_TOP, PANEL_WIDTH,
            (footer ? 199 : 183) - TAB_TOP), dockX, TAB_TOP);
        tabs.sort(Comparator.comparingInt(DesktopWindowBounds::x));
        int edge = panelX;
        for (var tab : tabs) {
            if (tab.x() > edge) plan.hide(new DesktopWindowBounds(edge, TAB_TOP, tab.x() - edge, -TAB_TOP));
            edge = tab.x() + tab.width();
        }
        if (edge < panelX + PANEL_WIDTH)
            plan.hide(new DesktopWindowBounds(edge, TAB_TOP, panelX + PANEL_WIDTH - edge, -TAB_TOP));
        return plan.build();
    }
}
