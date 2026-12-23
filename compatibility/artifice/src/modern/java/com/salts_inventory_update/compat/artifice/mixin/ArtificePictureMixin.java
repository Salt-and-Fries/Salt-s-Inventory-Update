package com.salts_inventory_update.compat.artifice.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import io.redspace.irons_artifice.client.gui.GunPreviewRenderState;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** The native renderer subtracts the center of its rectangle from an absolute model anchor. */
@Pseudo
@Mixin(targets = "io.redspace.irons_artifice.client.gui.GunPreviewRenderState", remap = false)
abstract class ArtificePictureMixin implements DesktopNativePicture<GunPreviewRenderState> {
    @Override public GunPreviewRenderState moveDesktopPicture(ScreenRectangle area, ScreenRectangle scissor) {
        var source = (GunPreviewRenderState) (Object) this;
        return new GunPreviewRenderState(source.item(), source.itemX() + area.left() - source.x0(),
            source.itemY() + area.top() - source.y0(), source.yRot(), area.left(), area.top(),
            area.right(), area.bottom(), source.scale(), scissor);
    }
}
