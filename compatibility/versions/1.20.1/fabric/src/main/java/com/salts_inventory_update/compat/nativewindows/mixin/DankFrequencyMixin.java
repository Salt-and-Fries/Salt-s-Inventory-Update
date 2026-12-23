package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.dank.DankWindows;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tfar.dankstorage.menu.AbstractDankMenu;
import tfar.dankstorage.menu.ChangeFrequencyMenu;
import tfar.dankstorage.network.server.C2SSetFrequencyPacket;

@Pseudo
@Mixin(targets = "tfar.dankstorage.network.server.C2SSetFrequencyPacket", remap = false)
abstract class DankFrequencyMixin {
    @Inject(method = "send", at = @At("HEAD"), cancellable = true, remap = false)
    private static void siu$frequency(int frequency, boolean save, CallbackInfo ci) {
        var owner = DesktopClientApi.currentNativeMenu() instanceof ChangeFrequencyMenu
                ? ChangeFrequencyMenu.class : AbstractDankMenu.class;
        if (DesktopClientApi.sendNativePayload(owner, DankWindows.FREQUENCY,
                () -> DankWindows.encode(new C2SSetFrequencyPacket(frequency, save)))) ci.cancel();
    }
}
