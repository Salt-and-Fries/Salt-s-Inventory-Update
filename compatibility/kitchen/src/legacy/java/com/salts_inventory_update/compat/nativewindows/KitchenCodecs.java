package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.compat.ResourceIds;
import net.minecraft.resources.ResourceLocation;

final class KitchenCodecs {
    private KitchenCodecs() {}

    static final ResourceLocation ENERGY = ResourceIds.parse(OvenPower.CHANNEL);
    static final ResourceLocation ACTION = ResourceIds.of("salts_inventory_compat", "kitchen/action");
    static final ResourceLocation SNAPSHOT = ResourceIds.of("salts_inventory_compat", "kitchen/snapshot");
}
