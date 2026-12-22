package com.salts_inventory_update.compat.sophisticated;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SophisticatedDecorationTest {
    @Test void isolatedColorEventsDoNotRequireAnActiveInheritanceArrow() {
        for (String key : new String[] {"mainColor", "accentColor"}) {
            var data = new CompoundTag();
            data.putInt(key, 0xFFABCDEF);
            assertTrue(DecorationAction.valid(data, slot -> false));
            data.putInt("slot", 1);
            assertFalse(DecorationAction.valid(data, slot -> true));
        }
    }

    @Test void rejectIncompleteForeignAndInactiveActions() {
        assertFalse(DecorationAction.valid(null, slot -> true));
        var data = new CompoundTag();
        data.putString("action", "setInheritance");
        data.putBoolean("inheritance", true);
        assertFalse(DecorationAction.valid(data, slot -> true));
        for (int index : new int[] {-1, 0, 7, Integer.MAX_VALUE}) {
            data.putInt("slot", index);
            assertFalse(DecorationAction.valid(data, slot -> true));
        }
        data.putInt("slot", 1);
        assertFalse(DecorationAction.valid(data, slot -> false));
        data.putString("action", "changeInventory");
        assertFalse(DecorationAction.valid(data, slot -> true));
    }
}
