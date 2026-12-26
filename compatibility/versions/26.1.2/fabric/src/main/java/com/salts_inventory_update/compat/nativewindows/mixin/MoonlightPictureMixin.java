package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import com.salts_inventory_update.compat.nativewindows.MoonlightPictures;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "net.mehvahdjukaar.moonlight.api.client.gui.QuickPictureInPicture$State", remap = false)
abstract class MoonlightPictureMixin implements DesktopNativePicture<Object> {
    @Shadow @Final private int x0;
    @Shadow @Final private int x1;
    @Shadow @Final private float scale;
    @Shadow @Final private Matrix3x2f pose;

    @Override public ScreenRectangle desktopPictureBounds(ScreenRectangle raw) {
        return raw.transformMaxBounds(pose);
    }

    @Override public Object moveDesktopPicture(ScreenRectangle area, ScreenRectangle scissor) {
        return MoonlightPictures.move(this, area, scissor, scale * area.width() / (x1 - x0));
    }
}
