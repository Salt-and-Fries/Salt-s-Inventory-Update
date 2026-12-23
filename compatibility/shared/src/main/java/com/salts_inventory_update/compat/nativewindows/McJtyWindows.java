package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;

/** McJtyLib windows use a private widget tree. Retain its painted regions
 * and original hit tests, including controls outside the menu's image. */
final class McJtyWindows {
    private McJtyWindows() {}

    static void initializeClient() {
        if (!DesktopEnvironment.isModLoaded("mcjtylib")) return;
        DesktopClientApi.onClientStarted(client -> McJtyMenus.install());
        McJtyMenus.forInstalled((mod, name) ->
                NativeWindowPolish.install(mod, mod + ":" + name, view -> layout(name, view)));
    }

    static DesktopNativeLayout layout(String name, DesktopNativeView view) {
        int width = view.imageBounds().width();
        int height = view.imageBounds().height();
        int playerTop = height, playerLeft = width;
        for (var slot : view.slots()) {
            if (!slot.player()) continue;
            playerTop = Math.min(playerTop, slot.bounds().y());
            playerLeft = Math.min(playerLeft, slot.bounds().x());
        }
        // The two-pixel bevel belongs to the publisher's outside window.
        // The remaining inset contains gauges as close as three pixels to the edge.
        int bodyHeight = playerTop == height ? height - 4 : playerTop - 2;
        int bodyWidth = width - 4;
        var layout = DesktopNativeLayout.builder()
                .keep("machine", new DesktopWindowBounds(2, 2, bodyWidth, bodyHeight), 0, 0);
        if (playerTop < height && playerLeft >= 24) {
            // Large machines put real sockets, filters and energy gauges next to
            // the inventory. Keep the entire bank together, clear of the player.
            int bankWidth = playerLeft - 2;
            int bankHeight = height - 2 - playerTop;
            layout.keep("controls", new DesktopWindowBounds(2, playerTop, bankWidth, bankHeight),
                    bodyWidth + 2, Math.max(0, (bodyHeight - bankHeight) / 2));
            bodyWidth += bankWidth + 2;
        }
        if (name.equals("modular_storage") || name.equals("storage_scanner")) {
            // The native nine-cell ghost pattern and the quantity buttons
            // occupy a separate 66 x 208 panel two pixels west of the image.
            layout.exterior("pattern", new DesktopWindowBounds(-68, 0, 66, 208), -66, DesktopInsets.SALT.top());
        }
        // GuiSideWindow anchors its manual and style buttons on the nominal
        // image, even on inventory-free dials and redstone editors.
        layout.exterior("help-style", new DesktopWindowBounds(width, (height - 20) / 2 - 8, 18, 36),
                DesktopInsets.SALT.horizontal() + bodyWidth,
                DesktopInsets.SALT.top() + Math.max(0, (bodyHeight - 36) / 2));
        return layout.build();
    }
}
