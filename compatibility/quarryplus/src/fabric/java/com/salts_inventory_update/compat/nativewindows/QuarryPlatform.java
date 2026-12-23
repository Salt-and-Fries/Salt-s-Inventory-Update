package com.salts_inventory_update.compat.nativewindows;

import com.yogpc.qp.fabric.machine.quarry.QuarryConfigSyncMessage;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class QuarryPlatform {
    static final String BASE = "quarry";
    static void bind(MenuType<AbstractContainerMenu> type) {
        QuarryMenus.action(type, QuarryConfigSyncMessage.TYPE, QuarryConfigSyncMessage.STREAM_CODEC);
    }
}
