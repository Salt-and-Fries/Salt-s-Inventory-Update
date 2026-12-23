package com.salts_inventory_update.compat.pocket.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import java.util.OptionalInt;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Keep the original UUID, capacity upgrade and opening snapshot. Bind only the hand that opened it. */
@Pseudo
@Mixin(targets = "com.flanks255.psu.items.PocketStorageUnit", remap = false)
abstract class PocketOpenMixin {
    @WrapOperation(method = "openGUI", at = @At(value = "INVOKE", target =
            "Lnet/minecraftforge/network/NetworkHooks;openScreen(Lnet/minecraft/server/level/ServerPlayer;"
            + "Lnet/minecraft/world/MenuProvider;Ljava/util/function/Consumer;)V"), require = 1)
    private void siu$open(ServerPlayer player, MenuProvider provider, Consumer<FriendlyByteBuf> writer,
            Operation<Void> open, @Local(argsOnly = true) InteractionHand hand) {
        if (DesktopSessions.shouldCapture(player)) {
            var captured = DesktopMenuBindings.openFromItem(player, player.getItemInHand(hand), OptionalInt.empty(),
                    () -> DesktopSessions.openMenuSession(player, provider, writer));
            if (captured != null) return;
        }
        open.call(player, provider, writer);
    }
}
