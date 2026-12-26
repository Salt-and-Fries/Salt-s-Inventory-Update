package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

record EquipmentWindow(EquipmentMenus device) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install() {
        for (var device : EquipmentMenus.values()) {
            if (!DesktopEnvironment.isModLoaded(device.mod)) continue;
            device.bind();
            NativeWindowPolish.installTemplate(device.mod, device.menu, () -> new EquipmentWindow(device));
        }
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        // ChargingStationScreen draws the block translation instead of the provider's tile name.
        return device == EquipmentMenus.CHARGER ? Component.translatable("block.charginggadgets.charging_station")
                : context.originalTitle();
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return NativeBatchLayouts.center(layout(), context.fontWidth(title(context)) + 100);
    }

    DesktopNativeLayout layout() {
        return switch (device) {
            // Keep the accessory sockets beside the four rows of storage. The last
            // two sockets extend below the start of the player's inventory label.
            case TACKLE -> DesktopNativeLayout.builder()
                    .keep("tackle", new DesktopWindowBounds(7, 7, 72, 72), 0, 2)
                    .keep("rod", new DesktopWindowBounds(105, 20, 41, 64), 98, 6)
                    .canvas(145, 76).build();
            // The live power column extends well above and below both slots.
            case CHARGER -> DesktopNativeLayout.builder()
                    .keep("charge", new DesktopWindowBounds(7, 7, 162, 72), 0, 0)
                    .hide(new DesktopWindowBounds(52, 7, 117, 14)).build();
        };
    }
}
