package com.salts_inventory_update.compat.cyclops;

import net.minecraft.nbt.IntTag;

final class CyclopsInt {
    private CyclopsInt() {}

    static int get(IntTag tag) {
        return tag.getAsInt();
    }
}
