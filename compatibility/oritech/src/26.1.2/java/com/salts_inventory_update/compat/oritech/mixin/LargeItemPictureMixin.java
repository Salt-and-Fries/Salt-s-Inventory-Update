package com.salts_inventory_update.compat.oritech.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import rearth.oritech.client.ui.render.LargeItemRenderState;

@Pseudo
@Mixin(targets = "rearth.oritech.client.ui.render.LargeItemRenderState", remap = false)
abstract class LargeItemPictureMixin implements DesktopNativePicture<LargeItemRenderState> {
    @Override public ScreenRectangle desktopPictureBounds(ScreenRectangle raw) {
        return raw.transformMaxBounds(((LargeItemRenderState) (Object) this).pose());
    }

    @Override public LargeItemRenderState moveDesktopPicture(ScreenRectangle area, ScreenRectangle scissor) {
        var source = (LargeItemRenderState) (Object) this;
        return new LargeItemRenderState(source.stack(), area.left(), area.top(), area.right(),
                area.bottom(), source.scale(), new Matrix3x2f(), scissor);
    }
}
