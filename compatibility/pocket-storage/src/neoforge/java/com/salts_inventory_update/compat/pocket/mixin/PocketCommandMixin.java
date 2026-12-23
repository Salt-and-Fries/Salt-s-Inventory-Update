package com.salts_inventory_update.compat.pocket.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.pocket.PocketData;
import java.util.OptionalInt;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Only the publisher's successful, permission-checked UUID lookup reaches this opener.
 * An operator inspecting storage has no physical item to lock. */
@Pseudo
@Mixin(targets = PocketData.ROOT + "commands.Open", remap = false)
abstract class PocketCommandMixin {
    @WrapOperation(method = "lambda$open$5", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/server/level/ServerPlayer;openMenu("
            + "Lnet/minecraft/world/MenuProvider;Ljava/util/function/Consumer;)Ljava/util/OptionalInt;"), require = 1)
    private static OptionalInt siu$inspect(ServerPlayer player, MenuProvider provider, Consumer<RegistryFriendlyByteBuf> writer,
            Operation<OptionalInt> open) {
        if (DesktopSessions.shouldCapture(player)) {
            var captured = DesktopSessions.openMenuSession(player, provider, writer);
            if (captured != null) return captured;
        }
        return open.call(player, provider, writer);
    }
}
