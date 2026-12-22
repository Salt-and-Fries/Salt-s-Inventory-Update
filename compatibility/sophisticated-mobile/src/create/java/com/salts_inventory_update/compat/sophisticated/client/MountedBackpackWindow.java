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
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;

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

    /** The native conflict context requires an AbstractContainerScreen. On the desktop,
     * the focused mounted window supplies that context. Retain the player's key and modifier. */
    static boolean navigate(DesktopInputContext<?, ?> context, Slot slot, InputConstants.Key key) {
        var binding = KeybindHandler.BACKPACK_OPEN_KEYBIND;
        if (key == InputConstants.UNKNOWN || !key.equals(binding.getKey())
                || !binding.getKeyModifier().isActive(binding.getKeyConflictContext())) return false;
        var menu = (StorageContainerMenuBase<?>) context.model();
        boolean enter = menu.isFirstLevelStorage();
        if (enter && !MountedBackpack.canOpenChild(menu, slot)) return false;
        if (DesktopClientApi.canDispatchOptimisticMutationNow()) {
            byte[] data = enter ? ByteBuffer.allocate(Integer.BYTES).putInt(slot.index).array() : new byte[0];
            context.sendPayload(SophisticatedBackpacksCompat.MOUNTED_ACTION, data);
        }
        return true;
    }
}
