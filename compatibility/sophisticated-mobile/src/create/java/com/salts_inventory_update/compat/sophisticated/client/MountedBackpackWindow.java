package com.salts_inventory_update.compat.sophisticated.client;

import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.compat.sophisticated.MountedBackpack;
import com.salts_inventory_update.compat.sophisticated.SophisticatedBackpacksCompat;
import java.nio.ByteBuffer;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SettingsContainerMenu;

public final class MountedBackpackWindow {
    private MountedBackpackWindow() {}

    public static AbstractContainerScreen<?> create(MountedBackpack route, AbstractContainerMenu menu,
            Inventory inventory, Component title) {
        try {
            Class<?> argument = route == MountedBackpack.SETTINGS ? SettingsContainerMenu.class : menu.getClass();
            return (AbstractContainerScreen<?>) Class.forName(route.screenClass())
                    .getMethod("constructScreen", argument, Inventory.class, Component.class).invoke(null, menu, inventory, title);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot construct " + route.screenClass(), failure);
        }
    }

    public static void navigate(DesktopInputContext<?, ?> context, int index) {
        byte[] data = index < 0 ? new byte[0] : ByteBuffer.allocate(Integer.BYTES).putInt(index).array();
        context.sendPayload(SophisticatedBackpacksCompat.MOUNTED_ACTION, data);
    }
}
