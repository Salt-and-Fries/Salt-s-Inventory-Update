package com.salts_inventory_update.compat.curios;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import java.util.Map;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

/** Reserve the exact equipped item. Matching copies in other groups are independent. */
final class CuriosEquipment {
    private CuriosEquipment() {}

    static DesktopExternalItemSources.Lease acquire(Player player, ItemStack source) {
        if (source.isEmpty()) throw new IllegalStateException("Missing equipped source");
        var groups = CuriosApi.getCuriosInventory(player).map(inv -> inv.getCurios()).orElse(Map.of());
        for (var group : groups.values()) {
            var handler = group.getStacks();
            for (int i = 0; i < handler.getSlots(); i++) {
                if (handler.getStackInSlot(i) != source) continue;
                int index = i;
                String key = group.getIdentifier();
                return CurioItemSources.acquire(player, key, index, () -> {
                    var active = CuriosDesktopMenu.group(player, key);
                    return active != null && active.getStacks() == handler && index < handler.getSlots()
                        && handler.getStackInSlot(index) == source && !source.isEmpty();
                });
            }
        }
        throw new IllegalStateException("Source item is no longer equipped");
    }
}
