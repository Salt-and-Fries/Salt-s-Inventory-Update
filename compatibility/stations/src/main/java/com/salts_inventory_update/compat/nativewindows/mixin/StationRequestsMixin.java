package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.compat.nativewindows.StationTarget;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(targets = "com.breakinblocks.justenoughcraftingtables.menu.StationMenu", remap = false)
abstract class StationRequestsMixin implements StationTarget {
    @Unique private @Nullable DesktopInputContext<?, ?> salts$stationInput;

    @Override public void siu$stationInput(@Nullable DesktopInputContext<?, ?> input) { salts$stationInput = input; }
    @Override public @Nullable DesktopInputContext<?, ?> siu$stationInput() { return salts$stationInput; }

    // Removing the selected inventory can trigger another request during a server reply,
    // outside the input scope used to intercept normal native clicks.
    @WrapOperation(method = {"requestView", "applySides"}, at = @At(value = "INVOKE",
        target = "Lcom/breakinblocks/justenoughcraftingtables/menu/StationMenu$PayloadSender;send", remap = false),
        remap = false)
    private void salts$sendView(@Coerce Object sender, @Coerce Object packet, Operation<Void> original) {
        if (salts$stationInput == null) original.call(sender, packet);
        else siu$stationView(packet);
    }
}
