package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** Source coordinates in the Aether II 1.21.11 and 26.1.2 menu atlases.
 * Preserve the complete machine paths, book buttons, scroller and animated slots. */
final class AetherIIWindows {
    private AetherIIWindows() { }

    static void install() {
        for (var station : Station.values()) {
            NativeWindowPolish.installTemplate("aether_ii", "aether_ii:" + station.path,
                    () -> new MockupNativeTemplate<>(station::layout));
        }
    }

    enum Station {
        CRAFTING("skyroot_crafting_table", 10, 5, 17, 149, 54),
        FURNACE("holystone_furnace", 3, 20, 16, 117, 54),
        SMOKER("holystone_smoker", 3, 20, 16, 117, 54),
        HOURGLASS("amber_hourglass", 5, 9, 16, 133, 108),
        ALTAR("altar", 10, 9, 16, 158, 100),
        BENCH("artisans_bench", 2, 19, 9, 145, 62),
        FORGE("arkenium_forge", 11, 7, 20, 162, 150),
        PURIFIER("alkahest_purifier", 7, 15, 16, 153, 79);

        final String path;
        final int slots;
        final DesktopWindowBounds body;

        Station(String path, int slots, int x, int y, int width, int height) {
            this.path = path;
            this.slots = slots;
            this.body = new DesktopWindowBounds(x, y, width, height);
        }

        DesktopNativeLayout layout(DesktopNativeView view) {
            if (view.imageBounds().width() != 176) return NativeWindowPolish.machine(view);
            var layout = DesktopNativeLayout.builder().keep(path, body, 0, 0).build();
            int count = 0;
            for (var slot : view.slots()) {
                if (slot.player()) continue;
                if (layout.placements(slot.bounds()).isEmpty()) return NativeWindowPolish.machine(view);
                count++;
            }
            return count == slots ? layout : NativeWindowPolish.machine(view);
        }
    }
}
