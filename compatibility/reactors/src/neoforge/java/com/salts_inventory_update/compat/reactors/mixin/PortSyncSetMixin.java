package com.salts_inventory_update.compat.reactors.mixin;

import com.salts_inventory_update.compat.reactors.SyncOwner;
import it.zerono.mods.zerocore.lib.item.inventory.container.data.sync.ContainerDataHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** Stamp decoded desktop data so a second menu cannot inherit a queued update after ID reuse. */
@Pseudo
@Mixin(targets = "it.zerono.mods.zerocore.lib.item.inventory.container.data.sync.ContainerDataHandler$SyncSet",
        remap = false)
abstract class PortSyncSetMixin implements SyncOwner.Decoded {
    @Unique private ContainerDataHandler siu$decoder;

    @Override public void siu$decodedBy(ContainerDataHandler owner) {
        siu$decoder = owner;
    }

    @Override public ContainerDataHandler siu$decoder() {
        return siu$decoder;
    }
}
