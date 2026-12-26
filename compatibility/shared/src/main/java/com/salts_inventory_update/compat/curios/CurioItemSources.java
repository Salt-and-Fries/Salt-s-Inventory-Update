package com.salts_inventory_update.compat.curios;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.compat.EquipmentSlotLeases;
import java.util.function.BooleanSupplier;
import net.minecraft.world.entity.player.Player;

/** Curios indexes equipment by group and position in the player's capability. */
public final class CurioItemSources {
    private record Key(String group, int index) {}
    private static final EquipmentSlotLeases<Key> ACTIVE = new EquipmentSlotLeases<>();

    private CurioItemSources() {}

    public static boolean locked(Player player, String group, int index) {
        return ACTIVE.locked(player.getInventory(), new Key(group, index));
    }

    public static DesktopExternalItemSources.Lease acquire(
            Player player, String group, int index, BooleanSupplier valid) {
        return ACTIVE.acquire(player.getInventory(), new Key(group, index), valid);
    }
}
