package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.refined.RefinedSources;
import java.lang.ref.WeakReference;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** Both released record types already expose identifier() and index(). */
@Pseudo
@Mixin(targets = {"com.refinedmods.refinedstorage.curios.CuriosSlotReference",
        "com.refinedmods.refinedstorage.curios.CuriosPlayerSlotReference"}, remap = false)
abstract class RefinedCurioMixin implements RefinedSources.Equipped {
    @Unique private WeakReference<RefinedSources.Host> siu$owner;

    @Override public RefinedSources.Host siu$host() {
        return siu$owner == null ? null : siu$owner.get();
    }

    @Override public void siu$track(RefinedSources.Host host) {
        siu$owner = new WeakReference<>(host);
    }
}
