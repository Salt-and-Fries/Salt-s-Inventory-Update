package com.salts_inventory_update.compat.titanium;

import com.buuz135.industrial.block.transportstorage.tile.TransporterTile;
import com.buuz135.industrial.gui.transporter.ContainerTransporter;
import com.buuz135.industrial.config.ClientConfig;

final class IndustrialVersion {
    static final boolean TRANSPORT_HELP = false;
    static final boolean ENCHANTMENT_HELP = true;

    private IndustrialVersion() {}

    static TransporterTile tile(ContainerTransporter menu) {
        return menu.getTransporterTile();
    }

    static boolean donation() { return ClientConfig.DONATION_LINK_ENABLED; }
}
