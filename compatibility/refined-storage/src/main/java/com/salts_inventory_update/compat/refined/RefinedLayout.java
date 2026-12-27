package com.salts_inventory_update.compat.refined;

import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** RS stretches the search results before adding inventory slots. Use the actual
 * resized slots as the seam, so a larger GUI scale never drops a working row. */
public final class RefinedLayout {
    private RefinedLayout() {}

    /** Both publishers draw a nine-column 18px grid. The rendered hit runs
     * from the first inner pixel through the trailing edge, inclusive. Pass
     * coordinates relative to the appropriate row bank, including scroll. */
    public static int gridCell(int x, int y) {
        if (x <= 0 || x >= 9 * 18 || y <= 0 || x % 18 == 0 || y % 18 == 0) return -1;
        return y / 18 * 9 + x / 18;
    }

    static DesktopNativeLayout compose(DesktopNativeView view, boolean universal, boolean flowDetails) {
        var image = view.imageBounds();
        if (view.screenType().endsWith(".UpgradeScreen")) return selection(view);
        boolean monitor = view.screenType().endsWith(".AutocraftingMonitorScreen")
                || view.screenType().endsWith(".StepCraftingMonitorScreen");
        boolean stepMachine = view.screenType().endsWith(".StepCrafterScreen")
                || view.screenType().endsWith(".StepRequesterScreen");
        boolean portable = view.screenType().endsWith(".PortableGridScreen");
        // Step machines have two columns of upgrades, extending three rows past the ghost filters.
        boolean upgradePanel = image.width() == 210 || image.width() == 211 || stepMachine;
        // Flow draws a 255px frame in its 256px image.
        int width = upgradePanel ? 176 : view.screenType().endsWith(".FlowGridScreen") ? 255 : image.width();
        int height = view.slots().stream().filter(DesktopNativeView.Slot::player)
                .mapToInt(slot -> slot.bounds().y() - 13).min().orElse(image.height() - 4);
        int left = monitor ? 83 : 0;
        int top = 4;
        // Keep the native search icon and box, controller status, chain state,
        // progress labels and tabs. The desktop supplies the draggable title.
        var body = new DesktopWindowBounds(4, top, width - 8, height - top);
        var plan = DesktopNativeLayout.builder().keep("work", body, left, 0);
        // Flow replaces its title with a framed resource icon and name while inspecting a graph.
        if (!flowDetails && !stepMachine && !view.screenType().endsWith("AutocrafterScreen") && !view.screenType().endsWith(".MagnetScreen")) {
            int right = view.widgets().stream().map(DesktopNativeView.Widget::bounds)
                    .filter(w -> w.x() > 6 && w.x() < width - 6 && w.y() <= 15 && w.y() + w.height() > 6)
                    .mapToInt(DesktopWindowBounds::x).min().orElse(width - 6);
            if (right > 7) plan.hide(new DesktopWindowBounds(6, 5, right - 6, 12));
        }
        // The native frame steps inward below the scrollbar or fallback
        // card. Stop copying its right lip at that seam, not at the generic
        // bottom of the work area. Keep the full 18px cells and mode buttons.
        if (view.screenType().endsWith(".CraftingGridScreen"))
            plan.hide(new DesktopWindowBounds(171, image.height() - 155, 18, 60));
        if (view.screenType().endsWith(".PatternGridScreen"))
            plan.hide(new DesktopWindowBounds(171, image.height() - 97, 18, 3));
        if (view.screenType().endsWith(".SecurityManagerScreen"))
            plan.hide(new DesktopWindowBounds(171, 38, 22, 22));
        if (monitor) plan.keep("tasks", new DesktopWindowBounds(-83, 4, 83, 175), 0, 0);
        if (portable)
            plan.exterior("disk", new DesktopWindowBounds(-27, 3, 30, 26), -29, DesktopInsets.SALT.top());
        int rightEdge = left + body.width() + DesktopInsets.SALT.horizontal();
        if (portable) {
            // Both held and placed portable grids draw their battery beside
            // the removed player inventory. Preserve the meter and its tooltip.
            for (var widget : view.widgets()) {
                var meter = widget.bounds();
                if (!widget.visible() || !widget.type().endsWith(".ProgressWidget") || meter.y() < height) continue;
                var plate = new DesktopWindowBounds(meter.x() - 3, meter.y() - 4, meter.width() + 8, meter.height() + 8);
                plan.exterior("battery", plate, rightEdge, DesktopInsets.SALT.top());
                rightEdge += plate.width();
                break;
            }
        }
        if (upgradePanel) {
            int bottom = view.slots().stream().filter(s -> !s.player() && s.bounds().x() >= 176)
                    .mapToInt(s -> s.bounds().y() + s.bounds().height() + 5).max().orElse(82);
            plan.exterior("upgrades", new DesktopWindowBounds(180, 0, image.width() - 180, bottom),
                    rightEdge, DesktopInsets.SALT.top() - 4);
        }
        // Wireless Upgrades adds columns beyond the 193px grid without
        // expanding the host image. The last column may have fewer than six
        // cells. Derive each strip from the slots present on this connection.
        if (image.width() == 193) {
            for (int x = 203; ; x += 30) {
                int bottom = 0;
                for (var slot : view.slots()) {
                    var cell = slot.bounds();
                    if (!slot.player() && cell.x() == x)
                        bottom = Math.max(bottom, cell.y() + cell.height() + 5);
                }
                if (bottom == 0) break;
                plan.exterior("wireless-" + x, new DesktopWindowBounds(x - 6, 0, 30, bottom),
                        rightEdge, DesktopInsets.SALT.top() - 4);
                rightEdge += 30;
            }
        }
        if (universal) {
            // The three tabs straddle the discarded inventory frame. Only the leftmost three
            // pixels are beneath the frame, keeping the entire native 24x22 hit area live.
            int bottom = DesktopInsets.SALT.top() + body.height() + DesktopInsets.SALT.bottom();
            var tabs = new DesktopWindowBounds(image.width() - (monitor ? 4 : 21), image.height() - 78, 32, 78);
            plan.exterior("universal", tabs, rightEdge - 3, Math.max(DesktopInsets.SALT.top(), bottom - 78));
            rightEdge += 29;
        }
        // Each 18px native side button has its own hit area. Wrap only on
        // shallow machines, preserving the top-to-bottom reading order.
        int start = portable ? 28 : 0;
        int rows = Math.max(1, (body.height() + DesktopInsets.SALT.bottom() - start) / 20);
        int index = 0;
        for (var widget : view.widgets()) {
            var w = widget.bounds();
            if (!widget.visible() || w.width() != 18 || w.height() != 18 || w.x() >= 0 && w.x() < image.width())
                continue;
            int x = w.x() < 0 ? -18 - 20 * (index / rows) : rightEdge + 20 * (index / rows);
            plan.exterior("action-" + index, w, x, DesktopInsets.SALT.top() + start + 20 * (index % rows));
            ++index;
        }
        return plan.build();
    }

    private static DesktopNativeLayout selection(DesktopNativeView view) {
        // This matrix configures which player slots the upgrade may touch.
        // Keep the marked selectors alongside the filters and mass controls.
        // The two mass-select icons reach x=189, beyond the last cell.
        int width = 172;
        var plan = DesktopNativeLayout.builder()
                .keep("work", new DesktopWindowBounds(19, 4, width, 155), 0, 0)
                .hide(new DesktopWindowBounds(21, 5, 160, 12))
                // Remove the old equipment junction and right-hand border,
                // preserving both mass controls at (183,76) and (183,134).
                .hide(new DesktopWindowBounds(19, 68, 2, 76))
                .hide(new DesktopWindowBounds(188, 4, 3, 72))
                .hide(new DesktopWindowBounds(189, 76, 2, 6))
                .hide(new DesktopWindowBounds(188, 82, 3, 52))
                .hide(new DesktopWindowBounds(189, 134, 2, 6))
                .hide(new DesktopWindowBounds(188, 140, 3, 19));
        int y = DesktopInsets.SALT.top(), index = 0;
        for (var widget : view.widgets()) {
            var w = widget.bounds();
            if (!widget.visible() || w.x() >= 0 || w.width() != 18 || w.height() != 18) continue;
            plan.exterior("action-" + index++, w, -18, y);
            y += 20;
        }
        int equipmentY = Math.max(y + 12, DesktopInsets.SALT.top() + 64);
        for (var widget : view.widgets()) {
            var w = widget.bounds();
            if (widget.visible() && w.x() == 4 && w.y() == 57 && w.width() == 10 && w.height() == 10)
                plan.exterior("curios-button", w, -15, equipmentY - 11);
        }
        plan.exterior("equipment", new DesktopWindowBounds(0, 68, 19, 76), -19, equipmentY);
        if (view.imageBounds().width() == 225)
            plan.exterior("upgrades", new DesktopWindowBounds(195, 0, 30, 82),
                    width + DesktopInsets.SALT.horizontal(), DesktopInsets.SALT.top() - 4);
        view.widgetBounds("wireless-curios").ifPresent(w -> plan.exterior("curios", w, -20 - w.width(),
                DesktopInsets.SALT.top() + Math.max(0, w.y() - 4)));
        return plan.build();
    }
}
