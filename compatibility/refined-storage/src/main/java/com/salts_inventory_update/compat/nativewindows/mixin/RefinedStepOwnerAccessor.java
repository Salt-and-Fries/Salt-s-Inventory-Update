package com.salts_inventory_update.compat.nativewindows.mixin;

import com.ultramega.stepcrafter.common.stepcrafter.StepCrafterBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.ultramega.stepcrafter.common.stepcrafter.StepCrafterNetworkNode", remap = false)
public interface RefinedStepOwnerAccessor {
    @Accessor(value = "blockEntity", remap = false)
    StepCrafterBlockEntity siu$stepOwner();
}
