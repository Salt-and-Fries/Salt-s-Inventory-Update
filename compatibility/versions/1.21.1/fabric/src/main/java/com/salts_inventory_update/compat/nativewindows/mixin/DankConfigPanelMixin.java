package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import tfar.dankstorage.menu.DankMenu;

/** Keep the compact settings panel's sampled bevel clear of the native
 * 100 by 166 demo backdrop. Both settings buttons render independently. */
@Pseudo
@Mixin(targets = "tfar.dankstorage.client.screens.ConfigComponent", remap = false)
abstract class DankConfigPanelMixin {
    @Shadow(remap = false) private DankMenu menu;

    @ModifyExpressionValue(method = "renderBg", remap = false, require = 1,
            at = @At(value = "INVOKE", target = "Ltfar/dankstorage/client/screens/ConfigComponent;isVisible()Z"))
    private boolean siu$drawFullBackdrop(boolean visible) {
        return visible && (menu == null || DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu);
    }
}
