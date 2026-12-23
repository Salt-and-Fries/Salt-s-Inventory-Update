package com.salts_inventory_update.compat.cyclops.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageBase", remap = false)
public interface TerminalSelection {
    @Accessor("selectedTabIndexValueId") int siu$selectedTabIndexValueId();
    @Accessor("selectedChannelValueId") int siu$selectedChannelValueId();
}
