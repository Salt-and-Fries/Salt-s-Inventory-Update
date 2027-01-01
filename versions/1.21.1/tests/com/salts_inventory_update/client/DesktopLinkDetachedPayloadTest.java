package com.salts_inventory_update.client;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.network.DesktopPackets.DesktopLinkDetachedPayload;
import com.salts_inventory_update.protocol.DesktopProtocol;
import net.minecraft.core.RegistryAccess;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class DesktopLinkDetachedPayloadTest {
    @Test
    void preservesWorldCoordinatesAndConnectionThroughTheOpeningChannel() {
        for (String source : new String[] {"block:minecraft:overworld:-12,70,8", "chest:menu:world:0,64,0|1,64,0"}) {
            var message = new DesktopLinkDetachedPayload(137L, source);
            byte[] bytes = DesktopPayloadCodecs.encode(RegistryAccess.EMPTY, DesktopLinkDetachedPayload.CODEC, message);
            assertEquals(message, DesktopPayloadCodecs.decode(RegistryAccess.EMPTY, DesktopLinkDetachedPayload.CODEC, bytes));
        }
    }

    @Test
    void cannotDetachLocalPlayerOrNonBlockSources() {
        assertThrows(IllegalArgumentException.class, () -> new DesktopLinkDetachedPayload(0L, "block:minecraft:overworld:0,64,0"));
        for (String source : new String[] {"local:inventory", "source:block:world:0,64,0", "entity:world:123",
                "block:" + "x".repeat(DesktopProtocol.MAX_SOURCE_TEXT_LENGTH)}) {
            assertThrows(IllegalArgumentException.class, () -> new DesktopLinkDetachedPayload(7L, source));
        }
    }
}
