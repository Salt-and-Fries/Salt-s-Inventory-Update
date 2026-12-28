package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.api.client.desktop.DesktopHudView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** JEI Stuff submits slot-local cubes. The GUI sorts their bounds before applying the stored pose. */
@Pseudo
@Mixin(targets = "cy.jdkdigital.jeistuff.client.BlockSceneRenderState", remap = false)
abstract class JeiStuffSceneMixin {
    @WrapOperation(method = "<init>", require = 1, allow = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/state/gui/pip/PictureInPictureRenderState;getBounds(IIIILnet/minecraft/client/gui/navigation/ScreenRectangle;)Lnet/minecraft/client/gui/navigation/ScreenRectangle;"))
    private static ScreenRectangle siu$sceneBounds(int x0, int y0, int x1, int y1, ScreenRectangle clip,
            Operation<ScreenRectangle> bounds, @Local(argsOnly = true) Matrix3x2f pose) {
        if (!(Minecraft.getInstance().screen instanceof DesktopHudView)) return bounds.call(x0, y0, x1, y1, clip);
        var area = bounds.call(x0, y0, x1, y1, null).transformMaxBounds(pose);
        return clip == null ? area : clip.intersection(area);
    }
}
