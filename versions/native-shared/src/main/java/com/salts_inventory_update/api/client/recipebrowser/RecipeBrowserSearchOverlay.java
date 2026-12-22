package com.salts_inventory_update.api.client.recipebrowser;

import net.minecraft.world.item.ItemStack;

/**
 * Optional inventory search feedback for one desktop. Core owns search text, focus, slot input,
 * clipping and drawing. Implementations return ARGB colors, with zero meaning no overlay.
 * Providers must not retain the supplied mutable stacks or change their contents.
 */
public interface RecipeBrowserSearchOverlay {
    /** A primary press in the visible search field. Ordinary caret and text behavior still apply. */
    void searchClicked();

    /** Refresh once per client tick with the provider's current search text. */
    void tick(String query);

    int frameColor();

    /** Called on the render thread for visible item slots, including empty ones. */
    int slotColor(ItemStack stack);

    /** Release temporary click state and cached matches when the browser hides or changes. */
    void closed();
}
