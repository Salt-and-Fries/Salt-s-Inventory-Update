package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class FlowWindow implements FlowReceiver {
    @Override public boolean supportsGhostIngredients() { return true; }

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> FlowMenus.install());
        for (String id : List.of(FlowMenus.ITEM, FlowMenus.FLUID))
            NativeWindowPolish.installTemplate(FlowMenus.MOD, id, FlowWindow::new);
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var tab = (FlowMenus.Tab) context.model();
        // With a recipe viewer the publisher extends the upgrade rail
        // by 16 pixels to include its upgrade-recipe button.
        int rail = 82;
        for (var widget : context.nativeView().widgets()) {
            var rect = widget.bounds();
            if (widget.visible() && rect.x() >= -24 && rect.x() + rect.width() <= 0
                    && rect.y() + rect.height() > 4 + rail) {
                rail = 98;
                break;
            }
        }
        // Only the visible part of the animated flyout owns input outside the frame.
        return DesktopNativeLayout.builder()
                .keep("controls", new DesktopWindowBounds(7, 16, 162, 89), 0, 0)
                .exterior("upgrades", new DesktopWindowBounds(-24, 4, 24, rail),
                        -24, DesktopInsets.SALT.top())
                .exterior("redstone", new DesktopWindowBounds(176, 4, tab.siu$width(), tab.siu$height()),
                        DesktopInsets.SALT.horizontal() + 162, DesktopInsets.SALT.top())
                .build();
    }
}
