package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.support.widget.CheckboxWidget;
import com.refinedmods.refinedstorage.common.support.widget.TextMarquee;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** RS changes the checkbox message on edit and reset, but draws the original
 * marquee, whose width is frozen at construction. Keep its localized component
 * and scrolling behavior within the space before the adjacent Reset button. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.security.AbstractSecurityCardScreen", remap = false)
abstract class RefinedCardLabelMixin {
    @Inject(method = "createPermissionResetButton", at = @At("RETURN"), remap = false)
    private void siu$fitInitialLabel(@Coerce Object permission, CheckboxWidget box, int y, boolean visible,
                                     CallbackInfoReturnable<Button> result) {
        Button reset = result.getReturnValue();
        if (box.getX() + box.getWidth() > reset.getX() - 4) siu$fitLabel(box, reset);
    }

    @Inject(method = "updateCheckboxAndResetButton", at = @At("TAIL"), remap = false)
    private void siu$refreshLabel(CheckboxWidget box, Button reset, @Coerce Object permission, CallbackInfo ci) {
        siu$fitLabel(box, reset);
    }

    @Unique
    private void siu$fitLabel(CheckboxWidget box, Button reset) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return;
        int prefix = box.getHeight() + 4; // RS uses a square box followed by four GUI pixels.
        int available = reset.getX() - 4 - box.getX() - prefix;
        var text = box.getMessage();
        box.setWidth(prefix + Math.min(available, Minecraft.getInstance().font.width(text)));
        ((RefinedCheckboxAccessor) box).siu$setMarquee(new TextMarquee(text, available));
    }
}
