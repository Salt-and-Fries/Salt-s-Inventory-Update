package com.salts_inventory_update.compat.drawers;

import net.minecraft.resources.Identifier;

final class DrawerVersion {
    static final Identifier DRAWERS = Identifier.tryParse("salts_inventory_compat:functional_storage");
    static final boolean CONTROLLER_PRIORITY = true;
    static final boolean ENDER_PREVIEW = false;
    static final boolean DRAWER_PRIORITY = true;
    static final Identifier ARMORY = Identifier.tryParse("salts_inventory_compat:armory_cabinet");
    static final Identifier FILTER = Identifier.tryParse("salts_inventory_compat:armory_filter");
    static final Identifier SCROLL = Identifier.tryParse("salts_inventory_compat:armory_scroll");

    private DrawerVersion() {}

    static void installArmory() { ArmoryActions.install(); }
    static void installArmoryClient() { ArmoryClient.install(); }
}
