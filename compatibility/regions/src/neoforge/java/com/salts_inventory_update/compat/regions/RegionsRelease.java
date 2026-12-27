package com.salts_inventory_update.compat.regions;

import net.neoforged.fml.loading.FMLLoader;

public final class RegionsRelease {
    private RegionsRelease() {}

    public static boolean affected() {
        var mods = FMLLoader.getCurrent().getLoadingModList();
        var file = mods == null ? null : mods.getModFileById("regions_unexplored");
        return file != null && file.getMods().stream().anyMatch(mod ->
            mod.getModId().equals("regions_unexplored") && mod.getVersion().toString().equals("0.7.0+beta4"));
    }
}
