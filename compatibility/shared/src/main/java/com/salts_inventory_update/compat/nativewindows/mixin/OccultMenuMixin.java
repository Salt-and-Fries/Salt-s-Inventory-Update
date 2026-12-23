package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.compat.nativewindows.OccultStorageWindow;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "com.klikli_dev.occultism.common.container.storage.StorageControllerContainerBase", remap = false)
abstract class OccultMenuMixin implements OccultStorageWindow.Target {
    @Unique private @Nullable DesktopNativeContext<?, ?> siu$recipeWindow;
    @Override public @Nullable DesktopNativeContext<?, ?> siu$storageOwner() { return siu$recipeWindow; }
    @Override public void siu$storageOwner(@Nullable DesktopNativeContext<?, ?> owner) { siu$recipeWindow = owner; }

    @Unique private int siu$visibleRows;
    @Override public int siu$rows() { return siu$visibleRows; }
    @Override public void siu$rows(int count) { siu$visibleRows = count; }
}
