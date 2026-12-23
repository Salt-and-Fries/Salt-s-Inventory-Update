package com.salts_inventory_update.compat.titanium;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Both controllers keep the sphere display and the two subscription buttons. */
public final class DysonClient implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private static final DesktopNativeLayout CONTROLLER = DesktopNativeLayout.builder()
            .keep("sphere", new DesktopWindowBounds(4, 14, 168, 86), 0, 0).build();

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register("dysoncubeproject", () -> {
            var type = TitaniumWindows.install();
            if (type != null) DesktopClientApi.registerNativeMatcher(
                    ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "dysoncubeproject"), 95, Set.of(type),
                    lookup -> TitaniumWindows.dyson(lookup.menu()), lookup -> new DysonClient());
        }));
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return CONTROLLER;
    }
}
