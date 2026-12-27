package com.salts_inventory_update.compat.regions;

import net.fabricmc.loader.api.FabricLoader;

public final class RegionsRelease {
    private RegionsRelease() {}

    public static boolean affected() {
        return FabricLoader.getInstance().getModContainer("regions_unexplored")
            .filter(mod -> mod.getMetadata().getVersion().getFriendlyString().equals("0.7.0+beta4"))
            .isPresent();
    }
}
