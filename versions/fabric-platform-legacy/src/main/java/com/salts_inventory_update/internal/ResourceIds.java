package com.salts_inventory_update.internal;

import net.minecraft.resources.ResourceLocation;

/** Fabric 1.20.1 has the strict constructors but lacks Forge's backported factories. */
public final class ResourceIds {
    private ResourceIds() { }

    public static ResourceLocation of(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }

    public static ResourceLocation parse(String id) {
        return new ResourceLocation(id);
    }
}
