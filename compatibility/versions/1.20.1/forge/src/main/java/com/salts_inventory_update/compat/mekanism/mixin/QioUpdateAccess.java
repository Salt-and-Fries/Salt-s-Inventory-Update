package com.salts_inventory_update.compat.mekanism.mixin;

import it.unimi.dsi.fastutil.objects.Object2LongMap;
import mekanism.common.lib.inventory.HashedItem.UUIDAwareHashedItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "mekanism.common.network.to_client.PacketQIOItemViewerGuiSync", remap = false)
public interface QioUpdateAccess {
    @Accessor("itemMap") Object2LongMap<UUIDAwareHashedItem> siu$items();
    @Accessor("countCapacity") long siu$countCapacity();
    @Accessor("typeCapacity") int siu$typeCapacity();
}
