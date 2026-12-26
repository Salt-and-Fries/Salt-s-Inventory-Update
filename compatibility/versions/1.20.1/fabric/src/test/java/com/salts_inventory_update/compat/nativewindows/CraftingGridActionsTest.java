package com.salts_inventory_update.compat.nativewindows;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.salts_inventory_update.compat.nativewindows.CraftingGridActions.Action;
import java.util.EnumSet;
import org.junit.jupiter.api.Test;

class CraftingGridActionsTest {
    @Test void commandsCarryOnlyTheOperationAndAnyRequiredPlayerSlot() {
        var inventory = EnumSet.of(Action.TRANSFER, Action.TRANSFER_ALL, Action.COMPRESS_ONE,
                Action.COMPRESS_STACK, Action.COMPRESS_ALL, Action.DECOMPRESS_ONE,
                Action.DECOMPRESS_STACK, Action.DECOMPRESS_ALL);
        for (var action : Action.values()) {
            byte op = (byte) action.ordinal();
            boolean requiresSlot = inventory.contains(action);
            assertSame(requiresSlot ? null : action, Action.decode(new byte[]{op}));
            for (int slot = -128; slot <= 127; slot++) {
                boolean allowed = requiresSlot && slot >= 0 && slot < 36;
                assertSame(allowed ? action : null, Action.decode(new byte[]{op, (byte) slot}));
            }
            assertNull(Action.decode(new byte[]{op, 9, 0}));
        }
    }

    @Test void invalidOperationsCannotSelectAHandler() {
        assertNull(Action.decode(new byte[0]));
        for (int op = -128; op <= 127; op++) {
            if (op >= 0 && op < Action.values().length) continue;
            assertNull(Action.decode(new byte[]{(byte) op}));
            assertNull(Action.decode(new byte[]{(byte) op, 9}));
        }
    }
}
