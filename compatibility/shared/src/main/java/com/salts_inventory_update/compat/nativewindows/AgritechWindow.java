package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import net.minecraft.world.inventory.AbstractContainerMenu;

record AgritechWindow(AgritechMenus machine) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install() {
        AgritechMenus.bind();
        for (var machine : AgritechMenus.values())
            NativeWindowPolish.installTemplate(AgritechMenus.MOD, machine.id, () -> new AgritechWindow(machine));
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return NativeBatchLayouts.center(layout(), context.fontWidth(title(context)) + 100);
    }

    DesktopNativeLayout layout() {
        // Include the narrow progress and charge strips, even when empty.
        // The two automation menus share a 9 x 7 grid with a side socket.
        var face = switch (machine) {
            case BASIC -> new DesktopWindowBounds(7, 17, 162, 55);
            // Their JEI hit tests include the last row past the painted progress bars.
            case ADVANCED -> new DesktopWindowBounds(7, 18, 162, 56);
            case COMPOSTER -> new DesktopWindowBounds(7, 18, 162, 55);
            case BURNER -> new DesktopWindowBounds(76, 14, 93, 54);
            case CAPACITOR -> new DesktopWindowBounds(7, 18, 162, 36);
            case SILO, SPREADER -> new DesktopWindowBounds(7, 18, 186, 126);
        };
        return DesktopNativeLayout.builder().keep("machine", face, 0, 0).build();
    }
}
