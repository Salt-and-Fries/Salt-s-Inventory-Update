package com.salts_inventory_update.compat.ae2.mixin;

import appeng.menu.AEBaseMenu;
import com.salts_inventory_update.compat.ae2.nativeview.FlowAnalytics;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.ultramega.appliedflowanalytics.container.FlowTerminalContainerMenu", remap = false)
public abstract class FlowTerminalMenuMixin {
    @Inject(method = "sendMenuStateUpdate", at = @At("HEAD"), cancellable = true, remap = false)
    private void salts$send(Player player, long requestId, @Coerce Object state, CallbackInfo ci) {
        if (FlowAnalytics.send((AEBaseMenu) (Object) this, player, requestId, state)) ci.cancel();
    }
}
