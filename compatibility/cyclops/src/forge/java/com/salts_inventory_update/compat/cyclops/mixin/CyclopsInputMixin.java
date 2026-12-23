package com.salts_inventory_update.compat.cyclops.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.compat.cyclops.CyclopsMenus;
import com.salts_inventory_update.compat.cyclops.CyclopsWire;
import org.cyclops.cyclopscore.inventory.container.ContainerExtended;
import org.cyclops.cyclopscore.network.PacketBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.cyclops.cyclopscore.network.PacketHandler", remap = false)
abstract class CyclopsInputMixin {
    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true)
    private void siu$send(PacketBase packet, CallbackInfo ci) {
        var menu = DesktopClientApi.currentNativeMenu();
        if (!(menu instanceof ContainerExtended) || !CyclopsMenus.registered(menu.getType())) return;
        var id = CyclopsWire.channel(packet);
        if (DesktopServerApi.findPayloadHandler(menu.getType(), id) != null
                && DesktopClientApi.sendNativePayload(menu.getClass(), id, () -> CyclopsWire.encode(packet)))
            ci.cancel();
    }
}
