package com.salts_inventory_update.compat.cupboard.mixin;

import net.minecraftforge.fml.loading.LoadingModList;

final class CupboardRelease {
    private CupboardRelease() {}

    static boolean affected() {
        var mods = LoadingModList.get();
        return mods != null && mods.getMods().stream().anyMatch(mod -> "cupboard".equals(mod.getModId())
                && "1.20.1-4.4".equals(mod.getVersion().toString()));
    }
}
