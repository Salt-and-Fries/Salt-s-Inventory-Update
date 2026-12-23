package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.OccultStorage;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Address replies before Occultism's own splitter loses their originating session. */
@Pseudo
@Mixin(targets = {"com.klikli_dev.occultism.network.OccultismPackets",
    "com.klikli_dev.occultism.network.Networking"}, remap = false)
abstract class OccultUpdateMixin {
    @Inject(method = "sendTo", at = @At("HEAD"), cancellable = true, remap = false)
    private static void siu$reply(ServerPlayer player, @Coerce Object packet, CallbackInfo ci) {
        if (OccultStorage.reply(player, packet)) ci.cancel();
    }
}
