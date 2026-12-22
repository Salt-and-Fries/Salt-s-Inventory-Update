package com.salts_inventory_update.compat.sophisticated;

import java.util.function.IntPredicate;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.p3pp3rf1y.sophisticatedstorage.block.DecorationTableBlockEntity.PartSlot;

final class DecorationAction {
    private DecorationAction() {}

    static boolean valid(CompoundTag data, IntPredicate active) {
        if (data == null) return false;
        if (data.size() == 1) return data.get("mainColor") instanceof IntTag || data.get("accentColor") instanceof IntTag;
        if (data.size() != 3 || !"setInheritance".equals(data.getStringOr("action", ""))
            || !(data.get("inheritance") instanceof ByteTag)) return false;
        String name = data.getStringOr("slot", "");
        if (name.isEmpty()) return false;
        PartSlot part = PartSlot.fromName(name);
        // Native fromName silently falls back to TOP_INNER_TRIM for unknown names.
        return part.getSerializedName().equals(name) && active.test(part.getSlotIndex());
    }
}
