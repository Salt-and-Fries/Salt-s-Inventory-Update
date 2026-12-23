package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativePayload;
import com.salts_inventory_update.compat.nativewindows.ActuallyMenus;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The upstream packet targets the player's current container, which is the
 * inventory menu while a sack is detached. Keep ordinary openings native. */
@Pseudo
@Mixin(targets = {"de.ellpeck.actuallyadditions.mod.inventory.gui.SackGui",
        "de.ellpeck.actuallyadditions.mod.inventory.gui.VoidSackGui"}, remap = false)
abstract class ActuallySackScreenMixin {
    @Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
    private void siu$press(int id, CallbackInfo callback) {
        var screen = (AbstractContainerScreen<?>) (Object) this;
        if (DesktopClientApi.routeNativePayload(screen, ActuallyMenus.SACK_BUTTON, new byte[]{(byte) id})
                != DesktopNativePayload.UNHOSTED) callback.cancel();
    }
}
