package com.salts_inventory_update.compat.ae2.mixin;

import com.salts_inventory_update.compat.ae2.nativeview.AEWindow;
import com.salts_inventory_update.compat.ae2.nativeview.RecipePackets;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientPacketDistributor.class, remap = false)
public abstract class WirelessTerminalPacketsMixin {
    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true, remap = false)
    private static void salts$chooseTerminal(CustomPacketPayload packet, CustomPacketPayload[] additional, CallbackInfo ci) {
        if (additional.length == 0 && (RecipePackets.route(packet) || AEWindow.routeTerminalChoice(packet))) ci.cancel();
    }
}
