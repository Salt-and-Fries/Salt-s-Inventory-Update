package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.nativewindows.ClassicPipeMessages;
import jagm.classicpipes.inventory.menu.FilterMenu;
import jagm.classicpipes.inventory.menu.MatchingPipeMenu;
import jagm.classicpipes.inventory.menu.RequestMenu;
import jagm.classicpipes.inventory.menu.StoragePipeMenu;
import jagm.classicpipes.network.PayloadWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Forge uses a shared simple channel while Fabric writes directly to play
 * networking. Take the message at their common boundary before it diverges. */
@Pseudo
@Mixin(targets = {"jagm.classicpipes.services.ForgeService", "jagm.classicpipes.services.FabricService"}, remap = false)
abstract class ClassicPipeSendMixin {
    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true)
    private <T extends PayloadWrapper<T>> void siu$send(T packet, CallbackInfo ci) {
        var owner = DesktopClientApi.currentNativeMenu();
        if ((owner instanceof FilterMenu || owner instanceof RequestMenu
                || owner instanceof MatchingPipeMenu || owner instanceof StoragePipeMenu)
                && DesktopClientApi.sendNativePayload(owner.getClass(), packet.getType(),
                () -> ClassicPipeMessages.bytes(packet))) ci.cancel();
    }
}
