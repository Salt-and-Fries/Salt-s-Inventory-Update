package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.refined.RefinedUpdates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Expose the add-on's existing status setter without requiring the add-on at load time. */
@Pseudo
@Mixin(targets = "com.ultramega.interdimensionalwirelesstransmitter.common.interdimensionalwirelesstransmitter.InterdimensionalWirelessTransmitterContainerMenu",
        remap = false)
abstract class RefinedTransmitterMixin implements RefinedUpdates.InterdimensionalTransmitter {}
