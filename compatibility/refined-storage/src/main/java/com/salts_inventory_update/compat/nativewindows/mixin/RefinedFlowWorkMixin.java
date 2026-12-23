package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** SnapshotService queues work until a later server tick and rechecks the
 * player's current menu then. Re-enter only the live, identical originating
 * session. The original callback still verifies its menu and block. */
@Pseudo
@Mixin(targets = "com.ultramega.refinedflowanalytics.service.SnapshotService", remap = false)
abstract class RefinedFlowWorkMixin {
    @ModifyArg(method = {"execute", "executeDetailed"}, index = 1, remap = false, at = @At(value = "INVOKE",
            target = "Lcom/ultramega/refinedflowanalytics/RefinedFlowAnalyticsMod;queueServerWork(Lnet/minecraft/server/MinecraftServer;Ljava/lang/Runnable;)V",
            remap = false))
    private static Runnable siu$snapshot(Runnable work, @Local(argsOnly = true) Entity actor) {
        if (!(actor instanceof ServerPlayer player)) return work;
        var owner = DesktopSessions.activeNetworkMenu(player).orElse(null);
        if (owner == null || owner != player.containerMenu) return work;
        int id = DesktopSessions.activeNetworkSessionId(player);
        return () -> DesktopSessions.withSessionTransition(player, id, () -> {
            if (player.containerMenu == owner) work.run();
        });
    }
}
