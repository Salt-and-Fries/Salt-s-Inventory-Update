package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class StationWindows implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private StationWindows() {}

    static void initialize() {
        NativeWindowPolish.installTemplate(StationSupport.MOD, StationSupport.ID, StationWindows::new);
        DesktopClientApi.onClientStarted(client -> {
            StationSupport.register();
            var type = NativeMenuSupport.type(StationSupport.ID);
            if (type == null) return;
            try {
                var constructor = Class.forName(StationSupport.MENU).asSubclass(AbstractContainerMenu.class)
                    .getConstructor(int.class, Inventory.class, StationPackets.BUFFER);
                DesktopMenuFactories.register(type, (minecraft, player, id, data) -> {
                    var buffer = StationPackets.buffer(data, player);
                    try {
                        var menu = constructor.newInstance(id, player.getInventory(), buffer);
                        if (buffer.isReadable()) throw new IllegalArgumentException("Trailing station opening data");
                        return menu;
                    } catch (ReflectiveOperationException failure) {
                        throw new IllegalStateException("Cannot open crafting station", failure);
                    } finally { buffer.release(); }
                });
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unsupported crafting station constructor", failure);
            }
        });
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (context instanceof DesktopInputContext<?, ?> input)
            ((StationTarget) context.model()).siu$stationInput(input);
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        ((StationTarget) context.model()).siu$stationInput(null);
    }

    public static AbstractContainerMenu lookup(int id) {
        var type = NativeMenuSupport.type(StationSupport.ID);
        var menu = type == null ? null : DesktopClientApi.findHostedMenu(id, type);
        return menu != null && menu.getClass().getName().equals(StationSupport.MENU) ? menu : null;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return StationLayout.layout(context.nativeView(), context.windowWidth());
    }
}
