package com.salts_inventory_update.compat.nativewindows;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

final class DeviceReach {
    private DeviceReach() {}

    // Forge 1.20.1 uses an eight-block radius. Measure from the live boat.
    static boolean inRange(Player player, Entity entity) {
        return player.distanceToSqr(entity) <= 64.0;
    }
}
