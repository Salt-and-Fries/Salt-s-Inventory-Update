package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import dev.architectury.networking.NetworkManager;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import org.exodusstudio.stellaris.common.menus.laboratory.ResearchMenu;
import org.exodusstudio.stellaris.common.network.packets.InfectionResearchResultPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Native replies lack a menu ID. Deliver them to their original laboratory. */
@Pseudo
@Mixin(targets = "org.exodusstudio.stellaris.common.network.packets.InfectionResearchPacket", remap = false)
abstract class StellarResearchResultMixin {
    @Redirect(method = "lambda$handle$0", at = @At(value = "INVOKE",
            target = "Ldev/architectury/networking/NetworkManager;sendToPlayer(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"))
    private static void siu$research(ServerPlayer player, CustomPacketPayload message) {
        if (message instanceof InfectionResearchResultPacket result
                && DesktopSessions.activeNetworkMenu(player).orElse(null) instanceof ResearchMenu) {
            DesktopSessions.sendSessionPayload(player, DesktopSessions.activeNetworkSessionId(player), result.type().id(),
                    DesktopPayloadCodecs.encode(player.registryAccess(), InfectionResearchResultPacket.STREAM_CODEC, result));
            return;
        }
        NetworkManager.sendToPlayer(player, message);
    }
}
