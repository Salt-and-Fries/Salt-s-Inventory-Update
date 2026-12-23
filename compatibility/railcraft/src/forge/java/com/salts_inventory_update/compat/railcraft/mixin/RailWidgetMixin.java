package com.salts_inventory_update.compat.railcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.compat.railcraft.RailWindows;
import mods.railcraft.network.play.SyncWidgetMessage;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Keep the publisher's decoder, widget ID and buffer lifecycle intact. */
@Pseudo
@Mixin(targets = "mods.railcraft.network.play.SyncWidgetMessage", remap = false)
abstract class RailWidgetMixin {
    @ModifyExpressionValue(method = "processOnClient", at = {
            @At(value = "FIELD", target = "Lnet/minecraft/client/player/LocalPlayer;containerMenu:Lnet/minecraft/world/inventory/AbstractContainerMenu;"),
            @At(value = "FIELD", target = "Lnet/minecraft/client/player/LocalPlayer;f_36096_:Lnet/minecraft/world/inventory/AbstractContainerMenu;")})
    private static AbstractContainerMenu siu$receiver(AbstractContainerMenu ordinary,
            @Local(argsOnly = true) SyncWidgetMessage update) {
        return RailWindows.widgetOwner(ordinary, update.windowId());
    }
}
