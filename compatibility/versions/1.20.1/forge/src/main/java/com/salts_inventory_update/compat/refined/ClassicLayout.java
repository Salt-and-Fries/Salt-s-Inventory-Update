package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.api.network.grid.GridType;
import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** Use the publisher's resized slots, including side rails drawn inside the
 * declared image. The monitor has no player inventory and keeps its full list. */
final class ClassicLayout {
    private ClassicLayout() {}

    static DesktopNativeLayout compose(DesktopNativeView view, GridType gridType) {
        var image = view.imageBounds();
        boolean grid = gridType != null;
        // The upgrade editor uses the inventory grid to select automation
        // destinations. Its 36 cells and labels are part of the controls.
        boolean upgrade = view.screenType().endsWith(".UpgradeScreen");
        // The wide Interface expands by two or four columns while its
        // right-hand upgrade strip keeps the same width.
        boolean tieredInterface = view.screenType().endsWith(".TieredInterfaceScreen");
        boolean requester = view.screenType().endsWith(".TieredRequesterScreen");
        int width = grid ? 193 : upgrade ? 176
                : tieredInterface || image.width() == 211 ? image.width() - 35 : image.width();
        int bottom = upgrade ? image.height() - 4 : view.slots().stream().filter(DesktopNativeView.Slot::player)
                .mapToInt(cell -> cell.bounds().y() - (requester ? 0 : 13)).min().orElse(image.height() - 4);
        var body = new DesktopWindowBounds(4, 4, width - 8, bottom - 4);
        var plan = DesktopNativeLayout.builder().keep("work", body, 0, 0);
        int titleEnd = view.widgets().stream().map(DesktopNativeView.Widget::bounds)
                .filter(w -> w.x() > 6 && w.x() < width - 6 && w.y() <= 15 && w.y() + w.height() > 6)
                .mapToInt(DesktopWindowBounds::x).min().orElse(width - 6);
        // Interface uses the title row to distinguish its import from its export cells.
        if (titleEnd > 8 && !view.screenType().endsWith(".InterfaceScreen")
                && !tieredInterface)
            plan.hide(new DesktopWindowBounds(6, 5, titleEnd - 8, 12));
        // The publisher's bottom textures start below the stretched rows.
        // Start in the empty margin immediately below the scrollbar or
        // second pattern cell. The stretched frame otherwise leaves a dark
        // horizontal pixel row just above its lower-right step.
        if (gridType == GridType.CRAFTING)
            plan.hide(new DesktopWindowBounds(172, image.height() - 156 + 1, 17, 59));
        if (gridType == GridType.PATTERN)
            plan.hide(new DesktopWindowBounds(172, image.height() - 169 + 59, 17, 14));
        // The Requester's editable amount shares its row with the
        // inventory caption. Preserve the whole text box and its frame.
        if (requester) plan.hide(new DesktopWindowBounds(6, bottom - 14, 76, 14));
        if (image.width() > width && !requester) {
            int rail = width + 4;
            int height = view.slots().stream().filter(s -> !s.player() && s.bounds().x() >= rail)
                    .mapToInt(s -> s.bounds().y() + s.bounds().height() + 5).max().orElse(82);
            plan.exterior("rail", new DesktopWindowBounds(rail, 0, image.width() - rail, height),
                    body.width() + DesktopInsets.SALT.horizontal(), DesktopInsets.SALT.top() - 4);
        }
        int rows = Math.max(1, (body.height() + DesktopInsets.SALT.bottom()) / 20);
        int index = 0;
        for (var widget : view.widgets()) {
            var w = widget.bounds();
            if (widget.visible() && w.x() < 0 && w.width() == 18 && w.height() == 18) {
                plan.exterior("control-" + index, w, -18 - 20 * (index / rows),
                        DesktopInsets.SALT.top() + 20 * (index % rows));
                ++index;
            }
        }
        view.widgetBounds("rs-tabs").ifPresent(w -> plan.exterior("tabs", w, 0, -w.height()));
        return plan.build();
    }
}
