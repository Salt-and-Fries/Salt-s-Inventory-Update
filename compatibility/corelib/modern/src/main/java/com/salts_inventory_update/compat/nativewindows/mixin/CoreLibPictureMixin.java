package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import com.salts_inventory_update.compat.nativewindows.CoreLibPictures;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Core Lib submits the preview in widget space. Resolve its pose before clipping. */
@Pseudo
@Mixin(targets = "com.supermartijn642.core.gui.ArbitraryPictureInPictureRenderer$State", remap = false)
public abstract class CoreLibPictureMixin implements DesktopNativePicture<Object> {
    @Shadow @Final private Matrix3x2f pose;
    @Shadow @Final private BiConsumer<?, ?> rendering;

    @Override public ScreenRectangle desktopPictureBounds(ScreenRectangle raw) {
        return raw.transformMaxBounds(pose);
    }

    @Override public Object moveDesktopPicture(ScreenRectangle area, ScreenRectangle scissor) {
        return CoreLibPictures.create(area, scissor, rendering);
    }
}
