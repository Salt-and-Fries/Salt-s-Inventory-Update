package com.salts_inventory_update.compat.nativewindows;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;

public final class KitchenClick {
    static final boolean TABLE_POSITION = true;

    private KitchenClick() {}

    public static void listing(AbstractContainerMenu menu, Player player, int index, int button, boolean middle, boolean shift) {
        menu.clicked(index, button, middle ? ClickType.CLONE : shift ? ClickType.QUICK_MOVE : ClickType.PICKUP, player);
    }
}
