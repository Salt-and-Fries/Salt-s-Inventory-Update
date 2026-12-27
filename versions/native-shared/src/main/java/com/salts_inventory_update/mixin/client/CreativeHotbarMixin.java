package com.salts_inventory_update.mixin.client;

import com.salts_inventory_update.client.CreativeHotbarShortcut;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeHotbarMixin {
    @Inject(method = "handleHotbarLoadOrSave", at = @At("HEAD"), cancellable = true)
    private static void salts_inventory_update$guardHotbar(Minecraft minecraft, int preset,
            boolean load, boolean save, CallbackInfo callback) {
        if ((load || save) && !CreativeHotbarShortcut.allowPreset(minecraft)) callback.cancel();
    }
}
