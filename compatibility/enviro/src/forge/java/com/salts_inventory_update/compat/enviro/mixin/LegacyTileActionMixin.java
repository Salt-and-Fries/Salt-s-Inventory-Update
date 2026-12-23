package com.salts_inventory_update.compat.enviro.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.enviro.EnviroMenus;
import com.valoryk.vlib.core.network.VLPacket;
import com.valoryk.vlib.core.obj.tileentity.base.network.BaseTilePacket;
import com.valoryk.vlib.core.ui.container.IVLTileContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Forge sends via its SimpleChannel. Claim just the original machine action
 * while its exact screen or local child is handling input. */
@Pseudo
@Mixin(targets = "com.valoryk.vlib.core.network.NetworkHandler", remap = false)
abstract class LegacyTileActionMixin {
    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true)
    private void siu$route(VLPacket message, CallbackInfo callback) {
        if (!(message instanceof BaseTilePacket packet) || !DesktopEnvironment.isModLoaded("envirocore")) return;
        var menu = DesktopClientApi.currentNativeMenu();
        if (!(menu instanceof IVLTileContainer<?>)) return;
        var action = EnviroMenus.control(menu, packet);
        if (action != null && DesktopClientApi.sendNativePayload(menu.getClass(), action.channel(true),
                () -> action.encode(packet, true))) callback.cancel();
    }
}
