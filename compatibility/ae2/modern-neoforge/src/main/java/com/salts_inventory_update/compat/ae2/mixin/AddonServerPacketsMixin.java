package com.salts_inventory_update.compat.ae2.mixin;

import appeng.core.network.ClientboundPacket;
import appeng.menu.AEBaseMenu;
import com.salts_inventory_update.compat.ae2.menu.AdvancedAePackets;
import com.salts_inventory_update.compat.ae2.menu.DesktopMenuPackets;
import com.salts_inventory_update.compat.ae2.menu.DesktopMenuUpdatePacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The two direct replies are sent synchronously inside the authenticated menu callback. */
@Mixin(value = PacketDistributor.class, remap = false)
public abstract class AddonServerPacketsMixin {
    @Inject(method = "sendToPlayer", at = @At("HEAD"), cancellable = true, remap = false)
    private static void salts$addonReply(ServerPlayer player, CustomPacketPayload payload,
            CustomPacketPayload[] additional, CallbackInfo ci) {
        if (additional.length == 0 && !(payload instanceof DesktopMenuUpdatePacket)
                && payload instanceof ClientboundPacket packet
                && player.containerMenu instanceof AEBaseMenu menu && menu.desktopSyncId() != null
                && AdvancedAePackets.directUpdate(menu, packet)) {
            PacketDistributor.sendToPlayer(player, new DesktopMenuUpdatePacket(menu.desktopSyncId(), menu.containerId,
                    packet.type().id(), DesktopMenuPackets.encodeUpdate(packet, player.registryAccess())));
            ci.cancel();
        }
    }
}
