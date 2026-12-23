package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.world.item.ItemStack;

/** The equipment hotkey opens outside vanilla item use. Retain the constructor's physical owner. */
public interface ArsBagSource extends DesktopNativeItemSource {
    void siu$bindBag(ItemStack item);
}
