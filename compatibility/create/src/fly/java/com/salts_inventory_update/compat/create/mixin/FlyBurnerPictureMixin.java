package com.salts_inventory_update.compat.create.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativePicture;
import com.zurrtum.create.client.foundation.gui.render.BlazeBurnerRenderState;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The order board's animated keeper is a custom picture with no native scissor. */
@Pseudo
@Mixin(targets = "com.zurrtum.create.client.foundation.gui.render.BlazeBurnerRenderState", remap = false)
abstract class FlyBurnerPictureMixin implements DesktopNativePicture<Object> {
    @Unique private ScreenRectangle siu$clip;

    @Override public ScreenRectangle desktopPictureBounds(ScreenRectangle raw) {
        return raw.transformMaxBounds(((BlazeBurnerRenderState) (Object) this).pose());
    }

    @Override public Object moveDesktopPicture(ScreenRectangle area, ScreenRectangle scissor) {
        var burner = (BlazeBurnerRenderState) (Object) this;
        var copy = new BlazeBurnerRenderState(new Matrix3x2f(), area.left(), area.top(),
                burner.world(), burner.block(), burner.heatLevel(), burner.animation(),
                burner.drawGoggles(), burner.hash(), scissor);
        ((FlyBurnerPictureMixin) (Object) copy).siu$clip = scissor;
        return copy;
    }

    @Inject(method = {"scissorArea", "comp_4128"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void siu$clipKeeper(CallbackInfoReturnable<ScreenRectangle> result) {
        if (siu$clip != null) result.setReturnValue(siu$clip);
    }
}
