package com.salts_inventory_update.compat.curios;

final class OccultismEquipment {
    private OccultismEquipment() {}

    static void register() {
        CuriosEquipment.register("occultism", "satchel", "ritual_satchel_t1", "ritual_satchel_t2", "storage_remote");
    }
}
