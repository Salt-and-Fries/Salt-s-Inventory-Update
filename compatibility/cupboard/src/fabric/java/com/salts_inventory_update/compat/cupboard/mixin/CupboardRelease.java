package com.salts_inventory_update.compat.cupboard.mixin;

import net.fabricmc.loader.api.FabricLoader;

final class CupboardRelease {
    private CupboardRelease() {}

    static boolean affected() {
        return FabricLoader.getInstance().getModContainer("cupboard").filter(mod ->
                switch (mod.getMetadata().getVersion().getFriendlyString()) {
                    case "1.20.1-4.4.1", "26.1-4.4.1", "26.2-4.4.1", "26.3-4.4.1" -> true;
                    default -> false;
                }).isPresent();
    }
}
