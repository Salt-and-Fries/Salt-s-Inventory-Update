package com.salts_inventory_update.compat.ironslib;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import io.redspace.ironslib.transmog.block.transmog_table.TransmogTableMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class IronWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    public static void initializeClient() {
        install(() -> IronMenus.register(null));
    }

    static void install(Runnable register) {
        NativeWindowPolish.installTemplate(IronMenus.MOD, IronMenus.TABLE, IronWindow::new);
        DesktopClientApi.onClientStarted(client -> register.run());
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        // The publisher passes a missing inscription_table key which its own screen hides.
        return Component.translatable("block.irons_lib.transmog_table");
    }

    @Override public boolean retainPlayerSlot(DesktopNativeContext<AbstractContainerMenu, Void> context, int id) {
        return id >= 36 && id < 40;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        // The style rail starts 18 pixels higher than the fitting panel. Keep all
        // three rows, its scrollbar and the decorative rule below the armor slots.
        var layout = DesktopNativeLayout.builder().scrollable(false)
                .keep("fitting", new DesktopWindowBounds(5, 23, 108, 91), 0, 9)
                .keep("styles", new DesktopWindowBounds(117, 5, 82, 109), 112, 0);
        var action = ((TransmogTableMenu) context.model()).getSelectedTransmogAction();
        if (action != null && action.holder() != null && action.holder().dyeConfig().dyeable()) {
            layout.exterior("dye", new DesktopWindowBounds(-130, 18, 130, 96), -130, DesktopInsets.SALT.top() + 6);
        }
        return layout.build();
    }
}
