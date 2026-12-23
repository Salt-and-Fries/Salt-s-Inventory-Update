package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.KitchenView;
import com.salts_inventory_update.compat.nativewindows.MarketView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"net.blay09.mods.balm.forge.network.ForgeBalmNetworking",
        "net.blay09.mods.balm.fabric.network.FabricBalmNetworking"}, remap = false)
abstract class KitchenActionMixin {
    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true, require = 1)
    private void siu$action(Object packet, CallbackInfo ci) {
        if (packet.getClass().getName().startsWith("net.blay09.mods.cookingforblockheads.network.message.")
                && KitchenView.send(packet)) ci.cancel();
        if (packet.getClass().getName().equals("net.blay09.mods.farmingforblockheads.network.MarketSelectMessage")
                && MarketView.send(packet)) ci.cancel();
    }
}
