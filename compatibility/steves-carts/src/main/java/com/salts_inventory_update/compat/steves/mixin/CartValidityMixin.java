package com.salts_inventory_update.compat.steves.mixin;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vswe.stevescarts.containers.ContainerMinecart;

/** A moving cart can keep its menu open. A removed cart cannot own desktop slots. */
@Pseudo
@Mixin(targets = "vswe.stevescarts.containers.ContainerMinecart", remap = false)
abstract class CartValidityMixin {
    @Inject(method = {"stillValid", "m_6875_"}, at = @At("RETURN"), cancellable = true)
    private void siu$validateCart(Player player, CallbackInfoReturnable<Boolean> result) {
        if (!(player instanceof ServerPlayer server) || !DesktopSessions.shouldCapture(server)
                || !result.getReturnValueZ()) return;
        var cart = ((ContainerMinecart) (Object) this).cart;
        if (cart == null || !cart.isAlive() || cart.level() != player.level()) result.setReturnValue(false);
    }
}
