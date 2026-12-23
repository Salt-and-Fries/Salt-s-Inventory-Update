package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.MarketSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.blay09.mods.farmingforblockheads.block.entity.MarketBlockEntity", remap = false)
abstract class MarketOpenMixin {
    // The publisher normally sends two unaddressed packets after opening the
    // menu. Their vanilla handlers read player.containerMenu, which may now
    // belong to a different window. Bind the snapshot to this exact session.
    @Inject(method = "openMenu", at = @At("HEAD"), cancellable = true, require = 1)
    private void siu$market(Player player, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer server) || !DesktopSessions.shouldCapture(server)) return;
        var pos = ((BlockEntity) (Object) this).getBlockPos();
        var captured = DesktopSessions.openMenuSession(server, (MenuProvider) (Object) this,
                buf -> buf.writeBlockPos(pos));
        if (captured == null) return;
        ci.cancel();
        captured.ifPresent(session -> DesktopSessions.withSessionTransition(server, session,
                () -> MarketSessions.catalog(server, session)));
    }
}
