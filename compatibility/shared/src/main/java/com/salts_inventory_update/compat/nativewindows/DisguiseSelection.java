package com.salts_inventory_update.compat.nativewindows;

import net.minecraft.world.inventory.ContainerListener;

/** One live selector per inventory. Resizing creates a new selector in the original screen. */
public interface DisguiseSelection {
    void siu$observeDisguise(ContainerListener selector, Runnable changed);
}
