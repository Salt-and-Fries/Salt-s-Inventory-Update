package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.refinedmods.refinedstorage.api.autocrafting.status.TaskStatus;
import com.refinedmods.refinedstorage.api.autocrafting.task.TaskId;
import com.salts_inventory_update.compat.refined.RefinedUpdates;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** A shared network notifies each monitor separately. RS 3 also notifies subscribed grids. */
@Pseudo
@Mixin(targets = {"com.refinedmods.refinedstorage.common.autocrafting.monitor.AbstractAutocraftingMonitorContainerMenu",
        "com.refinedmods.refinedstorage.common.grid.AbstractGridContainerMenu"}, remap = false)
abstract class RefinedTaskWatcherMixin {
    @WrapMethod(method = "taskStatusChanged", remap = false)
    private void siu$status(TaskStatus status, Operation<Void> original) {
        RefinedUpdates.watch((AbstractContainerMenu) (Object) this, () -> original.call(status));
    }

    @WrapMethod(method = "taskAdded(Lcom/refinedmods/refinedstorage/api/autocrafting/status/TaskStatus;)V", remap = false)
    private void siu$added(TaskStatus status, Operation<Void> original) {
        RefinedUpdates.watch((AbstractContainerMenu) (Object) this, () -> original.call(status));
    }

    @WrapMethod(method = "taskRemoved", remap = false)
    private void siu$removed(TaskId id, Operation<Void> original) {
        RefinedUpdates.watch((AbstractContainerMenu) (Object) this, () -> original.call(id));
    }
}
