package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.dank.DankWindows;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tfar.dankstorage.menu.AbstractDankMenu;
import tfar.dankstorage.network.server.C2SLockSlotPacket;

@Pseudo
@Mixin(targets = "tfar.dankstorage.network.server.C2SLockSlotPacket", remap = false)
abstract class DankLockMixin {
    @Inject(method = "send", at = @At("HEAD"), cancellable = true, remap = false)
    private static void siu$lock(int slot, CallbackInfo ci) {
        if (DesktopClientApi.sendNativePayload(AbstractDankMenu.class, DankWindows.LOCK,
                () -> DankWindows.encode(new C2SLockSlotPacket(slot)))) ci.cancel();
    }
}
