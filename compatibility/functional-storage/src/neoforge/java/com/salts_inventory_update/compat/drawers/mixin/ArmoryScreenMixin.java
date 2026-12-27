package com.salts_inventory_update.compat.drawers.mixin;

import com.buuz135.functionalstorage.client.gui.ArmoryCabinetScreen;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.drawers.ArmoryClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Route the query and row on a hosted cabinet and align the wheel with the painted grid. */
@Pseudo
@Mixin(targets = "com.buuz135.functionalstorage.client.gui.ArmoryCabinetScreen", remap = false)
abstract class ArmoryScreenMixin {
    // 1.5.8 and 1.6.6 test an 8 x 4 wheel area starting at (8, 29).
    // The painted wells start one pixel before the first 16 x 16 item at (8, 19).
    // Keep the original screen origin, grid size, row clamping and scroll dispatch.
    @ModifyConstant(method = "isInCabinetArea", constant = @Constant(intValue = 8), require = 2, allow = 2)
    private int siu$gridLeft(int offset) {
        var menu = ((ArmoryCabinetScreen) (Object) this).getMenu();
        return DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu ? menu.getSlot(0).x - 1 : offset;
    }

    @ModifyConstant(method = "isInCabinetArea", constant = @Constant(intValue = 29), require = 2, allow = 2)
    private int siu$gridTop(int offset) {
        var menu = ((ArmoryCabinetScreen) (Object) this).getMenu();
        return DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu ? menu.getSlot(0).y - 1 : offset;
    }

    @Inject(method = "syncQuery", at = @At("HEAD"), cancellable = true)
    private void siu$filter(String query, CallbackInfo ci) {
        if (ArmoryClient.query((ArmoryCabinetScreen) (Object) this, query)) ci.cancel();
    }

    @Inject(method = "syncScroll", at = @At("HEAD"), cancellable = true)
    private void siu$scroll(CallbackInfo ci) {
        if (ArmoryClient.scroll((ArmoryCabinetScreen) (Object) this)) ci.cancel();
    }
}
