package com.salts_inventory_update.server;

import com.salts_inventory_update.network.DesktopPackets;
import com.salts_inventory_update.network.DesktopPackets.DesktopDetachSourcePayload;
import com.salts_inventory_update.protocol.DesktopConnectionState;
import com.salts_inventory_update.protocol.DesktopProtocol;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SourceDetachTest {
    @Test void roundTripRequiresASessionAndGrant() {
        var packet = new DesktopDetachSourcePayload(31, -42L);
        var buffer = DesktopPackets.toBuffer(packet);
        try {
            assertEquals(packet, new DesktopDetachSourcePayload(buffer));
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
        assertThrows(IllegalArgumentException.class, () -> new DesktopDetachSourcePayload(0, 1L));
        assertThrows(IllegalArgumentException.class, () -> new DesktopDetachSourcePayload(1, 0L));
    }

    @Test void olderPeersDoNotNegotiateTheSingleSourceOperation() {
        long supported = DesktopPackets.SUPPORTED_CAPABILITIES;
        long required = DesktopProtocol.CAP_LINK_GRAPH | DesktopProtocol.CAP_CUSTOM_WINDOWS | DesktopPackets.CAP_DETACH_SOURCE;
        for (long peer : new long[]{supported, supported & ~DesktopPackets.CAP_DETACH_SOURCE}) {
            var connection = new DesktopConnectionState();
            connection.begin(42L, 0L);
            assertTrue(connection.acknowledge(DesktopProtocol.VERSION, 42L, 3L, peer, true, supported));
            assertTrue(connection.authorizes(3L, DesktopProtocol.CAP_LINK_GRAPH, true));
            assertEquals(peer == supported, connection.authorizes(3L, required, true));
        }
    }
}
