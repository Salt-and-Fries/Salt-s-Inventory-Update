package com.salts_inventory_update.compat.sophisticated.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ColorPicker;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;
import net.p3pp3rf1y.sophisticatedstorage.client.gui.DecorationTableScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keep the picker and its confirm, clear and cancel buttons inside the detached workspace. */
@Mixin(value = DecorationTableScreen.class, remap = false)
public abstract class DecorationTableScreenMixin {
    @Shadow private ColorPicker colorPicker;

    @Inject(method = "openColorPicker", at = @At("TAIL"))
    private void salts_inventory_update$centerPicker(CallbackInfo ci) {
        salts_inventory_update$positionPicker();
    }

    @Inject(method = "init()V", at = @At("TAIL"), remap = true)
    private void salts_inventory_update$restorePicker(CallbackInfo ci) {
        salts_inventory_update$positionPicker();
    }

    @Unique
    private void salts_inventory_update$positionPicker() {
        if (colorPicker == null || DesktopClientApi.currentWorkspace().isEmpty()) return;
        var menu = ((DecorationTableScreen) (Object) this).getMenu();
        int top = ((AbstractContainerScreenAccessor) this).salts_inventory_update$topPos();
        int y = (menu.getSlot(0).y + menu.getSlot(3).y + 16 - colorPicker.getHeight()) / 2;
        colorPicker.setPosition(new Position(colorPicker.getX(), top + y));
    }
}
