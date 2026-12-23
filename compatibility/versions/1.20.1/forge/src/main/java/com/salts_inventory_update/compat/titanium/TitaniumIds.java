package com.salts_inventory_update.compat.titanium;

import net.minecraft.resources.ResourceLocation;

/** Load shared matcher IDs independently of the optional machine classes. */
final class TitaniumIds {
    static final ResourceLocation INDUSTRIAL = ResourceLocation.tryParse("salts_inventory_compat:industrial_foregoing");
    static final ResourceLocation SUSHI = ResourceLocation.tryParse("salts_inventory_compat:sushigocrafting");

    private TitaniumIds() {}
}
