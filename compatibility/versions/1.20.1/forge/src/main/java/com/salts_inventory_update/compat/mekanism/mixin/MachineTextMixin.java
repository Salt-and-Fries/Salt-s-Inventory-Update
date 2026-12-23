package com.salts_inventory_update.compat.mekanism.mixin;

import com.salts_inventory_update.compat.mekanism.MachineCaptions;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 10.4 draws inventory captions directly in each subclass. */
@Pseudo
@Mixin(targets = "mekanism.client.render.IFancyFontRenderer", remap = false)
interface MachineTextMixin {
    @Inject(method = "drawString", at = @At("HEAD"), cancellable = true)
    private void siu$text(GuiGraphics graphics, Component label, int x, int y, int color, CallbackInfoReturnable<Integer> result) {
        if (this instanceof MachineCaptions screen && screen.siu$repeatedLabel(label)) result.setReturnValue(x);
    }

    @Inject(method = "drawTitleText", at = @At("HEAD"), cancellable = true)
    private void siu$title(GuiGraphics graphics, Component label, float y, CallbackInfo callback) {
        if (this instanceof MachineCaptions screen && screen.siu$repeatedLabel(label)) callback.cancel();
    }
}
