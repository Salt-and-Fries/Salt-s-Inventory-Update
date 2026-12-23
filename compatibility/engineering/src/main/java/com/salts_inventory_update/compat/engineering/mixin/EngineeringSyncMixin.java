package com.salts_inventory_update.compat.engineering.mixin;

import blusunrize.immersiveengineering.common.gui.sync.GenericContainerData;
import blusunrize.immersiveengineering.common.gui.sync.GenericDataSerializers.DataPair;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.util.Pair;
import com.salts_inventory_update.compat.engineering.EngineeringMenus;
import com.salts_inventory_update.compat.engineering.EngineeringWire;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** IE's ordinary data packet has no menu ID. A detached window must exclusively
 * use the addressed observer, including for the initial snapshot. */
@Pseudo
@Mixin(targets = "blusunrize.immersiveengineering.common.gui.IEContainerMenu", remap = false)
abstract class EngineeringSyncMixin implements EngineeringMenus.Observed {
    @Shadow @Final private List<GenericContainerData<?>> genericData;
    @Unique private @Nullable Consumer<List<Pair<Integer, DataPair<?>>>> siu$listener;

    // The synthetic loader event can precede the first broadcast, when IE's
    // cached dataPair values are still null. Only skip IE's own listener here.
    @Inject(method = "onContainerOpened", at = @At("HEAD"), cancellable = true)
    private static void siu$detachedOpen(@Coerce Object event, CallbackInfo ci) {
        if (EngineeringWire.detachedOpen(event)) ci.cancel();
    }

    @Override public void siu$listen(@Nullable Consumer<List<Pair<Integer, DataPair<?>>>> listener) {
        siu$listener = listener;
        if (listener == null || genericData.isEmpty()) return;
        var initial = new ArrayList<Pair<Integer, DataPair<?>>>(genericData.size());
        for (int i = 0; i < genericData.size(); i++) {
            var field = genericData.get(i);
            field.needsUpdate();
            initial.add(Pair.of(i, field.dataPair()));
        }
        listener.accept(initial);
    }

    // Observe IE's already computed dirty list once. A second needsUpdate()
    // pass would miss the changes consumed by the original broadcast.
    @WrapOperation(method = {"broadcastChanges", "m_38946_"}, at = @At(value = "INVOKE",
            target = "Ljava/util/List;isEmpty()Z"), remap = false)
    private boolean siu$changes(List<Pair<Integer, DataPair<?>>> changes, Operation<Boolean> empty) {
        boolean none = empty.call(changes);
        if (!none && siu$listener != null) siu$listener.accept(changes);
        return none;
    }
}
