package com.salts_inventory_update.compat.refined;

import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** RS stretches the search results before adding inventory slots. Use the actual
 * resized slots as the seam, so a larger GUI scale never drops a working row. */
final class RefinedLayout {
    private RefinedLayout() {}

    static DesktopNativeLayout compose(DesktopNativeView view) {
        var image = view.imageBounds();
        boolean monitor = view.screenType().endsWith(".AutocraftingMonitorScreen");
        boolean portable = view.screenType().endsWith(".PortableGridScreen");
        boolean upgradePanel = image.width() == 210 || image.width() == 211;
        int width = upgradePanel ? 176 : image.width();
        int height = view.slots().stream().filter(DesktopNativeView.Slot::player)
                .mapToInt(slot -> slot.bounds().y() - 13).min().orElse(image.height() - 4);
        int left = monitor ? 87 : 0;
        int top = 4;
        // Keep the native search icon and box, controller status, chain state,
        // progress labels and tabs. The desktop supplies the draggable title.
        var body = new DesktopWindowBounds(4, top, width - 8, height - top);
        var plan = DesktopNativeLayout.builder().keep("work", body, left, 0);
        if (!view.screenType().endsWith(".AutocrafterScreen")) {
            int right = view.widgets().stream().map(DesktopNativeView.Widget::bounds)
                    .filter(w -> w.x() > 6 && w.y() <= 15 && w.y() + w.height() > 6)
                    .mapToInt(DesktopWindowBounds::x).min().orElse(168);
            if (right > 7) plan.hide(new DesktopWindowBounds(6, 5, right - 6, 12));
        }
        if (monitor) plan.keep("tasks", new DesktopWindowBounds(-87, 0, 91, 183), 0, 0);
        if (portable)
            plan.exterior("disk", new DesktopWindowBounds(-27, 3, 30, 26), -29, DesktopInsets.SALT.top());
        int rightEdge = left + body.width() + DesktopInsets.SALT.horizontal();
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
}
