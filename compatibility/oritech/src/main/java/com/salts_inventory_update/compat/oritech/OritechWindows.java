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
    private final boolean filter;

    private OritechWindows(boolean filter) {
        super(view -> OritechLayout.machine(view, 0));
        this.filter = filter;
    }

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> OritechMenus.bind());
        NativeWindowPolish.installTemplate(OritechMenus.MOD, OritechMenus.menuId(OritechMenus.FILTER),
                () -> new OritechWindows(true));
        for (var key : OritechMenus.MACHINES)
            NativeWindowPolish.installTemplate(OritechMenus.MOD, OritechMenus.menuId(key),
                    () -> new OritechWindows(false));
    }

    @Override public boolean supportsGhostIngredients() { return filter; }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (context.model() instanceof OritechMenus.FilterSource source)
            return source.siuOritechFilter().getBlockState().getBlock().getName();
        return ((OritechScreenHandler) context.model()).machineBlock.getBlock().getName();
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return OritechLayout.machine(context.nativeView(), context.fontWidth(title(context)));
    }

    @Override public boolean retainPlayerSlot(DesktopNativeContext<AbstractContainerMenu, Void> context, int id) {
        if (!(context.model() instanceof OritechScreenHandler machine)) return false;
        var armor = machine.armorSlots;
        return armor != null && armor.contains(id);
    }
}
