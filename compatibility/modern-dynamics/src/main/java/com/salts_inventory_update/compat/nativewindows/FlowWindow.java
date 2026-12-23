package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class FlowWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> FlowMenus.install());
        for (String id : List.of(FlowMenus.ITEM, FlowMenus.FLUID))
            NativeWindowPolish.installTemplate(FlowMenus.MOD, id, FlowWindow::new);
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var tab = (FlowMenus.Tab) context.model();
        // Only the visible part of the animated flyout owns input outside the frame.
        return DesktopNativeLayout.builder()
                .keep("controls", new DesktopWindowBounds(7, 16, 162, 89), 0, 0)
                .exterior("upgrades", new DesktopWindowBounds(-24, 4, 24, 82),
                        -24, DesktopInsets.SALT.top())
                .exterior("redstone", new DesktopWindowBounds(176, 4, tab.siu$width(), tab.siu$height()),
                        DesktopInsets.SALT.horizontal() + 162, DesktopInsets.SALT.top())
                .build();
    }
}
