package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.compat.refined.RefinedUpdates;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** A controller power change can notify several open monitors and managers. */
@Pseudo
@Mixin(targets = {"com.ultramega.stepcrafter.common.stepcrafter.stepcraftingmonitor.AbstractStepCraftingMonitorContainerMenu",
        "com.ultramega.stepcrafter.common.stepmanager.AbstractStepManagerContainerMenu"}, remap = false)
abstract class RefinedStepActivityMixin {
    @WrapMethod(method = "activeChanged", remap = false)
    private void siu$active(boolean active, Operation<Void> original) {
        RefinedUpdates.watch((AbstractContainerMenu) (Object) this, () -> original.call(active));
    }
}
