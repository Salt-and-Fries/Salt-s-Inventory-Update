package com.salts_inventory_update.compat.draconic.mixin;

import com.brandon3055.brandonscore.lib.entityfilter.FilterBase;
import com.brandon3055.brandonscore.lib.entityfilter.FilterGroup;
import com.brandon3055.brandonscore.lib.entityfilter.FilterType;
import com.salts_inventory_update.compat.draconic.DraconicFilters;
import com.salts_inventory_update.compat.draconic.DraconicWindow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only override BC's submit step for the hosted menu's actual filter. */
@Pseudo
@Mixin(targets = "com.brandon3055.brandonscore.lib.entityfilter.EntityFilter", remap = false)
abstract class DraconicFilterMixin {
    @Inject(method = "clientAddNode", at = @At("HEAD"), cancellable = true)
    private void siu$add(FilterType type, FilterGroup parent, CallbackInfo callback) {
        if (parent != null && DraconicWindow.filter(this, DraconicFilters.ADD, parent.getNodeId(), type, null))
            callback.cancel();
    }

    @Inject(method = "clientRemoveNode", at = @At("HEAD"), cancellable = true)
    private void siu$remove(int id, CallbackInfo callback) {
        if (DraconicWindow.filter(this, DraconicFilters.REMOVE, id, null, null)) callback.cancel();
    }

    @Inject(method = "clientModifiedNode", at = @At("HEAD"), cancellable = true)
    private void siu$edit(FilterBase node, CallbackInfo callback) {
        if (DraconicWindow.filter(this, DraconicFilters.EDIT, node.getNodeId(), node.getType(), node))
            callback.cancel();
    }

    @Inject(method = "clientClearFilter", at = @At("HEAD"), cancellable = true)
    private void siu$clear(CallbackInfo callback) {
        if (DraconicWindow.filter(this, DraconicFilters.CLEAR, 0, null, null)) callback.cancel();
    }
}
