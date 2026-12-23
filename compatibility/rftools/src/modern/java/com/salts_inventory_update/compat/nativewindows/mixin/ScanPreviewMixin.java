package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import com.salts_inventory_update.compat.nativewindows.ScanPictures;
import java.util.List;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** ScanPreviewRenderer applies its GUI pose separately from the 3D camera. */
@Pseudo
@Mixin(targets = "mcjty.rftoolsbuilder.shapes.ScanPreviewRenderer$State", remap = false)
abstract class ScanPreviewMixin implements DesktopNativePicture<Object> {
    @Shadow @Final private List<?> meshes;
    @Shadow @Final private Matrix4f transform;
    @Shadow @Final private Matrix3x2f pose;

    @Override public ScreenRectangle desktopPictureBounds(ScreenRectangle raw) {
        return raw.transformMaxBounds(pose);
    }

    @Override public Object moveDesktopPicture(ScreenRectangle area, ScreenRectangle scissor) {
        return ScanPictures.create(meshes, transform, area, scissor);
    }
}
