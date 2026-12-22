package com.salts_inventory_update.compat.sophisticated;

import java.util.function.IntPredicate;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;

/** The first material has no predecessor. Six arrows address slots one through six. */
final class DecorationAction {
    private DecorationAction() {}

    static boolean valid(CompoundTag data, IntPredicate active) {
        if (data == null) return false;
        if (data.size() == 1) return data.get("mainColor") instanceof IntTag || data.get("accentColor") instanceof IntTag;
        if (data.size() != 3 || !"setInheritance".equals(data.getString("action"))
            || !(data.get("inheritance") instanceof ByteTag) || !(data.get("slot") instanceof IntTag)) return false;
        int slot = data.getInt("slot");
        return slot >= 1 && slot <= 6 && active.test(slot);
    }
}
