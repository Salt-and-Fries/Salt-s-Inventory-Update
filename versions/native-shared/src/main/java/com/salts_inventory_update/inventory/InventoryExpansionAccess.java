package com.salts_inventory_update.inventory;

public interface InventoryExpansionAccess {
    PlayerExtraInventory salts_inventory_update$getExtraInventory();

    default int salts_inventory_update$getExtraSlotCount() {
        return salts_inventory_update$getExtraInventory().getContainerSize();
    }

    default void salts_inventory_update$setExtraSlotCount(int slotCount) {
        PlayerExtraInventory inventory = salts_inventory_update$getExtraInventory();
        inventory.resize(slotCount);
        var player = inventory.owner();
        if (player.inventoryMenu != null) {
            InventoryExpansion.appendMissingMenuSlots(player.inventoryMenu, player);
        }
    }
}
