package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.refinedmods.refinedstorage.api.network.storage.StorageNetworkComponent;
import com.ultramega.stepcrafter.common.stepcrafter.StepCrafterProvider;
import com.ultramega.stepcrafter.common.stepcrafter.task.StepTask;
import com.ultramega.stepcrafter.common.stepcrafter.task.StepTaskImpl;
import com.ultramega.stepcrafter.common.stepcrafter.task.StepTaskState;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The crafter serializes its queue only when its chunk is saved. Network
 * commands mutate that queue without passing through a block inventory. */
@Pseudo
@Mixin(targets = "com.ultramega.stepcrafter.common.stepcrafter.task.StepTaskContainer", remap = false)
abstract class RefinedStepPersistenceMixin {
    @Shadow @Final private StepCrafterProvider stepCrafterProvider;

    @Unique
    private void siu$queueChanged() {
        if (!(stepCrafterProvider instanceof RefinedStepOwnerAccessor provider)) return;
        var owner = provider.siu$stepOwner();
        // Loading also inserts the saved tasks, before the block joins a world.
        if (owner != null && !owner.isRemoved() && owner.getLevel() instanceof ServerLevel level)
            level.blockEntityChanged(owner.getBlockPos());
    }

    @Inject(method = {"add", "cancel"}, at = @At("RETURN"), remap = false)
    private void siu$saveRequest(CallbackInfo callback) {
        siu$queueChanged();
    }

    @WrapMethod(method = "craft(Lcom/ultramega/stepcrafter/common/stepcrafter/task/StepTask;"
            + "Lcom/refinedmods/refinedstorage/api/network/storage/StorageNetworkComponent;)Z", remap = false)
    private boolean siu$saveProgress(StepTask task, StorageNetworkComponent storage, Operation<Boolean> craft) {
        var before = task.getState();
        boolean removed = craft.call(task, storage);
        var after = task.getState();
        // StepTaskImpl sets RUNNING only after producing an output. Its craft()
        // boolean is true even on repeated ticks waiting for an ingredient.
        if (removed || before != after || task instanceof StepTaskImpl && after == StepTaskState.RUNNING)
            siu$queueChanged();
        return removed;
    }
}
