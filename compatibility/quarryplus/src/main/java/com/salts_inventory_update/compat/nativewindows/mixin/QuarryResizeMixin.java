package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Upstream appends to these lists on every init, multiplying the rebuilt buttons on resize. */
@Pseudo
@Mixin(targets = {
    "com.yogpc.qp.machine.advquarry.AdvQuarryScreen",
    "com.yogpc.qp.machine.marker.FlexibleMarkerScreen"
}, remap = false)
abstract class QuarryResizeMixin {
    @Shadow(remap = false) @Final private List<?> movablePositions;

    @Inject(method = {"init", "method_25426"}, at = @At("HEAD"), require = 1)
    private void siu$resetPositions(CallbackInfo ci) {
        if (movablePositions.isEmpty()) return;
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu) {
            movablePositions.clear();
            if (this instanceof QuarryMarkerDeltas deltas) deltas.siu$deltas().clear();
        }
    }
}
