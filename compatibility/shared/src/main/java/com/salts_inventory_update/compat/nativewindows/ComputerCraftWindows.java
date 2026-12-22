package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** CC's printer and disk drive are physical inventories with live native artwork. */
final class ComputerCraftWindows {
    private ComputerCraftWindows() { }

    static void install() {
        NativeWindowPolish.install("computercraft", "computercraft:printer", ComputerCraftWindows::printer);
        // A single socket is narrower than its localized header. Let the template
        // reserve the title and two controls, then center the untouched native rim.
        NativeWindowPolish.installTemplate("computercraft", "computercraft:disk_drive",
                () -> new MockupNativeTemplate<>(ComputerCraftWindows::drive));
    }

    static DesktopNativeLayout printer(DesktopNativeView view) {
        // The ink socket has a 26px rim. Keep the entire path of the printing
        // animation between that socket and the two six-cell paper trays.
        return workspace(view, "printer", 13, new DesktopWindowBounds(8, 21, 160, 45));
    }

    static DesktopNativeLayout drive(DesktopNativeView view) {
        return workspace(view, "disk", 1, new DesktopWindowBounds(75, 30, 26, 26));
    }

    private static DesktopNativeLayout workspace(DesktopNativeView view, String name, int expected,
                                                   DesktopWindowBounds body) {
        int count = 0;
        for (var slot : view.slots()) {
            if (slot.player()) continue;
            var b = slot.bounds();
            if (b.x() < body.x() || b.y() < body.y() || b.x() + b.width() > body.x() + body.width()
                    || b.y() + b.height() > body.y() + body.height()) return NativeWindowPolish.machine(view);
            count++;
        }
        if (count != expected || view.imageBounds().width() != 176) return NativeWindowPolish.machine(view);
        return DesktopNativeLayout.builder().keep(name, body, 0, 0).build();
    }
}
