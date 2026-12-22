package com.salts_inventory_update.compat.recipebrowser;

/** Avoid any dependency on a particular menu mod in the browser runtime. */
public interface NativeRecipeMenu {
    boolean siu$hasRecipeTarget();
    void siu$invokeRecipeTransfer(Runnable action);
}
