package com.salts_inventory_update.compat.refined;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.compat.recipebrowser.NativeRecipeMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

/** Only the two JEI-capable grid classes implement this contract. The optional
 * integration binds a target for the lifetime of its individual hosted menu. */
public interface RefinedRecipeTarget extends NativeRecipeMenu.Network {
    void siu$recipeOwner(@Nullable DesktopNativeContext<?, ?> context);
    @Nullable DesktopNativeContext<?, ?> siu$recipeOwner();

    @Override default boolean siu$hasRecipeTarget() {
        var owner = siu$recipeOwner();
        if (owner == null || owner.model() != this || !owner.windowHandle().isOpen()
                || !owner.visible() || !owner.inventoryAvailable() || !owner.carriedStack().isEmpty()) return false;
        var menu = (AbstractContainerMenu) this;
        return owner.sessionId() == menu.containerId
                && DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu;
    }

    @Override default void siu$invokeRecipeTransfer(Runnable action) {
        if (siu$hasRecipeTarget())
            siu$recipeOwner().runNativeAction(parent -> RefinedClient.withRecipeParent(parent, action));
    }

    @Override default boolean siu$acceptsRecipeHandler(String name) {
        return accepts(getClass().getName().equals(
                "com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridContainerMenu"), name);
    }

    static boolean accepts(boolean pattern, String handler) {
        String prefix = "com.refinedmods.refinedstorage.jei.common.";
        if (!handler.startsWith(prefix)) return false;
        return switch (handler.substring(prefix.length())) {
            case "CraftingGridRecipeTransferHandler" -> !pattern;
            case "PatternGridCraftingRecipeTransferHandler", "PatternGridProcessingRecipeTransferHandler",
                 "PatternGridSmithingTableRecipeTransferHandler", "PatternGridStonecutterRecipeTransferHandler" -> pattern;
            default -> false;
        };
    }
}
