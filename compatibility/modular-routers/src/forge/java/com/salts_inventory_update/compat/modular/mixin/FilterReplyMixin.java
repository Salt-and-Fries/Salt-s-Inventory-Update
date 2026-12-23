package com.salts_inventory_update.compat.modular.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.ResourceIds;
import io.netty.buffer.Unpooled;
import me.desht.modularrouters.container.AbstractSmartFilterMenu;
import me.desht.modularrouters.network.GuiSyncMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The Forge handler normally sends an unaddressed GuiSyncMessage to all nearby players. */
@Pseudo
@Mixin(targets = "me.desht.modularrouters.network.FilterSettingsMessage", remap = false)
abstract class FilterReplyMixin {
    @WrapOperation(method = "processPacket", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/network/simple/SimpleChannel;send(Lnet/minecraftforge/network/PacketDistributor$PacketTarget;Ljava/lang/Object;)V",
            remap = false), remap = false)
    private void siu$reply(SimpleChannel channel, PacketDistributor.PacketTarget target, Object message,
                           Operation<Void> original, ServerPlayer player) {
        if (!(message instanceof GuiSyncMessage sync) || !(player.containerMenu instanceof AbstractSmartFilterMenu)
                || DesktopSessions.activeNetworkMenu(player).orElse(null) != player.containerMenu) {
            original.call(channel, target, message);
            return;
        }
        var buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            sync.toBytes(buf);
            var data = new byte[buf.readableBytes()];
            buf.readBytes(data);
            DesktopSessions.sendSessionPayload(player, DesktopSessions.activeNetworkSessionId(player),
                    ResourceIds.of("modularrouters", "gui_sync"), data);
        } finally {
            buf.release();
        }
    }
}
