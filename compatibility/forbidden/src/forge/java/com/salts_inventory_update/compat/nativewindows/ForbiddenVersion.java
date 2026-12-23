package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.compat.SaltsInventoryCompatibilityForge;

final class ForbiddenVersion {
    static final boolean WAND_DESK = false;
    private ForbiddenVersion() {}

    static void register() {
        var slots = SaltsInventoryCompatibilityForge.ITEM_SLOTS;
        ForbiddenMachines.bind(ForbiddenMachines.FORGE, false, slots);
        // Forge exposes residue amounts as ordinary ContainerData properties.
        ForbiddenMachines.bind(ForbiddenMachines.CLIBANO, false, slots);
    }
}
