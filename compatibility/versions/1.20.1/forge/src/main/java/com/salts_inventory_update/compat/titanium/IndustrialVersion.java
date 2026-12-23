package com.salts_inventory_update.compat.titanium;

import net.minecraft.resources.ResourceLocation;

final class IndustrialVersion {
    static final boolean ENCHANTMENT_HELP = false;
    static final ResourceLocation ID = ResourceLocation.tryParse("salts_inventory_compat:industrial_foregoing");

    private IndustrialVersion() {}

    static boolean donation() { return false; }
}
