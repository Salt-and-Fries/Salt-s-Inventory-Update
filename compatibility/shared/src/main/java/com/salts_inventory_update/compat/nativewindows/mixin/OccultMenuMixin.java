package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.OccultStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "com.klikli_dev.occultism.common.container.storage.StorageControllerContainerBase", remap = false)
abstract class OccultMenuMixin implements OccultStorage.Geometry {
    @Unique private int siu$visibleRows;
    @Override public int siu$rows() { return siu$visibleRows; }
    @Override public void siu$rows(int count) { siu$visibleRows = count; }
}
