package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.compat.recipebrowser.NativeRecipeMenu;

/** A hosted 3x3 grid opts in to its own JEI handler, never to a generic slot mapping. */
public interface NativeCraftingMenu extends NativeRecipeMenu {
    String siu$craftTransferHandler();
}
