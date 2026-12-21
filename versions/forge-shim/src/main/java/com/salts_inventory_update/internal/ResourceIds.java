package com.salts_inventory_update.internal;

import net.minecraft.resources.ResourceLocation;

/** Forge 47.4 backports the strict factories and marks the constructors for removal. */
public final class ResourceIds {
    private ResourceIds() { }

    public static ResourceLocation of(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    public static ResourceLocation parse(String id) {
        return ResourceLocation.parse(id);
    }
}
