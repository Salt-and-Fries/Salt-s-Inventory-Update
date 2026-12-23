package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only the Forge book writes a second copy of the window title over its parchment. */
@Pseudo
@Mixin(targets = "alexthw.not_enough_glyphs.common.spellbinder.SpellBinderScreen", remap = false)
abstract class SpellBinderLabelsMixin {
    @Inject(method = {"renderLabels", "m_280003_"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void siu$singleTitle(GuiGraphics graphics, int x, int y, CallbackInfo callback) {
        if (DesktopNativeRenderTarget.current().isPresent()) callback.cancel();
    }
}
