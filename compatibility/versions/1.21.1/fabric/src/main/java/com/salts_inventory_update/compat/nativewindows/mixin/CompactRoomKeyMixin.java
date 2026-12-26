package com.salts_inventory_update.compat.nativewindows.mixin;

import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** 7.0.81 and 7.0.89 set both fields on room entry but sync only the debug record. */
@Pseudo
@Mixin(targets = "dev.compactmods.machines.client.keybinds.room.RoomUpgradeUIMapping", remap = false)
abstract class CompactRoomKeyMixin {
    @Redirect(method = "handle", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/player/LocalPlayer;getExistingData(Ljava/util/function/Supplier;)Ljava/util/Optional;"),
            require = 0)
    private static Optional<?> siu$currentRoom(LocalPlayer player, Supplier<?> key) {
        try {
            var read = player.getClass().getMethod("getExistingData", Supplier.class);
            var code = (Optional<?>) read.invoke(player, key);
            if (code.isPresent()) return code;
            var type = Class.forName("dev.compactmods.machines.api.attachment.CMDataAttachments");
            var data = (Optional<?>) read.invoke(player, type.getField("CURRENT_ROOM_DEBUG_INFO").get(null));
            if (data.isEmpty()) return Optional.empty();
            var room = data.get();
            return Optional.of((String) room.getClass().getMethod("roomCode").invoke(room));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Compact Machines room attachment", failure);
        }
    }
}
