package com.salts_inventory_update.compat.sophisticated;

import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;

/** Apply the physical sockets before checking the panel slots provided by their upgrades. */
final class SophisticatedSnapshot {
    private SophisticatedSnapshot() {}

    static void prepare(AbstractContainerMenu menu, List<ItemStack> items) {
        if (!(menu instanceof StorageContainerMenuBase<?> storage)) return;
        int prefix = seedSize(storage.getInventorySlotsSize(), storage.getNumberOfUpgradeSlots(),
                storage.getTotalSlotsNumber(), items.size());
        if (prefix == 0) return;
        // Removing an upgrade must also discard its old panel. The complete snapshot
        // still has to match the resulting logical size before Core applies it.
        var seed = items.subList(0, prefix).stream().map(ItemStack::copy).toList();
        storage.initializeContents(storage.getStateId(), seed, storage.getCarried().copy());
    }

    static int seedSize(int inventory, int sockets, int current, int incoming) {
        if (current == incoming || sockets <= 0 || incoming < inventory + sockets) return 0;
        return inventory + sockets;
    }
}
