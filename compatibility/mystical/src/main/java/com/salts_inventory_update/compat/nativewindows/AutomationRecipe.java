package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

/** Let the publisher map ingredients to its own recipe slots, including the two altar patterns. */
public interface AutomationRecipe extends NativeCraftingMenu {
    @Nullable DesktopNativeContext<?, ?> siu$recipeOwner();
    void siu$recipeOwner(@Nullable DesktopNativeContext<?, ?> context);

    @Override default String siu$craftTransferHandler() {
        return "com.blakebr0.mysticalautomation.compat.jei.transfer."
                + getClass().getSimpleName().replace("Container", "RecipeTransferHandler");
    }

    @Override default boolean siu$hasRecipeTarget() {
        var owner = siu$recipeOwner();
        if (owner == null || owner.model() != this || !owner.windowHandle().isOpen()
                || !owner.visible() || !owner.inventoryAvailable() || !owner.carriedStack().isEmpty()) return false;
        var menu = (AbstractContainerMenu) this;
        return owner.sessionId() == menu.containerId
                && DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu;
    }

    @Override default void siu$invokeRecipeTransfer(Runnable action) {
        if (siu$hasRecipeTarget()) siu$recipeOwner().runNativeAction(screen -> action.run());
    }
}
