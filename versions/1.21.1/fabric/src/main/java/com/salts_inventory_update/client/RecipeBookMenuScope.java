package com.salts_inventory_update.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.RecipeBookMenu;

/** The vanilla book initializer assigns player.containerMenu even for a detached book. */
final class RecipeBookMenuScope {
    private RecipeBookMenuScope() { }

    static void initialize(Minecraft minecraft, RecipeBookComponent book, int width, int height, RecipeBookMenu<?, ?> menu) {
        var player = minecraft.player;
        AbstractContainerMenu previous = player == null ? null : player.containerMenu;
        try {
            book.init(width, height, minecraft, false, menu);
        } finally {
            // Preserve the actual owner, including another legitimate native/legacy menu.
            if (player != null) player.containerMenu = previous;
        }
    }
}
