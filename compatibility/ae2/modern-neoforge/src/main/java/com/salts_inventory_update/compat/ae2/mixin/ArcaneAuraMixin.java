package com.salts_inventory_update.compat.ae2.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The wireless Vis source checks its menu during the quote and again at payment.
 * Keep the publisher's terminal type, host context, validity and grid permission checks. */
@Pseudo
@Mixin(targets = "com.traverse.appliedthaumaturge.arcane.ArcaneTerminalAuraSource", remap = false)
abstract class ArcaneAuraMixin {
    @WrapOperation(method = "supply", at = @At(value = "FIELD",
            target = "Lnet/minecraft/server/level/ServerPlayer;containerMenu:Lnet/minecraft/world/inventory/AbstractContainerMenu;"),
            require = 1)
    private AbstractContainerMenu siu$arcaneSession(ServerPlayer player, Operation<AbstractContainerMenu> read) {
        var active = DesktopSessions.activeNetworkMenu(player);
        return active.isPresent() ? active.get() : read.call(player);
    }
}
