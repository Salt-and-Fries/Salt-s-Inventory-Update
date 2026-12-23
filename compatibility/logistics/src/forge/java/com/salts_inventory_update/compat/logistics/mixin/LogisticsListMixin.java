package com.salts_inventory_update.compat.logistics.mixin;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.logistics.LogisticsUpdates;
import java.util.List;
import me.almana.logisticsnetworks.network.SyncNetworkListPayload;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.almana.logisticsnetworks.network.SyncNetworkListPayload", remap = false)
abstract class LogisticsListMixin {
    // Frame the complete list once per editor before Forge splits it.
    @Inject(method = "send", at = @At("HEAD"), cancellable = true)
    private static void siu$list(ServerPlayer player, List<SyncNetworkListPayload.NetworkEntry> entries, CallbackInfo ci) {
        if (DesktopSessions.activeNetworkSessionId(player) >= 0 &&
                LogisticsUpdates.capture(player, new SyncNetworkListPayload(entries, true, false))) ci.cancel();
    }
}
