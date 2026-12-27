package com.salts_inventory_update.compat.nativewindows.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/** Ender Storage 2.11 caches channels by string, but passes the tile's mutable
 * Frequency into each new storage. An update packet then rewrites the cached
 * owner's identity when the same tile changes channels. Snapshot once at
 * creation, keeping the storage instance and its contents shared as usual. */
@Pseudo
@Mixin(targets = "codechicken.enderstorage.plugin.EnderItemStoragePlugin", remap = false)
abstract class EnderStorageFrequencyMixin {
    @ModifyArgs(method = "createEnderStorage", require = 1, allow = 1, at = @At(value = "INVOKE", target =
            "Lcodechicken/enderstorage/storage/EnderItemStorage;<init>(Lcodechicken/enderstorage/manager/EnderStorageManager;Lcodechicken/enderstorage/api/Frequency;)V"))
    private void siu$snapshotFrequency(Args args) {
        Object frequency = args.get(1);
        try {
            args.set(1, frequency.getClass().getMethod("copy").invoke(frequency));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot snapshot Ender Storage channel", failure);
        }
    }
}
