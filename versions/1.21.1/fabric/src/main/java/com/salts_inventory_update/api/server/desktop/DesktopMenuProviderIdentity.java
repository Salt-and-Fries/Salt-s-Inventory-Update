package com.salts_inventory_update.api.server.desktop;

import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;

/** A per-player launcher with a known logical owner before menu construction.
 * Resolve only after checking the caller's access. Return null for independent
 * instances. A repeat must not create another watcher or charge opening costs. */
public interface DesktopMenuProviderIdentity {
    @Nullable ResourceLocation desktopMenuIdentity();
}
