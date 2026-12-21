package com.salts_inventory_update.compat.ae2.nativeview;

import com.salts_inventory_update.compat.ResourceIds;
import net.minecraft.resources.ResourceLocation;

/** Target of the AE2 desktop bytecode patches for vanilla artwork IDs. */
public final class LegacyIdentifiers {
    private LegacyIdentifiers() { }
    public static ResourceLocation withDefaultNamespace(String path) { return ResourceIds.of("minecraft", path); }
}
