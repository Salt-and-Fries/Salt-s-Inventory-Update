package com.salts_inventory_update.compat;

import net.minecraft.ResourceLocationException;
import net.minecraft.resources.ResourceLocation;

/** Only the nullable factories are common to both 1.20.1 loaders without deprecation. */
public final class ResourceIds {
    private ResourceIds() { }

    public static ResourceLocation of(String namespace, String path) {
        ResourceLocation id = ResourceLocation.tryBuild(namespace, path);
        if (id == null) throw new ResourceLocationException("Invalid resource location: " + namespace + ":" + path);
        return id;
    }

    public static ResourceLocation parse(String value) {
        ResourceLocation id = ResourceLocation.tryParse(value);
        if (id == null) throw new ResourceLocationException("Invalid resource location: " + value);
        return id;
    }
}
