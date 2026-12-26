package com.salts_inventory_update.network;

import com.salts_inventory_update.network.DesktopPackets.DesktopHelloPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopModePayload;
import com.salts_inventory_update.protocol.DesktopProtocol;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MenuAdvertisementCodecTest {
    @Test void largePackKeepsEveryMenuThroughConnectionAndUpdates() {
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        try {
            for (int size : new int[]{1112, DesktopProtocol.MAX_SUPPORTED_MENU_IDS}) {
                var ids = IntStream.range(0, size).mapToObj(i -> "pack:machine_" + i).toList();
                var forced = List.of("pack:forced");
                var hello = new DesktopHelloPayload(DesktopProtocol.VERSION, 41L,
                        DesktopProtocol.KNOWN_CAPABILITIES, true, forced, ids);
                var mode = new DesktopModePayload(41L, 2L, true, forced, ids);
                var nativeMenus = new NativeTemplateCapabilities(41L, ids);
                DesktopHelloPayload.CODEC.encode(buffer, hello);
                assertEquals(hello, DesktopHelloPayload.CODEC.decode(buffer));
                DesktopModePayload.CODEC.encode(buffer, mode);
                assertEquals(mode, DesktopModePayload.CODEC.decode(buffer));
                NativeTemplateCapabilities.CODEC.encode(buffer, nativeMenus);
                assertEquals(nativeMenus, NativeTemplateCapabilities.CODEC.decode(buffer));
                assertFalse(buffer.isReadable());
            }
        } finally {
            buffer.release();
        }
    }

    @Test void excessAndNegativeDeclarationsAreRejectedBeforeReadingAnyEntries() {
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        try {
            for (int size : new int[]{-1, DesktopProtocol.MAX_SUPPORTED_MENU_IDS + 1}) {
                buffer.writeVarInt(DesktopProtocol.VERSION);
                buffer.writeLong(41L);
                buffer.writeVarLong(0L);
                buffer.writeBoolean(true);
                buffer.writeVarInt(0);
                buffer.writeVarInt(size);
                assertThrows(IllegalArgumentException.class, () -> DesktopHelloPayload.CODEC.decode(buffer));
                buffer.clear();
                buffer.writeLong(41L);
                buffer.writeVarInt(size);
                assertThrows(IllegalArgumentException.class, () -> NativeTemplateCapabilities.CODEC.decode(buffer));
                buffer.clear();
            }
        } finally {
            buffer.release();
        }
    }
}
