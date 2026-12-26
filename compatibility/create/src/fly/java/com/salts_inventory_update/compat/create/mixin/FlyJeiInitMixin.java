package com.salts_inventory_update.compat.create.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "mezz.jei.fabric.JustEnoughItemsClient", remap = false)
abstract class FlyJeiInitMixin {
    @Inject(method = "onInitializeClient()V", at = @At("HEAD"))
    private void siu$preparePonderBinding(CallbackInfo callback) {
        // Fly filters PONDER out inside Minecraft's binding map iteration.
        // Its first static lookup adds that key to the same map. If JEI
        // starts first, resolve Fly's singleton before JEI rebuilds the map.
        try {
            Class.forName("com.zurrtum.create.client.ponder.enums.PonderKeybinds");
        } catch (ClassNotFoundException absent) {
            // JEI without the Fly port has no Ponder registration to prepare.
        }
    }
}
