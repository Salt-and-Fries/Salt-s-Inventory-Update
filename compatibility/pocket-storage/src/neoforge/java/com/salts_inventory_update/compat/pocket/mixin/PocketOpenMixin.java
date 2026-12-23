package com.salts_inventory_update.compat.pocket.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import java.util.OptionalInt;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Keep the original UUID, capacity upgrade and opening snapshot. Bind only the hand that opened it. */
@Pseudo
@Mixin(targets = "com.flanks255.pocketstorage.items.PocketStorageUnit", remap = false)
abstract class PocketOpenMixin {
    @WrapOperation(method = "openGUI", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/entity/player/Player;openMenu("
            + "Lnet/minecraft/world/MenuProvider;Ljava/util/function/Consumer;)Ljava/util/OptionalInt;"), require = 1)
    private OptionalInt siu$open(Player player, MenuProvider provider, Consumer<RegistryFriendlyByteBuf> writer,
            Operation<OptionalInt> open, @Local(argsOnly = true) InteractionHand hand) {
        if (player instanceof ServerPlayer server && DesktopSessions.shouldCapture(server)) {
            var captured = DesktopMenuBindings.openFromItem(player, player.getItemInHand(hand), OptionalInt.empty(),
                    () -> DesktopSessions.openMenuSession(server, provider, writer));
            if (captured != null) return captured;
        }
        return open.call(player, provider, writer);
    }
}
