package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.refinedmods.refinedstorage.api.autocrafting.task.TaskId;
import com.salts_inventory_update.compat.refined.RefinedUpdates;
import com.ultramega.stepcrafter.common.stepcrafter.status.StepTaskStatus;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Network task callbacks can arrive when a different window owns input. */
@Pseudo
@Mixin(targets = "com.ultramega.stepcrafter.common.stepcrafter.stepcraftingmonitor.AbstractStepCraftingMonitorContainerMenu", remap = false)
abstract class RefinedStepTaskMixin {
    @WrapMethod(method = {"taskAdded", "taskStatusChanged"}, remap = false)
    private void siu$task(StepTaskStatus status, Operation<Void> original) {
        RefinedUpdates.watch((AbstractContainerMenu) (Object) this, () -> original.call(status));
    }

    @WrapMethod(method = "taskRemoved", remap = false)
    private void siu$removed(TaskId id, Operation<Void> original) {
        RefinedUpdates.watch((AbstractContainerMenu) (Object) this, () -> original.call(id));
    }
}
