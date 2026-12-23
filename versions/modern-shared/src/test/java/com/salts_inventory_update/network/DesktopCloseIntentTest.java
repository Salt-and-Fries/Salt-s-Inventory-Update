package com.salts_inventory_update.network;

import com.salts_inventory_update.network.DesktopPackets.DesktopCloseSessionPayload;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DesktopCloseIntentTest {
    @Test void individualAndWorkspaceClosePreserveTheAuthenticatedSession() {
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        try {
            for (boolean individual : new boolean[]{false, true}) {
                var message = new DesktopCloseSessionPayload(499L, 1217, 94302L, individual);
                DesktopCloseSessionPayload.CODEC.encode(buffer, message);
                assertEquals(message, DesktopCloseSessionPayload.CODEC.decode(buffer));
                assertFalse(buffer.isReadable());
                buffer.clear();
                DesktopCloseSessionPayload.CODEC.encode(buffer, message);
                buffer.writerIndex(buffer.writerIndex() - 1);
                assertThrows(IndexOutOfBoundsException.class, () -> DesktopCloseSessionPayload.CODEC.decode(buffer));
                buffer.clear();
            }
        } finally {
            buffer.release();
        }
    }
}
