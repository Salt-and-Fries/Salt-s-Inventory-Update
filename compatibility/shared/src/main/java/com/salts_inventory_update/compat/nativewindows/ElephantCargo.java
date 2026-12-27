package com.salts_inventory_update.compat.nativewindows;

import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;

/** The elephant itself provides the source identity for mounted and ground openings. */
public interface ElephantCargo extends MenuProvider {
    SimpleContainer siu$cargo();

    @Override
    default AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        var animal = (TamableAnimal) this;
        var storage = siu$cargo();
        if (storage == null || !accessible(animal, player)) return null;
        return new ChestMenu(MenuType.GENERIC_9x3, id, inventory, storage, 3) {
            @Override
            public boolean stillValid(Player viewer) {
                return storage == siu$cargo() && accessible(animal, viewer) && super.stillValid(viewer);
            }
        };
    }

    private static boolean accessible(TamableAnimal animal, Player viewer) {
        // Living Things lets other players use an equipped adult as well as its tamer.
        return animal.isAlive() && animal.isTame() && !animal.isBaby() && animal.level() == viewer.level()
                && (animal.hasPassenger(viewer) || animal.distanceToSqr(viewer) < 64);
    }
}
