package com.salts_inventory_update.compat.create.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativePayload;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.compat.create.FlyPacketRoute;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonPacketListenerImpl.class)
abstract class FlyPacketMixin {
    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"), cancellable = true)
    private void siu$menuPacket(Packet<?> packet, CallbackInfo ci) {
        var route = FlyPacketRoute.lookup(packet);
        if (route != null && siu$route(route, packet)) ci.cancel();
    }

    @Unique
    private static <P extends Packet<?>> boolean siu$route(FlyPacketRoute<P> route, Packet<?> packet) {
        P value = route.type().cast(packet);
        if (!route.applies().test(value)) return false;
        return DesktopClientApi.routeNativePacket(route.id(), () -> DesktopPayloadCodecs.encode(
                Minecraft.getInstance().level.registryAccess(), route.codec(), value)) != DesktopNativePayload.UNHOSTED;
    }
}
