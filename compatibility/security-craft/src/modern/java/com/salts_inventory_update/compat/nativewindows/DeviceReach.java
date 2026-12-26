package com.salts_inventory_update.compat.nativewindows;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

final class DeviceReach {
    private DeviceReach() {}

    static boolean inRange(Player player, Entity entity) {
        return player.isWithinEntityInteractionRange(entity, 4.0);
    }
}
