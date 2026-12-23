package com.salts_inventory_update.compat.drawers;

import net.minecraft.resources.ResourceLocation;

final class DrawerVersion {
    static final ResourceLocation DRAWERS = ResourceLocation.tryParse("salts_inventory_compat:functional_storage");
    static final boolean CONTROLLER_PRIORITY = false;
    static final boolean ENDER_PREVIEW = true;
    static final boolean DRAWER_PRIORITY = false;

    private DrawerVersion() {}

    // 1.2.10 has an inventory handler but no armory screen.
    static void installArmory() {}
    static void installArmoryClient() {}
}
