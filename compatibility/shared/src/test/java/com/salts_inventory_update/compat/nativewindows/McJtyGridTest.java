package com.salts_inventory_update.compat.nativewindows;

import io.netty.buffer.Unpooled;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class McJtyGridTest {
    private static final BlockPos DESTINATION = new BlockPos(-35, 72, 180);

    @Test void inputFirstCraftingExtensionRetainsGridGapsAndPutsTheResultInCellZero() {
        var inputs = List.of("", "plank", "", "plank", "casket", "plank", "", "plank", "");
        var layout = List.of("", "plank", "", "plank", "casket", "plank", "", "plank", "", "repaired");
        var cells = McJtyGrid.transferOrder(layout, inputs, "repaired");
        assertEquals("repaired", cells.get(0));
        assertEquals(inputs, cells.subList(1, 10));
        assertEquals("repaired", layout.get(9));
        assertSame(cells, McJtyGrid.transferOrder(cells, inputs, cells.get(0)));
    }

    @Test void decorativeViewsStayOutsideTheStoragePattern() {
        assertEquals(List.of("result", "sample"), McJtyGrid.transferOrder(
                List.of("result", "render-only", "sample"), List.of("sample"), "result"));
    }

    @Test void malformedSizesFailBeforeDecodingOrAllocatingAnySamples() {
        var input = new FriendlyByteBuf(Unpooled.buffer());
        try {
            for (int count : new int[] {-1, 0, 9, 11, Integer.MAX_VALUE})
                assertThrows(IllegalArgumentException.class, () ->
                        McJtyGrid.read(input, count, () -> fail("unexpected item read"), false));
        } finally {
            input.release();
        }
    }

    @Test void acceptsExactlyTenCellsFollowedByTheDestinationOnBothWireFormats() {
        var input = new FriendlyByteBuf(Unpooled.buffer());
        try {
            for (boolean legacy : new boolean[] {true, false}) {
                input.clear();
                for (int i = 0; i < 10; i++) input.writeByte(i);
                if (legacy) input.writeBoolean(true);
                input.writeBlockPos(DESTINATION);
                var pattern = McJtyGrid.read(input, 10, () -> {
                    // Single byte per cell isolates packet framing from Minecraft's item registry.
                    assertEquals(input.readerIndex(), input.readUnsignedByte());
                    return null;
                }, legacy);
                assertEquals(DESTINATION, pattern.pos());
                assertEquals(10, pattern.cells().size());
                assertFalse(input.isReadable());
                input.readerIndex(0);
                input.writeByte(0);
                assertThrows(IllegalArgumentException.class, () -> McJtyGrid.read(input, 10, () -> {
                    input.skipBytes(1);
                    return null;
                }, legacy));
            }
        } finally {
            input.release();
        }
    }

    @Test void absentLegacyDestinationCannotFallBackToCurrentMenu() {
        var input = new FriendlyByteBuf(Unpooled.buffer());
        try {
            input.writeBoolean(false);
            assertThrows(IllegalArgumentException.class, () -> McJtyGrid.read(input, 10, () -> null, true));
        } finally {
            input.release();
        }
    }
}
