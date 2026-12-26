package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Keep the native fire, progress arrows and enlarged output wells together. */
record WitcheryWindow(WitcheryMachines machine) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install() {
        WitcheryMachines.bind();
        for (var trader : WitcheryTraders.values())
            NativeWindowPolish.installTemplate(WitcheryMachines.MOD, trader.id, () -> new WitcheryTradeWindow(trader));
        for (var machine : WitcheryMachines.values())
            NativeWindowPolish.installTemplate(WitcheryMachines.MOD, machine.id, () -> new WitcheryWindow(machine));
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        // The lowest jar well ends at y=72, exactly where the Inventory label begins.
        var face = switch (machine) {
            case OVEN -> new DesktopWindowBounds(34, 14, 108, 58);
            case DISTILLERY -> new DesktopWindowBounds(25, 15, 125, 56);
            case WHEEL, FABRIC_WHEEL -> new DesktopWindowBounds(42, 14, 92, 55);
        };
        var layout = DesktopNativeLayout.builder().keep("witchery-machine", face, 0, 0).build();
        return NativeBatchLayouts.center(layout, context.fontWidth(title(context)) + 64);
    }
}
