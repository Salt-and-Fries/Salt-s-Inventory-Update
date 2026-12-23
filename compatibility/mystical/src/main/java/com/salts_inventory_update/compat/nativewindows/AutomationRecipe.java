package com.salts_inventory_update.compat.nativewindows;

/** Let the publisher map ingredients to its own recipe slots, including the two altar patterns. */
public interface AutomationRecipe extends NativeCraftingOwner {
    @Override default String siu$craftTransferHandler() {
        return "com.blakebr0.mysticalautomation.compat.jei.transfer."
                + getClass().getSimpleName().replace("Container", "RecipeTransferHandler");
    }
}
