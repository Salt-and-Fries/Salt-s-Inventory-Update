package com.salts_inventory_update.compat.logistics.mixin;

import com.salts_inventory_update.compat.logistics.LogisticsState;
import java.util.UUID;
import me.almana.logisticsnetworks.data.ChannelData;
import me.almana.logisticsnetworks.data.NetworkRegistry;
import me.almana.logisticsnetworks.entity.LogisticsNodeEntity;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.almana.logisticsnetworks.network.ServerPayloadHandler", remap = false)
abstract class LogisticsBroadcastMixin {
    @Inject(method = "sendChannelSyncToViewers", at = @At("TAIL"))
    private static void siu$channel(LogisticsNodeEntity node, int index, ChannelData data, CallbackInfo ci) {
        ((LogisticsState.Revisions) (Object) node).siu$logisticsChanged(index);
    }

    @Inject(method = "refreshNodeViewers", at = @At("TAIL"))
    private static void siu$labels(MinecraftServer server, UUID networkId, CallbackInfo ci) {
        var network = NetworkRegistry.get(server.overworld()).getNetwork(networkId);
        if (network != null) ((LogisticsState.Revisions) (Object) network).siu$logisticsChanged(0);
    }
}
