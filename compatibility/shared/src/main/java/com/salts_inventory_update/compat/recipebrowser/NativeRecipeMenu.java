package com.salts_inventory_update.compat.recipebrowser;

/** Avoid any dependency on a particular menu mod in the browser runtime. */
public interface NativeRecipeMenu {
    /** Network handlers understand virtual slots and must be selected by the menu owner. */
    interface Network extends NativeRecipeMenu {
        boolean siu$acceptsRecipeHandler(String name);
    }

    /** Some handlers paint both the highlights and their own tooltip in a single callback. */
    interface IngredientFeedback {
        java.util.List<net.minecraft.network.chat.Component> siu$tooltip();
        java.util.Set<Integer> siu$missingSlots();
        java.util.Set<Integer> siu$craftableSlots();
    }

    boolean siu$hasRecipeTarget();
    void siu$invokeRecipeTransfer(Runnable action);
}
