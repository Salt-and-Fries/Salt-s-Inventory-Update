package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.api.storage.tracked.TrackedResource;
import com.salts_inventory_update.compat.refined.RefinedUpdates;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.grid.AbstractGridContainerMenu", remap = false)
abstract class RefinedGridWatcherMixin {
    @WrapMethod(method = "onChanged", remap = false)
    private void siu$changed(ResourceKey resource, long delta, TrackedResource tracker, Operation<Void> original) {
        RefinedUpdates.watch((AbstractContainerMenu) (Object) this, () -> original.call(resource, delta, tracker));
    }

    @WrapMethod(method = "onActiveChanged", remap = false)
    private void siu$active(boolean active, Operation<Void> original) {
        RefinedUpdates.watch((AbstractContainerMenu) (Object) this, () -> original.call(active));
    }

    @WrapMethod(method = "invalidate", remap = false)
    private void siu$invalidate(Operation<Void> original) {
        RefinedUpdates.watch((AbstractContainerMenu) (Object) this, original::call);
    }
}
