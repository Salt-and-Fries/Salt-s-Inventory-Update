package com.salts_inventory_update.compat.sophisticated.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.compat.sophisticated.MountedBackpack;
import com.salts_inventory_update.compat.sophisticated.SophisticatedBackpacksCompat;
import java.nio.ByteBuffer;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.p3pp3rf1y.sophisticatedbackpacks.client.KeybindHandler;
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

    /** The add-on's ScreenEvent handler only sees the outer desktop. Match the publisher's
     * key or mouse binding against the hosted screen's real storage slot. */
    static boolean openChild(DesktopInputContext<?, ?> context, Slot slot, InputConstants.Key key) {
        if (!KeybindHandler.BACKPACK_OPEN_KEYBIND.isActiveAndMatches(key)
                || !MountedBackpack.canOpenChild((AbstractContainerMenu) context.model(), slot)) return false;
        if (DesktopClientApi.canDispatchOptimisticMutationNow()) {
            context.sendPayload(SophisticatedBackpacksCompat.MOUNTED_ACTION,
                    ByteBuffer.allocate(Integer.BYTES).putInt(slot.index).array());
        }
        return true;
    }
}
