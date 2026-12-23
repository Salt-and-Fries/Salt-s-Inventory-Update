package com.salts_inventory_update.compat.titanium;

import net.minecraft.resources.Identifier;

/** Load shared matcher IDs independently of the optional machine classes. */
final class TitaniumIds {
    static final Identifier INDUSTRIAL = Identifier.tryParse("salts_inventory_compat:industrial_foregoing");
    static final Identifier SUSHI = Identifier.tryParse("salts_inventory_compat:sushigocrafting");

    private TitaniumIds() {}
}
