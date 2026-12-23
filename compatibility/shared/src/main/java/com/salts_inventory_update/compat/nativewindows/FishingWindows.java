package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class FishingWindows {
    private FishingWindows() {}

    static void install() {
        if (!DesktopEnvironment.isModLoaded(FishingMenus.STAR)
                && !DesktopEnvironment.isModLoaded(FishingMenus.SELLING)) return;
        DesktopClientApi.onClientStarted(client -> FishingMenus.bind());
        NativeWindowPolish.installTemplate(FishingMenus.STAR, FishingMenus.BOX, Box::new);
        NativeWindowPolish.install(FishingMenus.SELLING, FishingMenus.BIN, view -> face(176, 80));
    }

    private static final class Box implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            // The right wing is painted only while a rod occupies slot zero.
            // Exclude those three hit targets when the publisher hides them.
            return face(context.model().getSlot(0).hasItem() ? 176 : 154, 75);
        }
    }

    static DesktopNativeLayout face(int width, int height) {
        return DesktopNativeLayout.builder()
                .keep("gear", new DesktopWindowBounds(0, 0, width, height), 0, 0).build();
    }
}
