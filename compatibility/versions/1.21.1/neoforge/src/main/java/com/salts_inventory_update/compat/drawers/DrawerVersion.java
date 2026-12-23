package com.salts_inventory_update.compat.drawers;

import net.minecraft.resources.ResourceLocation;

final class DrawerVersion {
    static final ResourceLocation DRAWERS = ResourceLocation.tryParse("salts_inventory_compat:functional_storage");
    static final boolean CONTROLLER_PRIORITY = false;
    static final boolean ENDER_PREVIEW = true;
    static final boolean DRAWER_PRIORITY = true;
    static final ResourceLocation ARMORY = ResourceLocation.tryParse("salts_inventory_compat:armory_cabinet");
    static final ResourceLocation FILTER = ResourceLocation.tryParse("salts_inventory_compat:armory_filter");
    static final ResourceLocation SCROLL = ResourceLocation.tryParse("salts_inventory_compat:armory_scroll");

    private DrawerVersion() {}

    static void installArmory() { ArmoryActions.install(); }
    static void installArmoryClient() { ArmoryClient.install(); }
}
