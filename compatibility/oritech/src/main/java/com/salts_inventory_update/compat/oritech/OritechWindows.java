package com.salts_inventory_update.compat.oritech;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import rearth.oritech.client.ui.OritechScreenHandler;

public final class OritechWindows extends CompactNativeTemplate<Void> {
    private OritechWindows() {
        super(view -> OritechLayout.machine(view, 0));
    }

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> OritechMenus.bind());
        for (var key : OritechMenus.MACHINES)
            NativeWindowPolish.installTemplate(OritechMenus.MOD, OritechMenus.menuId(key),
                    OritechWindows::new);
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return ((OritechScreenHandler) context.model()).machineBlock.getBlock().getName();
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return OritechLayout.machine(context.nativeView(), context.fontWidth(title(context)));
    }

    @Override public boolean retainPlayerSlot(DesktopNativeContext<AbstractContainerMenu, Void> context, int id) {
        var armor = ((OritechScreenHandler) context.model()).armorSlots;
        return armor != null && armor.contains(id);
    }
}
