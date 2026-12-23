package com.salts_inventory_update.compat.titanium;

import com.buuz135.industrial.config.ClientConfig;
import net.minecraft.resources.ResourceLocation;

final class IndustrialVersion {
    static final boolean ENCHANTMENT_HELP = true;
    static final ResourceLocation ID = ResourceLocation.tryParse("salts_inventory_compat:industrial_foregoing");

    private IndustrialVersion() {}

    static boolean donation() { return ClientConfig.DONATION_LINK_ENABLED; }
}
