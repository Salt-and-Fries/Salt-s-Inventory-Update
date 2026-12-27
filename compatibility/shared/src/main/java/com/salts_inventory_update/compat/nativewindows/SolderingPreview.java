package com.salts_inventory_update.compat.nativewindows;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.item.ItemStack;

/** Only installed after a recipe selection on a detached More Red server menu. */
public final class SolderingPreview implements ContainerListener {
    public interface Result {
        void salts_inventory_update$watchRecipe(AbstractContainerMenu menu, ServerPlayer owner);
    }

    private final AbstractContainerMenu menu;
    private final ServerPlayer owner;
    private final Field current;
    private final Method available;
    private final Method assemble;

    public SolderingPreview(AbstractContainerMenu menu, ServerPlayer owner) {
        this.menu = menu;
        this.owner = owner;
        try {
            // The recipe package differs between 1.21.1 and the two later builds.
            current = menu.getClass().getField("currentRecipe");
            var recipe = current.getType();
            available = recipe.getMethod("doesPlayerHaveIngredients", Inventory.class, recipe);
            assemble = menu.getClass().getMethod("attemptRecipeAssembly", recipe);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot bind More Red soldering recipe", error);
        }
    }

    /** A second desktop action can arrive before the inventory change is broadcast. */
    public boolean mayTake(Player player) {
        if (player != owner) return false;
        try {
            Object recipe = current.get(menu);
            return recipe != null && (boolean) available.invoke(null, owner.getInventory(), recipe);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot check More Red soldering payment", error);
        }
    }

    @Override public void slotChanged(AbstractContainerMenu source, int slot, ItemStack stack) {
        if (source != menu || slot == 0) return;
        try {
            Object recipe = current.get(menu);
            if (recipe != null && menu.getSlot(0).hasItem() != (boolean) available.invoke(null, owner.getInventory(), recipe))
                assemble.invoke(menu, recipe);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot refresh More Red soldering preview", error);
        }
    }

    @Override public void dataChanged(AbstractContainerMenu source, int index, int value) {}
}
