package com.salts_inventory_update.compat.titanium;

import com.hrznstudio.titanium.container.BasicAddonContainer;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.nativewindows.NativeBatchLayouts;
import java.util.Set;
import net.minecraft.world.inventory.AbstractContainerMenu;

public record SushiClient(DesktopNativeLayout layout) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(TitaniumWindows.SUSHI, () -> {
            var type = TitaniumWindows.install();
            if (type != null) DesktopClientApi.registerNativeMatcher(TitaniumIds.SUSHI, 95, Set.of(type),
                    lookup -> TitaniumWindows.sushi(lookup.menu()), lookup -> {
                        var machine = ((BasicAddonContainer) lookup.menu()).getProvider();
                        return new SushiClient(SushiLayout.compose(SushiDevice.find(machine.getClass().getName())));
                    });
        }));
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return NativeBatchLayouts.center(layout, context.fontWidth(title(context)) + 100);
    }
}
