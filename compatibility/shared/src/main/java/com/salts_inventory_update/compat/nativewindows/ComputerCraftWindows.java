package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** CC and its peripheral add-on expose physical inventories alongside their terminals. */
final class ComputerCraftWindows {
    private ComputerCraftWindows() { }

    static void install() {
        NativeWindowPolish.install("computercraft", "computercraft:printer", ComputerCraftWindows::printer);
        // A single socket is narrower than its localized header. Let the template
        // reserve the title and two controls, then center the untouched native rim.
        NativeWindowPolish.installTemplate("computercraft", "computercraft:disk_drive",
                () -> new MockupNativeTemplate<>(ComputerCraftWindows::drive));
        NativeWindowPolish.install("advancedperipherals", "advancedperipherals:memory_card_container",
                ComputerCraftWindows::manager);
    }

    static DesktopNativeLayout printer(DesktopNativeView view) {
        // The ink socket has a 26px rim. Keep the entire path of the printing
        // animation between that socket and the two six-cell paper trays.
        return workspace(view, "printer", 13, new DesktopWindowBounds(8, 21, 160, 45), 176);
    }

    static DesktopNativeLayout drive(DesktopNativeView view) {
        return workspace(view, "disk", 1, new DesktopWindowBounds(75, 30, 26, 26), 176);
    }

    static DesktopNativeLayout manager(DesktopNativeView view) {
        // The card at (79,29) and the live owner at y=53 are centered together.
        // Slot bounds alone lose the name, and a taller crop repeats Inventory.
        return workspace(view, "machine", 1, new DesktopWindowBounds(4, 18, 166, 50), 174);
    }

    private static DesktopNativeLayout workspace(DesktopNativeView view, String name, int expected,
                                                  DesktopWindowBounds body, int width) {
        int count = 0;
        for (var slot : view.slots()) {
            if (slot.player()) continue;
            var b = slot.bounds();
            if (b.x() < body.x() || b.y() < body.y() || b.x() + b.width() > body.x() + body.width()
                    || b.y() + b.height() > body.y() + body.height()) return NativeWindowPolish.machine(view);
            count++;
        }
        if (count != expected || view.imageBounds().width() != width) return NativeWindowPolish.machine(view);
        return DesktopNativeLayout.builder().keep(name, body, 0, 0).build();
    }
}
