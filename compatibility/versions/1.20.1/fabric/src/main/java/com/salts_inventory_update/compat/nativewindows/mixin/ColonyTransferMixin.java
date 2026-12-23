package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.desktop.DesktopPayloadLimits;
import com.salts_inventory_update.compat.nativewindows.ColonyLessonWindow;
import io.netty.buffer.Unpooled;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Intercept only the two menu-relative messages before MineColonies splits
 * and multiplexes the whole mod's traffic over the Forge SimpleChannel. */
@Pseudo
@Mixin(targets = "com.minecolonies.core.network.NetworkChannel", remap = false)
abstract class ColonyTransferMixin {
    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true)
    private void siu$teaching(@Coerce Object message, CallbackInfo ci) {
        var menu = DesktopClientApi.currentNativeMenu();
        if (!(menu instanceof ColonyLessonWindow.Target)) return;
        String path = ColonyLessonWindow.channel(message.getClass().getName());
        if (path == null) return;
        var channel = BuiltInRegistries.MENU.getKey(menu.getType()).withPath(path);
        if (DesktopClientApi.sendNativePayload(menu.getClass(), channel, () -> siu$encode(message))) ci.cancel();
    }

    @Unique private static byte[] siu$encode(Object message) {
        var output = new FriendlyByteBuf(Unpooled.buffer(128, DesktopPayloadLimits.MAX_CUSTOM_DATA_BYTES));
        try {
            message.getClass().getMethod("toBytes", FriendlyByteBuf.class).invoke(message, output);
            var bytes = new byte[output.readableBytes()];
            output.readBytes(bytes);
            return bytes;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot write MineColonies lesson", failure);
        } finally {
            output.release();
        }
    }
}
