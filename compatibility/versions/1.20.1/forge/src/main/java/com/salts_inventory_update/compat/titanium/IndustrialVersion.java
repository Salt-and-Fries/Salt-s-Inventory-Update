package com.salts_inventory_update.compat.titanium;

import com.buuz135.industrial.block.transportstorage.tile.TransporterTile;
import com.buuz135.industrial.gui.transporter.ContainerTransporter;
import net.minecraft.resources.ResourceLocation;

final class IndustrialVersion {
    static final boolean TRANSPORT_HELP = true;
    static final boolean ENCHANTMENT_HELP = false;
    static final ResourceLocation ID = ResourceLocation.tryParse("salts_inventory_compat:industrial_foregoing");

    private IndustrialVersion() {}

    static TransporterTile tile(ContainerTransporter menu) {
        return menu.getConveyor();
    }

    static boolean donation() { return false; }
}
