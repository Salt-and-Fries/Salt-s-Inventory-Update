package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.LegacyEnderStorage;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Both pouch and chest use this call instead of Forge's menu opening path.
 * Other users of CodeChickenLib retain their original transport. */
@Pseudo
@Mixin(targets = "codechicken.enderstorage.storage.EnderItemStorage", remap = false)
abstract class EnderStorageOpeningMixin {
    @WrapOperation(method = "openContainer", at = @At(value = "INVOKE", target =
            "Lcodechicken/lib/util/ServerUtils;openContainer(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/MenuProvider;Ljava/util/function/Consumer;)V"))
    private void siu$openFrequency(ServerPlayer player, MenuProvider provider, Consumer<Object> writer, Operation<Void> open) {
        if (DesktopSessions.shouldCapture(player) && DesktopSessions.openMenuSession(player, provider,
                bytes -> writer.accept(LegacyEnderStorage.buffer(bytes))) != null) return;
        open.call(player, provider, writer);
    }
}
