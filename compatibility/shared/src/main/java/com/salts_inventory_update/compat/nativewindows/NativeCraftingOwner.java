package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

/** A native recipe handler must execute in the exact session it previewed. */
public interface NativeCraftingOwner extends NativeCraftingMenu {
    @Nullable DesktopNativeContext<?, ?> siu$recipeOwner();
    void siu$recipeOwner(@Nullable DesktopNativeContext<?, ?> owner);

    default boolean siu$hasCraftingGrid() { return true; }

    @Override default boolean siu$hasRecipeTarget() {
        var owner = siu$recipeOwner();
        if (owner == null || owner.model() != this || !owner.windowHandle().isOpen()
                || !owner.visible() || !owner.inventoryAvailable() || !owner.carriedStack().isEmpty()) return false;
        var menu = (AbstractContainerMenu) this;
        return owner.sessionId() == menu.containerId
                && DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu
                && siu$hasCraftingGrid();
    }

    @Override default void siu$invokeRecipeTransfer(Runnable action) {
        if (siu$hasRecipeTarget()) siu$recipeOwner().runNativeAction(screen -> action.run());
    }
}
