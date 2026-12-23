package com.salts_inventory_update.server;

import com.salts_inventory_update.protocol.DesktopProtocol;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.SharedConstants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OpeningDataTest {
    @BeforeAll static void bootstrap() { SharedConstants.tryDetectVersion(); Bootstrap.bootStrap(); }

    @Test void emptyForgeWriterWorksOnlyForOptionalOpeningData() {
        var used = new AtomicReference<FriendlyByteBuf>();
        assertArrayEquals(new byte[0], DesktopContainerSessions.encodeOpeningData(used::set, false));
        assertEquals(0, used.get().refCnt());
        assertThrows(IllegalArgumentException.class,
                () -> DesktopContainerSessions.encodeOpeningData(used::set, true));
        assertEquals(0, used.get().refCnt());
    }

    @Test void optionalAndRequiredMenusBothObservePayloadLimitAndReaderIndex() {
        for (boolean required : new boolean[]{false, true}) {
            byte[] result = DesktopContainerSessions.encodeOpeningData(buf -> {
                buf.writeByte(8);
                buf.writeByte(23);
                buf.readByte();
            }, required);
            assertArrayEquals(new byte[]{23}, result);
            assertThrows(IllegalArgumentException.class, () -> DesktopContainerSessions.encodeOpeningData(
                    buf -> buf.writeZero(DesktopProtocol.MAX_CUSTOM_DATA_BYTES + 1), required));
        }
    }
}
