package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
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
                    var buffer = StationPackets.buffer(data, player.registryAccess());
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

    public static AbstractContainerMenu lookup(int id) {
        var type = NativeMenuSupport.type(StationSupport.ID);
        var menu = type == null ? null : DesktopClientApi.findHostedMenu(id, type);
        return menu != null && menu.getClass().getName().equals(StationSupport.MENU) ? menu : null;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return StationLayout.layout(context.nativeView(), context.windowWidth());
    }
}
