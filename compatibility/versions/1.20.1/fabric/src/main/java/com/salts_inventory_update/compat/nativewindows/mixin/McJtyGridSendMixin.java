package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.desktop.DesktopPayloadLimits;
import com.salts_inventory_update.compat.nativewindows.McJtyGrid;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingOwner;
import io.netty.buffer.Unpooled;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Forge multiplexes RFTools Storage packets before the vanilla payload hook. */
@Pseudo
@Mixin(targets = "mcjty.rftoolsstorage.setup.RFToolsStorageMessages", remap = false)
abstract class McJtyGridSendMixin {
    @Inject(method = "sendToServer(Ljava/lang/Object;)V", at = @At("HEAD"), cancellable = true)
    private static void siu$grid(Object message, CallbackInfo ci) {
        if (!message.getClass().getName().equals("mcjty.rftoolsstorage.compat.jei.PacketSendRecipe")) return;
        var menu = DesktopClientApi.currentNativeMenu();
        if (!(menu instanceof NativeCraftingOwner)) return;
        var id = BuiltInRegistries.MENU.getKey(menu.getType());
        if (id.getNamespace().equals("rftoolsstorage") && !McJtyGrid.handler(id.getPath()).isEmpty()
                && DesktopClientApi.sendNativePayload(menu.getClass(), id.withPath(McJtyGrid.CHANNEL),
                        () -> siu$encodeGrid(message))) ci.cancel();
    }

    @Unique private static byte[] siu$encodeGrid(Object message) {
        var output = new FriendlyByteBuf(Unpooled.buffer(128, DesktopPayloadLimits.MAX_CUSTOM_DATA_BYTES));
        try {
            message.getClass().getMethod("write", FriendlyByteBuf.class).invoke(message, output);
            var bytes = new byte[output.readableBytes()];
            output.readBytes(bytes);
            return bytes;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot write RFTools recipe", failure);
        } finally {
            output.release();
        }
    }
}
