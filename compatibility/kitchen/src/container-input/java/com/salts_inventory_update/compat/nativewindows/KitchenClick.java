package com.salts_inventory_update.compat.nativewindows;

import net.blay09.mods.cookingforblockheads.menu.KitchenMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;

public final class KitchenClick {
    static final boolean TABLE_POSITION = false;

    private KitchenClick() {}

    public static void listing(KitchenMenu menu, Player player, int index, int button, boolean middle, boolean shift) {
        menu.clicked(index, button, middle ? ContainerInput.CLONE : shift ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP, player);
    }
}
