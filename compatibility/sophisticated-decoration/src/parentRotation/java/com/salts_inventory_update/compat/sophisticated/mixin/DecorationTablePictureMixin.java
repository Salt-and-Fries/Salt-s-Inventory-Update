package com.salts_inventory_update.compat.sophisticated.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.p3pp3rf1y.sophisticatedstorage.client.render.DecorationTablePreviewRenderState;
import org.spongepowered.asm.mixin.Mixin;

/** Preserve the publisher's concrete picture state and renderer when moving a native fragment. */
@Mixin(value = DecorationTablePreviewRenderState.class, remap = false)
public abstract class DecorationTablePictureMixin implements DesktopNativePicture<DecorationTablePreviewRenderState> {
    @Override
    public DecorationTablePreviewRenderState moveDesktopPicture(ScreenRectangle area, ScreenRectangle scissor) {
        var state = (DecorationTablePreviewRenderState) (Object) this;
        return new DecorationTablePreviewRenderState(state.itemStackRenderState(), state.pose(), scissor,
            area.left(), area.top(), area.right(), area.bottom(), state.manualParentRotation());
    }
}
