package com.salts_inventory_update.network;

import com.salts_inventory_update.network.DesktopPackets.DesktopCloseSessionPayload;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DesktopCloseIntentTest {
    @Test void individualAndWorkspaceClosePreserveTheAuthenticatedSession() {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            for (boolean individual : new boolean[]{false, true}) {
                var message = new DesktopCloseSessionPayload(1217, individual);
                message.write(buffer);
                assertEquals(message, new DesktopCloseSessionPayload(buffer));
                assertFalse(buffer.isReadable());
                buffer.clear();
                message.write(buffer);
                buffer.writerIndex(buffer.writerIndex() - 1);
                assertThrows(IndexOutOfBoundsException.class, () -> new DesktopCloseSessionPayload(buffer));
                buffer.clear();
            }
        } finally {
            buffer.release();
        }
    }
}
