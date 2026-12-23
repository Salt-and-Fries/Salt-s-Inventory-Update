package com.salts_inventory_update.compat.refined;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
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
        @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            if (context.model() instanceof RefinedFlowSession flow && context instanceof DesktopInputContext<?, ?> input)
                flow.siu$flushFlow(input);
        }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            return RefinedLayout.compose(context.nativeView());
        }
    }
}
