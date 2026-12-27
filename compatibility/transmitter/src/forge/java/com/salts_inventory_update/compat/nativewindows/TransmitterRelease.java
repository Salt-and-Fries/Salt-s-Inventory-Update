package com.salts_inventory_update.compat.nativewindows;

import net.minecraftforge.fml.loading.LoadingModList;

public final class TransmitterRelease {
    private TransmitterRelease() {}

    public static boolean affected() {
        var mods = LoadingModList.get();
        return mods != null && mods.getMods().stream().anyMatch(mod -> "deeperdarker".equals(mod.getModId())
                && "1.3.3".equals(mod.getVersion().toString()));
    }
}
