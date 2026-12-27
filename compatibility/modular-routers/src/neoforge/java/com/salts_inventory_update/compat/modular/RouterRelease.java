package com.salts_inventory_update.compat.modular;

import net.neoforged.fml.ModList;

/** Publisher versions with the inspected component and resource handler implementations. */
public final class RouterRelease {
    private static final String VERSION = ModList.get().getModContainerById("modularrouters")
            .map(mod -> mod.getModInfo().getVersion().toString()).orElse("");

    public static final boolean SNAPSHOT_FILTERS = VERSION.equals("26.1.2.2") || VERSION.equals("26.2.0.1");
    public static final boolean IMMUTABLE_PATTERNS = SNAPSHOT_FILTERS || VERSION.equals("13.2.7");

    private RouterRelease() {}
}
