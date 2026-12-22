package com.salts_inventory_update.compat.ae2.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.compat.ae2.nativeview.FlowAnalytics;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "com.ultramega.appliedflowanalytics.service.SnapshotService", remap = false)
public abstract class FlowSnapshotServiceMixin {
    @ModifyArg(method = {"execute", "executeDetailed"}, index = 1, require = 2,
            at = @At(value = "INVOKE", target = "Lcom/ultramega/appliedflowanalytics/AppliedFlowAnalyticsMod;"
                    + "queueServerWork(Lnet/minecraft/server/MinecraftServer;Ljava/lang/Runnable;)V"), remap = false)
    private static Runnable salts$flowTask(Runnable action, @Local(argsOnly = true) ServerPlayer player) {
        return FlowAnalytics.scopedTask(player, action);
    }
}
