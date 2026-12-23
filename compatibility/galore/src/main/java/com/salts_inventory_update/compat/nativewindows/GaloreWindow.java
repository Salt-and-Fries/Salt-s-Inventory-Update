package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Preserve all four publisher panels, including both gauges, live
 * generation rate and the optional charging slot at the lower right. */
final class GaloreWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install(Consumer<Set<MenuType<?>>> register) {
        if (!DesktopEnvironment.isModLoaded(GaloreMenus.MOD)) return;
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(GaloreMenus.MOD, () -> {
            var types = GaloreMenus.bind();
            if (!types.isEmpty()) register.accept(types);
        }));
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var gauges = new DesktopWindowBounds(6, 15, 164, 57);
        return NativeBatchLayouts.center(DesktopNativeLayout.builder().keep("machine", gauges, 0, 0).build(),
                context.fontWidth(context.originalTitle()) + 100);
    }
}
