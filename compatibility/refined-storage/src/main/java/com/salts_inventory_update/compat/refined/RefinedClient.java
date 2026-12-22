package com.salts_inventory_update.compat.refined;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class RefinedClient {
    private RefinedClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(mc -> CompatibilityRegistrations.register("refinedstorage", () ->
                DesktopClientApi.registerNativeMatcher(RefinedVersion.id(), 95, RefinedWindows.install(),
                        lookup -> true, lookup -> new RefinedVersion.View())));
    }

    abstract static class Template implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            return RefinedLayout.compose(context.nativeView());
        }
    }
}
