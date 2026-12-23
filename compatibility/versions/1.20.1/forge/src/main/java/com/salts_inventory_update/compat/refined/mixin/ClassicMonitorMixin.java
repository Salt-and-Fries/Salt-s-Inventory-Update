package com.salts_inventory_update.compat.refined.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.refinedmods.refinedstorage.container.CraftingMonitorContainerMenu;
import com.salts_inventory_update.compat.refined.ClassicWindows;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.container.CraftingMonitorContainerMenu", remap = false)
abstract class ClassicMonitorMixin {
    @WrapMethod(method = "onChanged", remap = false)
    private void siu$monitor(Operation<Void> original) {
        ClassicWindows.observing((CraftingMonitorContainerMenu) (Object) this, () -> original.call());
    }
}
