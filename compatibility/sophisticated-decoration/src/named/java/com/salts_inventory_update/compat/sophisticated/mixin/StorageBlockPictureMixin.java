package com.salts_inventory_update.compat.sophisticated.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.p3pp3rf1y.sophisticatedstorage.client.render.StorageBlockPreviewRenderState;
import org.spongepowered.asm.mixin.Mixin;

/** Preserve the publisher's concrete picture state and renderer when moving a native fragment. */
@Mixin(value = StorageBlockPreviewRenderState.class, remap = false)
public abstract class StorageBlockPictureMixin implements DesktopNativePicture<StorageBlockPreviewRenderState> {
    @Override
    public StorageBlockPreviewRenderState moveDesktopPicture(ScreenRectangle area, ScreenRectangle scissor) {
        var state = (StorageBlockPreviewRenderState) (Object) this;
        return new StorageBlockPreviewRenderState(state.storageBlockEntity(), state.otherStorageBlockEntity(),
            state.otherStorageOffset(), state.xAxisRotation(), state.yAxisRotation(), state.previewScale(),
            state.partialTicks(), state.pose(), scissor, area.left(), area.top(), area.right(), area.bottom());
    }
}
