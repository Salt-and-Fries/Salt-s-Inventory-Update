package com.salts_inventory_update.compat.recipebrowser;

import java.util.List;
import net.minecraft.network.chat.Component;

/** Avoid any dependency on a particular menu mod in the browser runtime. */
public interface NativeRecipeMenu {
    /** Network handlers understand virtual slots and must be selected by the menu owner. */
    interface Network extends NativeRecipeMenu {
        boolean siu$acceptsRecipeHandler(String name);
    }

    /** Some handlers paint both the highlights and their own tooltip in a single callback. */
    interface IngredientFeedback {
        List<Component> siu$tooltip();
        default List<Integer> siu$missingSlots() { return List.of(); }
        List<Integer> siu$craftableSlots(List<?> inputs);
    }

    boolean siu$hasRecipeTarget();
    void siu$invokeRecipeTransfer(Runnable action);
}
