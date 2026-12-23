package com.salts_inventory_update.compat.mekanism.mixin;

import java.util.List;
import mekanism.common.network.to_client.container.property.PropertyData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "mekanism.common.network.to_client.container.PacketUpdateContainer", remap = false)
public interface UpdateAccess {
    @Accessor("windowId") short siu$id();
    @Accessor("data") List<PropertyData> siu$data();
}
