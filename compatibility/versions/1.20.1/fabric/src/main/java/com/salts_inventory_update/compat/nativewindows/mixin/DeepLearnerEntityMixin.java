package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** HNN 5 draws its preview directly in the model-view matrix. Unlike its
 * background plate it bypasses the translated GuiGraphics pose. */
@Pseudo
@Mixin(targets = "dev.shadowsoffire.hostilenetworks.gui.DeepLearnerScreen", remap = false)
abstract class DeepLearnerEntityMixin {
    @ModifyVariable(method = "renderEntityInInventory", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float siu$entityX(float x) {
        return x + DesktopNativeRenderTarget.scissorOffset(true);
    }

    @ModifyVariable(method = "renderEntityInInventory", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float siu$entityY(float y) {
        return y + DesktopNativeRenderTarget.scissorOffset(false);
    }
}
