package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/** Ender Storage 2.11 caches channels by string, but passes the tile's mutable
 * Frequency into each new storage. An update packet then rewrites the cached
 * owner's identity when the same tile changes channels. Snapshot once at
 * creation, keeping the storage instance and its contents shared as usual. */
@Pseudo
@Mixin(targets = "codechicken.enderstorage.plugin.EnderItemStoragePlugin", remap = false)
abstract class EnderStorageFrequencyMixin {
    @Coerce
    @WrapOperation(method = "createEnderStorage", require = 1, allow = 1, at = @At(value = "NEW",
            target = "codechicken/enderstorage/storage/EnderItemStorage"))
    private Object siu$snapshotFrequency(@Coerce Object manager, @Coerce Object frequency, Operation<Object> create) {
        try {
            return create.call(manager, frequency.getClass().getMethod("copy").invoke(frequency));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot snapshot Ender Storage channel", failure);
        }
    }
}
