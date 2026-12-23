package com.salts_inventory_update.compat.logistics.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import io.netty.buffer.Unpooled;
import java.util.Map;
import me.almana.logisticsnetworks.menu.ClipboardMenu;
import me.almana.logisticsnetworks.menu.FilterMenu;
import me.almana.logisticsnetworks.menu.NodeMenu;
import me.almana.logisticsnetworks.menu.PatternSetterMenu;
import me.almana.logisticsnetworks.menu.RecipeCardMenu;
import me.almana.logisticsnetworks.network.codec.StreamCodec;
import me.almana.logisticsnetworks.network.payload.CustomPacketPayload;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keep the publisher's byte budget and codecs before forwarding the play packet. */
@Pseudo
@Mixin(targets = "me.almana.logisticsnetworks.network.NetworkHandler", remap = false)
abstract class LogisticsSendMixin {
    @Shadow @Final private static Map<Class<?>, StreamCodec<?, ?>> SERVERBOUND_CODECS;
    @Shadow private static <T> void encode(FriendlyByteBuf bytes, T packet, StreamCodec<?, T> codec) {
        throw new AssertionError();
    }

    @Inject(method = "sendToServer", cancellable = true, at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/network/simple/SimpleChannel;sendToServer(Ljava/lang/Object;)V"))
    private static void siu$send(CustomPacketPayload packet, CallbackInfo ci) {
        var menu = DesktopClientApi.currentNativeMenu();
        if ((menu instanceof NodeMenu || menu instanceof ClipboardMenu || menu instanceof FilterMenu
                || menu instanceof PatternSetterMenu || menu instanceof RecipeCardMenu)
                && DesktopClientApi.sendNativePayload(menu.getClass(), packet.type().id(),
                        () -> siu$bytes(packet))) ci.cancel();
    }

    @Unique @SuppressWarnings("unchecked")
    private static <P extends CustomPacketPayload> byte[] siu$bytes(P packet) {
        var bytes = new FriendlyByteBuf(Unpooled.buffer());
        try {
            encode(bytes, packet, (StreamCodec<?, P>) SERVERBOUND_CODECS.get(packet.getClass()));
            byte[] data = new byte[bytes.readableBytes()];
            bytes.readBytes(data);
            return data;
        } finally {
            bytes.release();
        }
    }
}
