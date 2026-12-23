package com.salts_inventory_update.compat.dire.mixin;

import com.direwolf20.buildinggadgets2.client.renderer.GuiTemplatePreview;
import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** The host translates the preview rectangle. Keep the publisher's 3D camera and mesh. */
@Pseudo
@Mixin(targets = "com.direwolf20.buildinggadgets2.client.renderer.GuiTemplatePreview$State", remap = false)
abstract class GadgetPreviewMixin implements DesktopNativePicture<GuiTemplatePreview.State> {
    @Override public ScreenRectangle desktopPictureBounds(ScreenRectangle raw) {
        return raw.transformMaxBounds(((GuiTemplatePreview.State) (Object) this).pose);
    }

    @Override public GuiTemplatePreview.State moveDesktopPicture(ScreenRectangle area, ScreenRectangle clip) {
        var source = (GuiTemplatePreview.State) (Object) this;
        return new GuiTemplatePreview.State(area.left(), area.top(), area.right(), area.bottom(), new Matrix3x2f(),
                clip, source.guiScale, source.rotX, source.rotY, source.zoom, source.panX, source.panY,
                source.templateUuid, source.statePosList);
    }
}
