package com.salts_inventory_update.compat.nativewindows;

import net.fabricmc.loader.api.FabricLoader;

public final class TransmitterRelease {
    private TransmitterRelease() {}

    public static boolean affected() {
        // The 1.20 port publishes the same release number but checks the actual holder.
        var loader = FabricLoader.getInstance();
        return loader.getModContainer("minecraft").filter(mod ->
                "1.21.1".equals(mod.getMetadata().getVersion().getFriendlyString())).isPresent()
                && loader.getModContainer("deeperdarker").filter(mod ->
                "1.3.3-plus-b".equals(mod.getMetadata().getVersion().getFriendlyString())).isPresent();
    }
}
