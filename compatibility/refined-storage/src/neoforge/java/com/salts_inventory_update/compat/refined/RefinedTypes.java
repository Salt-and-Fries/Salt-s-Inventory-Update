package com.salts_inventory_update.compat.refined;

import com.ultramega.refinedtypes.packet.s2c.NetworkEnergizerEnergyInfoPacket;

/** Only the NeoForge addon registers this meter packet. */
public final class RefinedTypes {
    private RefinedTypes() {}

    public static void updates() {
        RefinedUpdates.register(NetworkEnergizerEnergyInfoPacket.PACKET_TYPE, NetworkEnergizerEnergyInfoPacket.class,
                NetworkEnergizerEnergyInfoPacket.STREAM_CODEC, NetworkEnergizerEnergyInfoPacket::handle);
    }
}
