package com.salts_inventory_update.compat.titanium;

import com.hrznstudio.titanium.container.BasicAddonContainer;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.Set;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class IndustrialClient {
    private IndustrialClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register("industrialforegoing", () -> {
            var type = TitaniumWindows.install();
            if (type != null) DesktopClientApi.registerNativeMatcher(IndustrialVersion.ID, 95, Set.of(type),
                    lookup -> TitaniumWindows.machine(lookup.menu()), lookup -> new Machine());
        }));
    }

    private static final class Machine implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        private DesktopNativeLayout main;
        private DesktopNativeLayout sides;

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            if (main == null) {
                var view = context.nativeView();
                boolean augments = IndustrialLayout.augments(view);
                boolean containers = IndustrialLayout.containers(view);
                boolean donation = IndustrialVersion.donation();
                main = IndustrialLayout.machine(augments, containers, donation, false);
                sides = IndustrialLayout.machine(augments, containers, donation, true);
            }
            return ((BasicAddonContainer) context.model()).isDisabled() ? sides : main;
        }
    }
}
