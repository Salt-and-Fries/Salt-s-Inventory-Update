package com.salts_inventory_update.compat.pneumatic.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.pneumatic.PneumaticWire;
import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import me.desht.pneumaticcraft.common.inventory.AbstractPneumaticCraftMenu;
import me.desht.pneumaticcraft.common.network.PacketGuiButton;
import me.desht.pneumaticcraft.common.network.PacketSyncSmartChest;
import me.desht.pneumaticcraft.common.network.PacketSyncSemiblock;
import me.desht.pneumaticcraft.common.network.PacketUpdateTextfield;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.desht.pneumaticcraft.common.network.NetworkHandler", remap = false)
abstract class PneumaticSendMixin {
    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true)
    private static void siu$send(Object packet, CallbackInfo ci) {
        var menu = DesktopClientApi.currentNativeMenu();
        if (!(menu instanceof AbstractPneumaticCraftMenu<?>)) return;
        ResourceLocation id;
        Consumer<FriendlyByteBuf> encode;
        if (packet instanceof PacketGuiButton p) {
            id = PneumaticWire.BUTTON;
            encode = p::toBytes;
        } else if (packet instanceof PacketUpdateTextfield p) {
            id = PneumaticWire.TEXT;
            encode = p::toBytes;
        } else if (packet instanceof PacketSyncSemiblock p) {
            id = PneumaticWire.FRAME;
            encode = p::toBytes;
        } else if (packet instanceof PacketSyncSmartChest p) {
            id = PneumaticWire.CHEST;
            encode = p::toBytes;
        } else return;
        if (DesktopClientApi.sendNativePayload(menu.getClass(), id, () -> siu$bytes(encode))) ci.cancel();
    }

    @Unique private static byte[] siu$bytes(Consumer<FriendlyByteBuf> encode) {
        var bytes = new FriendlyByteBuf(Unpooled.buffer());
        try {
            encode.accept(bytes);
            var data = new byte[bytes.readableBytes()];
            bytes.readBytes(data);
            return data;
        } finally {
            bytes.release();
        }
    }
}
