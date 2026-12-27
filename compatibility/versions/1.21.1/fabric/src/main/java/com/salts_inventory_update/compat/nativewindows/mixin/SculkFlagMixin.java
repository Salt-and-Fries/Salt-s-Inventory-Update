package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.SculkAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/** NeoForge 1.4.1 clears the player-wide bit only on a native container close. */
@Pseudo
@Mixin(targets = "com.kyanite.deeperdarker.content.items.SculkTransmitterItem", remap = false)
abstract class SculkFlagMixin {
    @WrapWithCondition(method = "transmit", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
            target = "Lcom/kyanite/deeperdarker/content/data/PlayerData;usingTransmitter:Z"), require = 1)
    private static boolean siu$nativeOnly(@Coerce Object data, boolean active, @Local(argsOnly = true) Player player) {
        return !(player instanceof ServerPlayer server) || !DesktopSessions.shouldCapture(server)
                || server.containerMenu != server.inventoryMenu;
    }

    @ModifyExpressionValue(method = "stillValid", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
            target = "Lcom/kyanite/deeperdarker/content/data/PlayerData;usingTransmitter:Z"), require = 1)
    private static boolean siu$menuFlag(boolean nativeFlag) {
        var active = SculkAccess.CHECKING.get();
        return active == null ? nativeFlag : !active.isEmpty();
    }
}
