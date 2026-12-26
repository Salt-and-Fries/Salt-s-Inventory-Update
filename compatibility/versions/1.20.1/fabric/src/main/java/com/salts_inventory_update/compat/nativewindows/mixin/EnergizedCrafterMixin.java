package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.desktop.DesktopPayloadLimits;
import com.salts_inventory_update.compat.nativewindows.EnergizedPowerActions;
import com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Forge multiplexes every EP packet on one SimpleChannel. Fabric's ModMessages
 * lacks sendToServer and already sends each action on its own registered ID. */
@Pseudo
@Mixin(targets = "me.jddev0.ep.networking.ModMessages", remap = false)
abstract class EnergizedCrafterMixin {
    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true, require = 0)
    private static void siu$crafter(Object message, CallbackInfo ci) {
        var menu = DesktopClientApi.currentNativeMenu();
        if (menu == null) return;
        var channel = EnergizedPowerActions.channel(message.getClass().getName());
        if (channel != null && DesktopClientApi.sendNativePayload(menu.getClass(), channel, () -> {
            var buffer = new FriendlyByteBuf(Unpooled.buffer(128, DesktopPayloadLimits.MAX_CUSTOM_DATA_BYTES));
            try {
                ForeignMenuAccess.invoke(message, "toBytes", new Class<?>[]{FriendlyByteBuf.class}, buffer);
                var data = new byte[buffer.readableBytes()];
                buffer.readBytes(data);
                return data;
            } finally { buffer.release(); }
        })) ci.cancel();
    }
}
