package com.salts_inventory_update.compat.drawers;

import com.buuz135.functionalstorage.block.tile.EnderDrawerTile;
import com.buuz135.functionalstorage.block.tile.StorageControllerTile;
import com.hrznstudio.titanium.container.BasicAddonContainer;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.Set;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class DrawerClient {
    private DrawerClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register("functionalstorage", () -> {
            var type = DrawerWindows.install();
            // Keep structural eligibility for third-party Titanium menus. A native
            // capability for the entire shared type would include unrelated tools.
            if (type != null) DesktopClientApi.registerMatcher(DrawerVersion.DRAWERS, 95, Set.of(type),
                    lookup -> DrawerWindows.owns(lookup.menu()),
                    lookup -> new View(((BasicAddonContainer) lookup.menu()).getProvider(), client.font.width(lookup.title())));
            DrawerVersion.installArmoryClient();
        }));
    }

    private static final class View implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        private final DesktopNativeLayout layout;

        private View(Object provider, int titleWidth) {
            layout = provider instanceof StorageControllerTile<?> ? DrawerLayout.controller(DrawerVersion.CONTROLLER_PRIORITY, titleWidth)
                    : provider instanceof EnderDrawerTile ? DrawerLayout.ender(DrawerVersion.ENDER_PREVIEW, DrawerVersion.DRAWER_PRIORITY)
                    : DrawerLayout.drawer();
        }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            return layout;
        }
    }
}
