package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.McJtyMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A detached Builder does not occupy ServerPlayer.containerMenu. Closing
 * that field would return the player's cursor and dismantle the 2x2 recipe. */
@Pseudo
@Mixin(targets = "mcjty.rftoolsbuilder.modules.builder.network.PacketCloseContainerAndOpenCardGui", remap = false)
abstract class McJtyCardOpenMixin {
    @Shadow @Final private BlockPos builderPos;

    @WrapOperation(method = "lambda$handle$0", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;doCloseContainer()V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;m_9230_()V")
    }, remap = false, require = 1)
    private void siu$detach(ServerPlayer player, Operation<Void> close, @Share("denied") LocalBooleanRef denied) {
        if (!DesktopSessions.shouldCapture(player) || player.containerMenu != player.inventoryMenu) {
            close.call(player);
            return;
        }
        denied.set(!McJtyMenus.shapeStep(player, builderPos, McJtyMenus.ShapeStep.ENTER, () -> {}));
    }

    @Inject(method = "lambda$handle$0", at = {
            @At(value = "INVOKE", target = "Lmcjty/rftoolsbuilder/setup/RFToolsBuilderMessages;sendToPlayer(Ljava/lang/Object;Lnet/minecraft/world/entity/player/Player;)V"),
            @At(value = "INVOKE", target = "Lmcjty/rftoolsbuilder/setup/RFToolsBuilderMessages;sendToPlayer(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;Lnet/minecraft/world/entity/player/Player;)V")
    }, cancellable = true, remap = false, require = 1)
    private void siu$rejectOrphan(CallbackInfo ci, @Share("denied") LocalBooleanRef denied) {
        if (denied.get()) ci.cancel();
    }
}

