package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.McJtyMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/** Retain the publisher's item and slot checks and require a live editor
 * before it writes to a card in either machine. Handheld edits use a separate packet. */
@Pseudo
@Mixin(targets = {
        "mcjty.rftoolsbuilder.modules.builder.network.PacketUpdateNBTItemInventoryShape",
        "mcjty.rftoolsbuilder.modules.builder.network.PacketUpdateCardInInventory"
}, remap = false)
abstract class McJtyCardEditMixin {
    @Shadow @Final private BlockPos pos;

    @WrapOperation(method = "lambda$handle$0", at = @At(value = "INVOKE",
            target = "Lmcjty/lib/tileentity/GenericTileEntity;canPlayerAccess(Lnet/minecraft/world/entity/player/Player;)Z"),
            remap = false, require = 1)
    private boolean siu$validate(@Coerce Object tile, Player player, Operation<Boolean> access) {
        return access.call(tile, player) && (!(player instanceof ServerPlayer server) || !DesktopSessions.shouldCapture(server)
                || McJtyMenus.shapeStep(server, pos, McJtyMenus.ShapeStep.EDIT, () -> {}));
    }
}

