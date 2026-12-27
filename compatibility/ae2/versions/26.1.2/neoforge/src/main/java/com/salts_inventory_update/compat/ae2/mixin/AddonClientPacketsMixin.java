package com.salts_inventory_update.compat.ae2.mixin;

import com.salts_inventory_update.compat.ae2.nativeview.RequesterDesktop;
import com.salts_inventory_update.compat.ae2.menu.AdvancedAePackets;
import com.salts_inventory_update.compat.ae2.nativeview.RecipePackets;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only direct menu packets from the current desktop widget scope are intercepted. */
@Mixin(value=ClientPacketDistributor.class,remap=false)
public abstract class AddonClientPacketsMixin {
    @Inject(method="sendToServer",at=@At("HEAD"),cancellable=true,remap=false)
    private static void salts$addonAction(CustomPacketPayload packet, CustomPacketPayload[] additional, CallbackInfo ci) {
        if (additional.length == 0 && (RecipePackets.route(packet) || RequesterDesktop.routePacket(packet)
                || AdvancedAePackets.routeAction(packet)
                || com.salts_inventory_update.compat.ae2.nativeview.CardCurioPackets.route(packet)
                || com.salts_inventory_update.compat.ae2.nativeview.FlowAnalytics.routeConfig(packet)
                || com.salts_inventory_update.compat.ae2.nativeview.AEWindow.routeTerminalChoice(packet))) {
            ci.cancel();
        }
    }
}
