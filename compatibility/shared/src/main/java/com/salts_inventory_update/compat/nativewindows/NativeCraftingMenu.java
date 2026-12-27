package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.compat.recipebrowser.NativeRecipeMenu;

/** A hosted menu opts in to exactly one JEI handler and retains its own slot semantics. */
public interface NativeCraftingMenu extends NativeRecipeMenu {
    String siu$craftTransferHandler();
}
